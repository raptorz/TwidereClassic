/*
 * 				Twi()dere - Twitter client for Android
 * 
 *  Copyright (C) 2012-2014 Mariotaku Lee <mariotaku.lee@gmail.com>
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

package org.mariotaku.twidere.activity

import android.annotation.SuppressLint
import android.app.Activity
import android.app.Dialog
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.os.Message
import android.util.Log
import android.view.*
import android.webkit.*
import android.widget.Toast
import org.attoparser.ParseException
import org.mariotaku.ktextension.dismissDialogFragment
import org.mariotaku.twidere.R
import org.mariotaku.twidere.TwidereConstants.*
import org.mariotaku.twidere.databinding.ActivityBrowserSignInBinding
import org.mariotaku.twidere.extension.applyDefault
import org.mariotaku.twidere.extension.onShow
import org.mariotaku.twidere.fragment.BaseDialogFragment
import org.mariotaku.twidere.util.OAuthPasswordAuthenticator
import org.mariotaku.twidere.util.webkit.DefaultWebViewClient
import java.io.IOException
import java.io.StringReader
import java.lang.ref.WeakReference

class BrowserSignInActivity : BaseActivity() {

    override val usesWindowBackgroundStatusBar = true

    private lateinit var binding: ActivityBrowserSignInBinding
    private var fanfouLoginPending = false

    private val isFanfouAuthorization: Boolean
        get() = intent.data?.takeIf { it.isHierarchical }?.getQueryParameter("oauth_callback") == FANFOU_CALLBACK_URL

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            android.R.id.home -> {
                finish()
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    @SuppressLint("AddJavascriptInterface")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityBrowserSignInBinding.inflate(layoutInflater)
        setContentView(binding.root)
        applyFixedActionBarInsets()
        binding.webView.webChromeClient = AuthorizationWebChromeClient(this)
        binding.webView.webViewClient = AuthorizationWebViewClient(this)
        binding.webView.isVerticalScrollBarEnabled = false
        if (!isFanfouAuthorization) {
            binding.webView.addJavascriptInterface(InjectorJavaScriptInterface(this), "injector")
        }
        binding.webView.settings.apply {
            applyDefault()
            setSupportMultipleWindows(true)
            if (isFanfouAuthorization) {
                domStorageEnabled = true
                useWideViewPort = true
                loadWithOverviewMode = true
                builtInZoomControls = true
                displayZoomControls = false
            }
        }

        if (isFanfouAuthorization && intent.data?.host == "fanfou.com") {
            CookieManager.getInstance().setAcceptCookie(true)
            fanfouLoginPending = savedInstanceState?.getBoolean(STATE_FANFOU_LOGIN_PENDING) ?: true
            val webState = savedInstanceState?.getBundle(STATE_FANFOU_WEB_VIEW)
            if (webState != null && binding.webView.restoreState(webState) != null) return
            if (fanfouLoginPending) {
                // An existing session opens the home page; otherwise Fanfou redirects to its
                // regular login form, which supports CAPTCHA and current login requirements.
                binding.webView.loadUrl(FANFOU_HOME_URL)
                return
            }
        }
        intent.dataString?.let { binding.webView.loadUrl(it) }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (isFanfouAuthorization) {
            outState.putBoolean(STATE_FANFOU_LOGIN_PENDING, fanfouLoginPending)
            outState.putBundle(STATE_FANFOU_WEB_VIEW, Bundle().also { binding.webView.saveState(it) })
        }
    }

    private fun continueFanfouAuthorization(view: WebView, url: String) {
        if (!fanfouLoginPending || view.url != url) return
        val uri = Uri.parse(url)
        if (uri.scheme != "https" || uri.host != "fanfou.com" || uri.path?.trimEnd('/') != "/home") return
        val authorizationUrl = intent.dataString ?: return
        fanfouLoginPending = false
        view.loadUrl(authorizationUrl)
    }

    override fun onDestroy() {
        binding.webView?.destroy()
        super.onDestroy()
    }

    override fun onResume() {
        super.onResume()
        binding.webView.onResume()
    }

    override fun onPause() {
        binding.webView.onPause()
        super.onPause()
    }

    private fun readOAuthPin(html: String): String? {
        try {
            val data = OAuthPasswordAuthenticator.OAuthPinData()
            OAuthPasswordAuthenticator.readOAuthPINFromHtml(StringReader(html), data)
            return data.oauthPin
        } catch (e: ParseException) {
            Log.w(LOGTAG, e)
        } catch (e: IOException) {
            Log.w(LOGTAG, e)
        }

        return null
    }

    private fun setLoadProgressShown(shown: Boolean) {
        binding.progressContainer.visibility = if (shown) View.VISIBLE else View.GONE
    }

    private fun setLoadProgress(progress: Int) {
        binding.loadProgress.progress = progress
    }

    internal class AuthorizationWebChromeClient(val activity: BrowserSignInActivity) : WebChromeClient() {
        override fun onProgressChanged(view: WebView, newProgress: Int) {
            super.onProgressChanged(view, newProgress)
            activity.setLoadProgress(newProgress)
        }

        override fun onCreateWindow(view: WebView, isDialog: Boolean, isUserGesture: Boolean, resultMsg: Message?): Boolean {
            val msgRef = WeakReference(resultMsg)
            activity.executeAfterFragmentResumed {
                val msg = msgRef.get() ?: return@executeAfterFragmentResumed
                val df = BrowserWindowDialogFragment()
                df.msg = msg
                df.show(it.supportFragmentManager, TAG_BROWSER_WINDOW)
            }
            return true
        }

        override fun onCloseWindow(window: WebView) {
            activity.executeAfterFragmentResumed {
                it.supportFragmentManager.dismissDialogFragment(TAG_BROWSER_WINDOW)
            }
        }
    }

    internal class AuthorizationWebViewClient(activity: BrowserSignInActivity) : DefaultWebViewClient<BrowserSignInActivity>(activity) {

        override fun onPageStarted(view: WebView, url: String, favicon: Bitmap?) {
            super.onPageStarted(view, url, favicon)
            activity.setLoadProgressShown(true)
        }

        override fun onPageFinished(view: WebView, url: String) {
            super.onPageFinished(view, url)
            activity.setLoadProgressShown(false)
            if (activity.isFanfouAuthorization) {
                activity.continueFanfouAuthorization(view, url)
            } else {
                view.loadUrl(INJECT_CONTENT)
            }
        }

        @Suppress("Deprecation", "OverridingDeprecatedMember")
        override fun onReceivedError(view: WebView, errorCode: Int, description: String?,
                failingUrl: String?) {
            super.onReceivedError(view, errorCode, description, failingUrl)
            val activity = activity
            Toast.makeText(activity, description, Toast.LENGTH_SHORT).show()
            activity.finish()
        }

        @Suppress("Deprecation", "OverridingDeprecatedMember")
        override fun shouldOverrideUrlLoading(view: WebView, url: String): Boolean {
            val data = Intent()
            data.putExtra(EXTRA_EXTRAS, activity.intent.getBundleExtra(EXTRA_EXTRAS))
            when {
                url.startsWith(FANFOU_CALLBACK_URL) -> {
                    val uri = Uri.parse(url)
                    val requestToken = activity.intent.getBundleExtra(EXTRA_EXTRAS)?.getString(EXTRA_REQUEST_TOKEN)
                    if (!activity.isFanfouAuthorization ||
                            requestToken.isNullOrEmpty() || uri.getQueryParameter("oauth_token") != requestToken) {
                        Toast.makeText(activity, R.string.message_toast_login_verification_failed, Toast.LENGTH_SHORT).show()
                        activity.setResult(Activity.RESULT_CANCELED)
                        activity.finish()
                        return true
                    }
                    uri.getQueryParameter("oauth_verifier")?.let { data.putExtra(EXTRA_OAUTH_VERIFIER, it) }
                }
                url.startsWith(OAUTH_CALLBACK_URL) -> {
                    val uri = Uri.parse(url)
                    val oauthVerifier = uri.getQueryParameter("oauth_verifier") ?: return false
                    data.putExtra(EXTRA_OAUTH_VERIFIER, oauthVerifier)
                }
                url.startsWith(MASTODON_CALLBACK_URL) -> {
                    val uri = Uri.parse(url)
                    val code = uri.getQueryParameter("code") ?: return false
                    data.putExtra(EXTRA_CODE, code)
                }
                url.startsWith(GITHUB_CALLBACK_URL) -> {
                    val uri = Uri.parse(url)
                    val code = uri.getQueryParameter("code") ?: return false
                    data.putExtra(EXTRA_CODE, code)
                }
                else -> return false
            }
            activity.setResult(Activity.RESULT_OK, data)
            activity.finish()
            return true
        }

    }

    internal class InjectorJavaScriptInterface(private val activity: BrowserSignInActivity) {

        @JavascriptInterface
        fun processHTML(html: String) {
            val oauthVerifier = activity.readOAuthPin(html)
            if (oauthVerifier != null) {
                val intent = activity.intent
                val data = Intent()
                data.putExtra(EXTRA_OAUTH_VERIFIER, oauthVerifier)
                data.putExtra(EXTRA_EXTRAS, intent.getBundleExtra(EXTRA_EXTRAS))
                activity.setResult(Activity.RESULT_OK, data)
                activity.finish()
            }
        }
    }

    class BrowserWindowDialogFragment : BaseDialogFragment() {

        var msg: Message? = null

        init {
            setStyle(STYLE_NO_TITLE, 0)
        }

        override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
            return inflater.inflate(R.layout.fragment_webview, container, false)
        }

        override fun onPause() {
            val webView: WebView? = view?.findViewById(R.id.webView)
            webView?.onPause()
            super.onPause()
        }

        override fun onResume() {
            super.onResume()
            val webView: WebView? = view?.findViewById(R.id.webView)
            webView?.onResume()
        }

        override fun onDestroy() {
            val webView: WebView? = view?.findViewById(R.id.webView)
            webView?.destroy()
            super.onDestroy()
        }

        override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
            val webView: WebView = view.findViewById(R.id.webView)
            val webSettings = webView.settings
            webSettings.applyDefault()
            webView.webViewClient = object : WebViewClient() {
                @Suppress("OverridingDeprecatedMember")
                override fun shouldOverrideUrlLoading(wv: WebView?, url: String?) = false

                override fun shouldOverrideUrlLoading(wv: WebView?, request: WebResourceRequest?) = false
            }
            webView.webChromeClient = object : WebChromeClient() {
                override fun onCloseWindow(window: WebView) {
                    dismiss()
                }
            }
        }

        override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
            val dialog = super.onCreateDialog(savedInstanceState)
            dialog.onShow {
                val window = it.window ?: return@onShow
                window.attributes = window.attributes?.apply {
                    width = WindowManager.LayoutParams.MATCH_PARENT
                }

                val msg = this.msg
                val transport = msg?.obj as? WebView.WebViewTransport ?: run {
                    dismiss()
                    return@onShow
                }
                transport.webView = it.findViewById<WebView>(R.id.webView)
                msg.sendToTarget()
            }
            return dialog
        }
    }

    companion object {

        private const val INJECT_CONTENT = "javascript:window.injector.processHTML('<head>'+document.getElementsByTagName('html')[0].innerHTML+'</head>');"
        private const val TAG_BROWSER_WINDOW = "browser_window"
        private const val FANFOU_HOME_URL = "https://fanfou.com/home"
        private const val STATE_FANFOU_LOGIN_PENDING = "fanfou_login_pending"
        private const val STATE_FANFOU_WEB_VIEW = "fanfou_web_view"

    }
}
