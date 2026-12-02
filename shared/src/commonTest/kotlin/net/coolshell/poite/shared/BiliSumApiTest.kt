package net.coolshell.poite.shared

import com.russhwolf.settings.MapSettings
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpMethod
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import io.ktor.http.content.OutgoingContent
import kotlinx.coroutines.test.runTest
import io.ktor.utils.io.toByteArray
import net.coolshell.poite.shared.core.cache.SettingsKvStore
import net.coolshell.poite.shared.feature.summary.data.BiliSumApi
import net.coolshell.poite.shared.feature.summary.data.BiliSumSettings
import net.coolshell.poite.shared.feature.summary.data.ConnectionException
import net.coolshell.poite.shared.feature.summary.data.normalizeServerUrl
import net.coolshell.poite.shared.feature.summary.domain.TaskStatus
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class BiliSumApiTest {
    private fun api(response: String, status: HttpStatusCode = HttpStatusCode.OK, onRequest: (io.ktor.client.request.HttpRequestData) -> Unit): BiliSumApi {
        val engine = MockEngine { request ->
            onRequest(request)
            respond(response, status, headersOf(HttpHeaders.ContentType, "application/json"))
        }
        return BiliSumApi(HttpClient(engine), BiliSumSettings(SettingsKvStore(MapSettings())).apply {
            save("https://sum.example.com/", "secret-token")
        })
    }

    @Test fun authenticatedLibraryAndFloatingDuration() = runTest {
        val result = api("""{"videos":[{"video_id":"v1","title":"测试视频","duration":4445.0,"latest_status":"completed","has_result":true}],"collections":[],"has_more":false}""") { request ->
            assertEquals("https://sum.example.com/api/v1/videos/library?limit=30&offset=0", request.url.toString())
            assertEquals("Bearer secret-token", request.headers[HttpHeaders.Authorization])
        }.library()
        assertEquals("v1", result.videos.single().id)
        assertEquals(4445.0, result.videos.single().duration)
        assertEquals(TaskStatus.COMPLETED, result.videos.single().latestStatus)
    }

    @Test fun probeParsesMultiPartAndCollection() = runTest {
        val result = api("""{"video":{"video_id":"v1","title":"合集内视频"},"cached":true,"requires_selection":true,"pages":[{"page":1,"title":"第一集","duration":12.5}],"collection":{"collection_id":"c1","title":"系列合集","item_count":3}}""") { request ->
            assertEquals(HttpMethod.Post, request.method)
            assertEquals("""{"url":"BV1test"}""", (request.body as OutgoingContent.ByteArrayContent).bytes().decodeToString())
        }.probe("BV1test")
        assertEquals(1, result.pages.single().page)
        assertEquals("c1", result.collection?.id)
    }

    @Test fun unauthorizedIsActionable() = runTest {
        val error = assertFailsWith<ConnectionException> {
            api("""{"detail":"需要输入 BiliSum 访问密钥。"}""", HttpStatusCode.Unauthorized) {}.testConnection()
        }
        assertEquals("访问密钥无效，请在设置页检查访问密钥", error.userMessage)
    }

    @Test fun noConfigurationDoesNotCallNetwork() = runTest {
        val settings = BiliSumSettings(SettingsKvStore(MapSettings()))
        val error = assertFailsWith<ConnectionException> {
            BiliSumApi(HttpClient(MockEngine { error("不应发起请求") }), settings).testConnection()
        }
        assertTrue(error.userMessage.contains("设置页"))
    }

    @Test fun normalizesAddressWithoutDuplicatingApiPrefix() {
        assertEquals("https://sum.example.com", normalizeServerUrl(" https://sum.example.com/ "))
        assertFailsWith<IllegalArgumentException> { normalizeServerUrl("sum.example.com") }
        assertFailsWith<IllegalArgumentException> { normalizeServerUrl("https://sum.example.com/api/v1") }
    }
}
