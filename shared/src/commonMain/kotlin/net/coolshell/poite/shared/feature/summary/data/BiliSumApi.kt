package net.coolshell.poite.shared.feature.summary.data

import io.ktor.client.HttpClient
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.request
import io.ktor.serialization.kotlinx.json.json
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.client.call.body
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.HttpMethod
import io.ktor.http.isSuccess
import io.ktor.http.takeFrom
import io.ktor.http.content.TextContent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import net.coolshell.poite.shared.core.cache.KvStore
import net.coolshell.poite.shared.feature.summary.domain.BatchRequest
import net.coolshell.poite.shared.feature.summary.domain.BatchResponse
import net.coolshell.poite.shared.feature.summary.domain.ProbeRequest
import net.coolshell.poite.shared.feature.summary.domain.ProbeResponse
import net.coolshell.poite.shared.feature.summary.domain.TaskCreateRequest
import net.coolshell.poite.shared.feature.summary.domain.TaskDetail
import net.coolshell.poite.shared.feature.summary.domain.TaskProgress
import net.coolshell.poite.shared.feature.summary.domain.TaskSummary
import net.coolshell.poite.shared.feature.summary.domain.VideoCollection
import net.coolshell.poite.shared.feature.summary.domain.VideoDetail
import net.coolshell.poite.shared.feature.summary.domain.VideoLibrary

class ConnectionException(val userMessage: String) : Exception(userMessage)

class BiliSumSettings(private val kv: KvStore) {
    private val _state = MutableStateFlow(read())
    val state: StateFlow<ConnectionConfig> = _state.asStateFlow()

    private fun read() = ConnectionConfig(
        serverUrl = kv.getString("bilisum.server_url"),
        token = kv.getString("bilisum.access_token"),
    )

    fun save(serverUrl: String, token: String): ConnectionConfig {
        val config = ConnectionConfig(normalizeServerUrl(serverUrl), token.trim())
        kv.putString("bilisum.server_url", config.serverUrl)
        kv.putString("bilisum.access_token", config.token)
        _state.value = config
        return config
    }
}

data class ConnectionConfig(val serverUrl: String = "", val token: String = "") {
    val configured get() = serverUrl.isNotBlank()
}

fun normalizeServerUrl(input: String): String {
    val value = input.trim().trimEnd('/')
    require(value.startsWith("https://") || value.startsWith("http://")) {
        "请输入以 http:// 或 https:// 开头的服务地址"
    }
    require(!value.contains("@") && value.substringAfter("://").isNotBlank()) { "服务地址格式不正确" }
    require(!value.endsWith("/api/v1")) { "服务地址不需要包含 /api/v1" }
    return value
}

/** 独立 bilisum 客户端：不能复用 coolshell 的默认 HttpClient。 */
fun createBiliSumClient() = HttpClient {
    expectSuccess = false
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true; encodeDefaults = false })
    }
    install(HttpTimeout) {
        requestTimeoutMillis = 30_000
        connectTimeoutMillis = 10_000
        socketTimeoutMillis = 120_000
    }
}

class BiliSumApi(
    private val client: HttpClient,
    private val settings: BiliSumSettings,
) {
    private suspend fun request(path: String, method: HttpMethod = HttpMethod.Get, builder: HttpRequestBuilder.() -> Unit = {}): String {
        val config = settings.state.value
        if (!config.configured) throw ConnectionException("请先在设置页配置 bilisum 服务地址")
        return try {
            val response = client.request(HttpRequestBuilder().apply {
                url.takeFrom("${config.serverUrl}/api/v1/$path")
                this.method = method
                if (config.token.isNotBlank()) header("Authorization", "Bearer ${config.token}")
                builder()
            })
            val body = response.bodyAsText()
            if (!response.status.isSuccess()) {
                val message = when (response.status.value) {
                    401, 403 -> "访问密钥无效，请在设置页检查访问密钥"
                    404 -> "视频链接无法解析，请检查链接是否有效"
                    else -> "请求失败（${response.status.value}），请稍后重试"
                }
                throw ConnectionException(message)
            }
            body
        } catch (e: ConnectionException) {
            throw e
        } catch (e: Exception) {
            throw ConnectionException("无法连接 bilisum 服务，请检查服务地址和网络")
        }
    }

    private val json = Json { ignoreUnknownKeys = true }
    private inline fun <reified T> decode(body: String): T = try {
        json.decodeFromString(body)
    } catch (e: Exception) {
        throw ConnectionException("服务响应格式不兼容，请升级 bilisum 服务")
    }

    suspend fun testConnection() {
        decode<VideoLibrary>(request("videos/library") { parameter("limit", 1) })
    }

    suspend fun library(query: String = "", status: String = "", limit: Int = 30, offset: Int = 0): VideoLibrary =
        decode(request("videos/library") {
            if (query.isNotBlank()) parameter("q", query)
            if (status.isNotBlank()) parameter("status", status)
            parameter("limit", limit)
            parameter("offset", offset)
        })

    suspend fun video(id: String): VideoDetail = decode(request("videos/$id"))
    suspend fun tasks(id: String): List<TaskSummary> = decode(request("videos/$id/tasks"))
    suspend fun task(id: String): TaskDetail = decode(request("tasks/$id"))
    suspend fun progress(id: String): TaskProgress = decode(request("tasks/$id/progress"))
    suspend fun collection(id: String): VideoCollection = decode(request("videos/collections/$id"))
    suspend fun probe(url: String): ProbeResponse = decode(request("videos/probe", HttpMethod.Post) {
                contentType(ContentType.Application.Json)
                        setBody(TextContent(json.encodeToString(ProbeRequest.serializer(), ProbeRequest(url)), ContentType.Application.Json))
    })
    suspend fun createTask(videoId: String, pageNumber: Int?): TaskDetail = decode(request("videos/$videoId/tasks", HttpMethod.Post) {
        contentType(ContentType.Application.Json)
        setBody(TextContent(json.encodeToString(TaskCreateRequest.serializer(), TaskCreateRequest(pageNumber)), ContentType.Application.Json))
    })
    suspend fun createBatch(videoId: String, pages: List<Int>, confirm: Boolean = false): BatchResponse =
        decode(request("videos/$videoId/tasks/batch", HttpMethod.Post) {
            contentType(ContentType.Application.Json)
            setBody(TextContent(json.encodeToString(BatchRequest.serializer(), BatchRequest(pages, confirm)), ContentType.Application.Json))
        })
}

