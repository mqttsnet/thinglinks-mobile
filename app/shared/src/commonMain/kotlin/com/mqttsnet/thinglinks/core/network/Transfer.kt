package com.mqttsnet.thinglinks.core.network

import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.network.sockets.SocketTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.HttpTimeoutConfig
import io.ktor.client.plugins.timeout
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.forms.InputProvider
import io.ktor.client.request.forms.MultiPartFormDataContent
import io.ktor.client.request.forms.formData
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.http.ContentType
import io.ktor.http.Headers
import io.ktor.http.HttpHeaders
import io.ktor.http.contentLength
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.utils.io.readBuffer
import kotlinx.io.Sink
import kotlinx.io.buffered
import kotlinx.io.files.SystemFileSystem

private const val CHUNK = 64L * 1024

internal val Throwable?.isTimeout: Boolean
    get() = this is HttpRequestTimeoutException || this is ConnectTimeoutException || this is SocketTimeoutException

/** 大文件传得久，不限制总时长，只限制多久没有动静 */
internal fun HttpRequestBuilder.unlimited() = timeout {
    requestTimeoutMillis = HttpTimeoutConfig.INFINITE_TIMEOUT_MS
    socketTimeoutMillis = 30_000
}

internal fun multipart(file: UploadFile, fields: Map<String, String>) = MultiPartFormDataContent(
    formData {
        fields.forEach { (name, value) -> append(name, value) }
        val headers = Headers.build {
            append(HttpHeaders.ContentType, file.contentType)
            // 名称里的引号和换行会破坏请求头
            append(HttpHeaders.ContentDisposition, "filename=\"${file.name.replace(Regex("[\"\\\\\r\n]"), "_")}\"")
        }
        append("file", InputProvider(SystemFileSystem.metadataOrNull(file.path)?.size) { SystemFileSystem.source(file.path).buffered() }, headers)
    },
)

/** 出错时返回的是 JSON 说明，不是文件 */
internal val HttpResponse.isFile: Boolean
    get() = status.isSuccess() && (headers[HttpHeaders.ContentDisposition] != null || contentType()?.match(ContentType.Application.Json) != true)

internal suspend fun HttpResponse.copyTo(sink: Sink, progress: TransferProgress?) {
    val channel = bodyAsChannel()
    val total = contentLength()
    var done = 0L
    while (true) {
        val chunk = channel.readBuffer(CHUNK)
        if (chunk.exhausted()) break
        done += chunk.transferTo(sink)
        progress?.update(done, total)
    }
}
