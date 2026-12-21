/*
 *             Twidere - Twitter client for Android
 *
 *  Copyright (C) 2012-2017 Mariotaku Lee <mariotaku.lee@gmail.com>
 *
 *  This program is free software: you can redistribute it and/or modify
 *  it under the terms of the GNU General Public License as published by
 *  the Free Software Foundation, either version 3 of the License, or
 *  (at your option) any later version.
 *
 *  This program is distributed in the hope that it will be useful,
 *  but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  GNU General Public License for more details.
 *
 *  You should have received a copy of the GNU General Public License
 *  along with this program.  If not, see <http://www.gnu.org/licenses/>.
 */

package org.mariotaku.twidere.util

import android.content.Context
import org.mariotaku.microblog.library.MicroBlogException
import org.mariotaku.microblog.library.mastodon.Mastodon
import org.mariotaku.microblog.library.mastodon.model.RegisteredApplication
import org.mariotaku.microblog.library.twitter.auth.EmptyAuthorization
import org.mariotaku.restfu.http.Endpoint
import org.mariotaku.twidere.TwidereConstants.*
import org.mariotaku.twidere.annotation.AccountType
import org.mariotaku.twidere.extension.model.newMicroBlogInstance
import java.io.IOException

/**
 * Created by mariotaku on 2017/4/17.
 */

class MastodonApplicationRegistry(private val context: Context) {
    private val preferences = context.getSharedPreferences(ETAG_MASTODON_APPS_PREFERENCES_NAME,
            Context.MODE_PRIVATE)

    @Throws(MicroBlogException::class)
    fun getOrFetch(host: String, scopes: Array<String>, redirectUri: String): RegisteredApplication {
        // Retain existing browser-login registrations, and cache other redirect URIs separately.
        val key = if (redirectUri == MASTODON_CALLBACK_URL) host else "$host|$redirectUri"
        preferences.getString(key, null)?.let { json ->
            try {
                JsonSerializer.parse(json, RegisteredApplication::class.java)?.let { return it }
            } catch (e: IOException) {
                // Re-register if the cached application can no longer be decoded.
            }
        }
        val endpoint = Endpoint("https://$host/api/")
        val mastodon = newMicroBlogInstance(context, endpoint, EmptyAuthorization(),
                AccountType.MASTODON, Mastodon::class.java)
        val registered = mastodon.registerApplication(TWIDERE_APP_NAME, redirectUri,
                scopes, TWIDERE_PROJECT_URL)
        preferences.edit().putString(key, JsonSerializer.serialize(registered, RegisteredApplication::class.java)).apply()
        return registered
    }
}
