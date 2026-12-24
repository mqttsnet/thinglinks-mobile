package com.mqttsnet.thinglinks.core.network

import io.ktor.http.HttpMethod
import kotlinx.io.buffered
import kotlinx.io.files.Path
import kotlinx.io.files.SystemFileSystem
import kotlin.coroutines.cancellation.CancellationException

/** 传输进度。[total] 为 null 表示服务端没有说明大小 */
public fun interface TransferProgress {
    public fun update(done: Long, total: Long?)
}

/** 上传和下载，请求头、令牌刷新和错误处理与普通请求相同。取消协程就会停止 */
public class FileTransfer internal constructor(private val api: ApiClient) {
    /**
     * 上传不自动重试，避免重复保存。
     *
     * @param file 本机文件的完整路径
     * @return 服务端返回的内容，JSON 格式
     */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun upload(path: String, file: String, name: String, contentType: String, fields: Map<String, String> = emptyMap(), progress: TransferProgress? = null): String =
        api.upload(path, UploadFile(Path(file), name, contentType), fields, progress).toString()

    /**
     * 先写到临时文件，完整下载后才替换 [file]，中断时不会留下半个文件。
     *
     * @param file 保存到哪里，完整路径，目录要已经存在
     */
    @Throws(ApiException::class, CancellationException::class)
    public suspend fun download(path: String, file: String, query: Map<String, String?> = emptyMap(), progress: TransferProgress? = null) {
        val target = Path(file)
        val partial = Path("$file.part")
        try {
            SystemFileSystem.sink(partial).buffered().use { sink -> api.download(HttpMethod.Get, path, query, sink, progress) }
            SystemFileSystem.atomicMove(partial, target)
        } finally {
            SystemFileSystem.delete(partial, mustExist = false)
        }
    }
}

internal class UploadFile(val path: Path, val name: String, val contentType: String)
