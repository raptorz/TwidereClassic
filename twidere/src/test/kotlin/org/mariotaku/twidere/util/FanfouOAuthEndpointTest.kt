package org.mariotaku.twidere.util

import org.junit.Assert.assertEquals
import org.junit.Test
import org.mariotaku.microblog.library.MicroBlog
import org.mariotaku.restfu.oauth.OAuthEndpoint
import org.mariotaku.twidere.extension.model.getEndpoint
import org.mariotaku.twidere.model.account.cred.OAuthCredentials

class FanfouOAuthEndpointTest {
    @Test
    fun officialFanfouHostsUseHttpsTransportAndHttpSignature() {
        for (format in listOf("http://api.fanfou.com/", "https://api2.fanfou.com/", "https://api.fanfou.com/")) {
            val login = MicroBlogAPIFactory.getOAuthSignInEndpoint(format, true) as OAuthEndpoint
            assertEquals("https://fanfou.com/", login.url)
            assertEquals("http://fanfou.com/", login.signUrl)

            val credentials = OAuthCredentials().apply {
                api_url_format = format
                no_version_suffix = true
                same_oauth_signing_url = true
            }
            val rest = credentials.getEndpoint(MicroBlog::class.java) as OAuthEndpoint
            assertEquals("https://api.fanfou.com/", rest.url)
            assertEquals("http://api.fanfou.com/", rest.signUrl)
        }
    }

    @Test
    fun unrelatedHostsKeepTheirSigningConfiguration() {
        val endpoint = MicroBlogAPIFactory.getOAuthSignInEndpoint("https://example.invalid/", true) as OAuthEndpoint
        assertEquals("https://example.invalid/", endpoint.url)
        assertEquals(endpoint.url, endpoint.signUrl)
    }
}
