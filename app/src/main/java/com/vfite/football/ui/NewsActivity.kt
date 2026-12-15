package com.vfite.football.ui

import android.os.Bundle
import android.webkit.WebView
import androidx.appcompat.app.AppCompatActivity
import timber.log.Timber

class NewsActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_LINK = "link"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val url = intent.extras?.getString(EXTRA_LINK).orEmpty()
        if (url.isEmpty()) {
            finish()
            return
        }

        val myWebView = WebView(this)
        setContentView(myWebView)
        Timber.d("onCreate load url = $url")
        myWebView.loadUrl(url)
    }
}
