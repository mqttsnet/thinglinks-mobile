import type { CancelSignal } from './abort'
import type { OutgoingRequest, RequestOptions, Send } from './api-client'
import type { HttpReply, Reply } from './api-error'
import { dataOf, unavailable } from './api-error'

/** 传输进度。不知道总大小时 total 为 undefined */
export type TransferProgress = (done: number, total: number | undefined) => void

export interface TransferOptions {
  signal?: CancelSignal
  onProgress?: TransferProgress
}

interface FileRequest extends OutgoingRequest { onProgress?: TransferProgress }

/** 下载好的文件，file 是本机路径 */
export interface DownloadedFile { file: string }

/** 上传和下载由平台实现。下载出错时服务端返回的是 JSON 说明，不是文件，这时返回 HttpReply */
export interface FileTransport {
  upload: (request: FileRequest & { file: string, fields?: Record<string, string> }) => Promise<HttpReply>
  download: (request: FileRequest) => Promise<HttpReply | DownloadedFile>
}

export const createFileClient = (files: FileTransport | undefined, send: Send) => ({
  /** 上传不自动再试，避免重复保存。file 是本机文件的路径 */
  upload: <T>(path: string, file: string, { fields, signal, onProgress }: TransferOptions & { fields?: Record<string, string> } = {}) =>
    send('POST', path, { signal }, request => files!.upload({ ...request, file, fields, onProgress }), reply => dataOf(path, reply as Reply) as T),

  /** 返回临时文件的路径，只在这次启动期间有效，要长期保留用 uni.saveFile。没有下载完不会得到文件 */
  download: (path: string, { query, signal, onProgress }: TransferOptions & Pick<RequestOptions, 'query'> = {}) =>
    send('GET', path, { query, signal }, request => files!.download({ ...request, onProgress }), (reply) => {
      if ('file' in reply) return reply.file
      dataOf(path, reply)
      throw unavailable()
    }),
})
