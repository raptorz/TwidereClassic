package org.mariotaku.twidere.activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import org.mariotaku.twidere.TwidereConstants.FANFOU_CALLBACK_URL

/** Returns browser authorization to the existing sign-in activity. */
class FanfouOAuthCallbackActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val callback = intent.data
        if (callback?.toString()?.startsWith(FANFOU_CALLBACK_URL) == true) {
            startActivity(Intent(this, BrowserSignInActivity::class.java).setData(callback)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP))
        }
        finish()
    }
}
