// File generated from our OpenAPI spec by Stainless.

package dev.arcade.services.async.tools

import com.github.tomakehurst.wiremock.client.WireMock.get as httpGet
import com.github.tomakehurst.wiremock.client.WireMock.okJson
import com.github.tomakehurst.wiremock.client.WireMock.stubFor
import com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo
import com.github.tomakehurst.wiremock.junit5.WireMockRuntimeInfo
import com.github.tomakehurst.wiremock.junit5.WireMockTest
import dev.arcade.client.okhttp.ArcadeOkHttpClientAsync
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.ResourceLock

// The Engine no longer serves these endpoints, so the shared mock server can't either. The client
// methods still ship, so stub the responses to keep them tested.
@WireMockTest
@ResourceLock("https://github.com/wiremock/wiremock/issues/169")
internal class ScheduledServiceAsyncTest {

    @Test
    fun list(wmRuntimeInfo: WireMockRuntimeInfo) {
        stubFor(
            httpGet(urlPathEqualTo("/v1/scheduled_tools"))
                .willReturn(
                    okJson(
                        """{"items":[{"id":"id","tool_name":"tool_name"}],"limit":25,"offset":0,"page_count":1,"total_count":1}"""
                    )
                )
        )
        val client =
            ArcadeOkHttpClientAsync.builder()
                .baseUrl(wmRuntimeInfo.httpBaseUrl)
                .apiKey("My API Key")
                .build()
        val scheduledServiceAsync = client.tools().scheduled()

        val pageFuture = scheduledServiceAsync.list()

        val page = pageFuture.get()
        page.response().validate()
        assertThat(page.items().map { it.id().get() }).containsExactly("id")
    }

    @Test
    fun get(wmRuntimeInfo: WireMockRuntimeInfo) {
        stubFor(
            httpGet(urlPathEqualTo("/v1/scheduled_tools/id"))
                .willReturn(
                    okJson("""{"id":"id","attempts":[{"id":"attempt"}],"tool_name":"tool_name"}""")
                )
        )
        val client =
            ArcadeOkHttpClientAsync.builder()
                .baseUrl(wmRuntimeInfo.httpBaseUrl)
                .apiKey("My API Key")
                .build()
        val scheduledServiceAsync = client.tools().scheduled()

        val scheduledFuture = scheduledServiceAsync.get("id")

        val scheduled = scheduledFuture.get()
        scheduled.validate()
        assertThat(scheduled.id()).contains("id")
    }
}
