import type { CancelSignal, FileTransport, HttpReply, TransferProgress, Transport } from '@/core/api-client'
import { RequestCancelled, RequestTimeout } from '@/core/api-client'

interface Task { abort: () => void }

/** 支付宝的超时是错误码 13，其他平台写在 errMsg 里 */
function failureOf(error: unknown) {
  const { errMsg = '', errorMessage = '', error: code } = (error ?? {}) as { errMsg?: string, errorMessage?: string, error?: number | string }
  const message = `${errMsg} ${errorMessage}`
  return `${code}` === '13' || /time ?(?:d )?out|超时/i.test(message) ? new RequestTimeout(message) : new Error(message)
}

/** 把平台的回调接口转成 Promise。取消时中止请求，不等平台回调 */
function run<Result>(signal: CancelSignal | undefined, start: (callbacks: { success: (result: Result) => void, fail: (error: unknown) => void }) => Task | undefined, onSettled?: () => void) {
  return new Promise<Result>((resolve, reject) => {
    if (signal?.aborted) return reject(new RequestCancelled())
    let task: Task | undefined
    const settle = (finish: () => void) => {
      signal?.removeEventListener('abort', cancel)
      onSettled?.()
      finish()
    }
    const cancel = () => settle(() => {
      reject(new RequestCancelled())
      task?.abort()
    })
    signal?.addEventListener('abort', cancel)
    task = start({
      success: result => settle(() => resolve(result)),
      fail: error => settle(() => reject(failureOf(error))),
    })
  })
}

export const sendRequest: Transport = ({ url, method, headers, body, signal }) => run<HttpReply>(signal, ({ success, fail }) => uni.request({
  url,
  method,
  header: headers,
  data: body as UniApp.RequestOptions['data'],
  timeout: 30_000,
  success: ({ statusCode, data }) => success({ status: statusCode, body: data }),
  fail,
}))

const MAX_TRANSFER = 10 * 60_000
const MAX_SILENCE = 30_000

/**
 * 大文件传得久，不按总时长判断，只看多久没有进度。
 * 有的平台不通知进度，所以收到第一次进度后才开始计时，在那之前只受 MAX_TRANSFER 限制。
 */
function runTransfer<Result>(
  signal: CancelSignal | undefined,
  onProgress: TransferProgress | undefined,
  start: (callbacks: { success: (result: Result) => void, fail: (error: unknown) => void }) => Task | undefined,
  watch: (task: Task, report: TransferProgress) => void,
) {
  let timer: ReturnType<typeof setTimeout> | undefined
  return run<Result>(signal, ({ success, fail }) => {
    const task = start({ success, fail })
    if (task) {
      watch(task, (done, total) => {
        clearTimeout(timer)
        timer = setTimeout(() => {
          fail({ errMsg: 'timeout' })
          task.abort()
        }, MAX_SILENCE)
        onProgress?.(done, total || undefined)
      })
    }
    return task
  }, () => clearTimeout(timer))
}

function parse(text: unknown): unknown {
  if (typeof text !== 'string') return text
  try {
    return JSON.parse(text)
  }
  catch {
    return undefined
  }
}

/** 出错时服务端返回的是 JSON 说明，平台照样存成文件，所以要读出来看。读不出来就当作文件 */
async function errorIn(file: string): Promise<unknown> {
  const text = await new Promise<unknown>((resolve) => {
    try {
      uni.getFileSystemManager().readFile({ filePath: file, encoding: 'utf8', success: ({ data }) => resolve(data), fail: () => resolve(undefined) })
    }
    catch {
      resolve(undefined)
    }
  })
  const body = typeof text === 'string' && text.trimStart().startsWith('{') ? parse(text) : undefined
  return typeof (body as { code?: unknown } | undefined)?.code === 'number' ? body : undefined
}

const isAttachment = (headers: Record<string, unknown> | undefined) => Object.keys(headers ?? {}).some(name => name.toLowerCase() === 'content-disposition')

/** 只有支付宝要求填写，它只区分这三种 */
function fileTypeOf(file: string) {
  if (/\.(?:mp4|mov|m4v)$/i.test(file)) return 'video'
  return /\.(?:mp3|m4a|aac|wav)$/i.test(file) ? 'audio' : 'image'
}

export const fileTransport: FileTransport = {
  async upload({ url, headers, file, fields, signal, onProgress }) {
    const { statusCode, data } = await runTransfer<UniApp.UploadFileSuccessCallbackResult>(
      signal,
      onProgress,
      callbacks => uni.uploadFile({
        url,
        header: headers,
        filePath: file,
        name: 'file',
        fileType: fileTypeOf(file),
        formData: fields,
        timeout: MAX_TRANSFER,
        ...callbacks,
      }),
      (task, report) => (task as UniApp.UploadTask).onProgressUpdate?.(({ totalBytesSent, totalBytesExpectedToSend }) => report(totalBytesSent, totalBytesExpectedToSend)),
    )
    return { status: Number(statusCode), body: parse(data) }
  },

  async download({ url, headers, signal, onProgress }) {
    let received: Record<string, unknown> | undefined
    const { statusCode, tempFilePath } = await runTransfer<UniApp.DownloadSuccessData>(
      signal,
      onProgress,
      callbacks => uni.downloadFile({ url, header: headers, timeout: MAX_TRANSFER, ...callbacks }),
      (task, report) => {
        const download = task as UniApp.DownloadTask
        download.onProgressUpdate?.(({ totalBytesWritten, totalBytesExpectedToWrite }) => report(totalBytesWritten, totalBytesExpectedToWrite))
        // 只有微信有
        download.onHeadersReceived?.(({ header }) => { received = header as Record<string, unknown> })
      },
    )
    // 支付宝成功时不返回状态码
    const status = Number(statusCode ?? 200)
    const succeeded = status >= 200 && status < 300
    if (succeeded && isAttachment(received)) return { file: tempFilePath }
    const body = await errorIn(tempFilePath)
    return succeeded && !body ? { file: tempFilePath } : { status, body }
  },
}
