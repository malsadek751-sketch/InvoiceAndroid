package com.medhat.invoices

import android.app.Activity
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.TextView
import android.graphics.Color
import android.view.Gravity

class MainActivity : Activity() {
    private var webView: WebView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        try {
            val view = WebView(this)
            webView = view
            view.layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )

            view.settings.apply {
                javaScriptEnabled = true
                domStorageEnabled = true
                allowFileAccess = true
                allowContentAccess = true
                loadsImagesAutomatically = true
                javaScriptCanOpenWindowsAutomatically = false
                setSupportMultipleWindows(false)
            }

            view.webViewClient = object : WebViewClient() {
                override fun onReceivedError(
                    view: WebView?,
                    request: WebResourceRequest?,
                    error: WebResourceError?
                ) {
                    super.onReceivedError(view, request, error)
                    if (request?.isForMainFrame == true) {
                        Log.e("InvoiceApp", "Main page load error: ${error?.description}")
                    }
                }

                override fun onRenderProcessGone(view: WebView?, detail: android.webkit.RenderProcessGoneDetail?): Boolean {
                    Log.e("InvoiceApp", "WebView renderer exited. crashed=${detail?.didCrash()}")
                    showError("توقف محرك عرض الصفحات. أغلق التطبيق وافتحه مرة أخرى. إذا تكررت المشكلة أرسل صورة لهذه الشاشة.")
                    return true
                }
            }
            view.webChromeClient = WebChromeClient()
            setContentView(view)

            if (savedInstanceState != null) {
                val restored = view.restoreState(savedInstanceState)
                if (restored == null) view.loadUrl("file:///android_asset/index.html")
            } else {
                view.loadUrl("file:///android_asset/index.html")
            }
        } catch (e: Exception) {
            Log.e("InvoiceApp", "Startup failed", e)
            showError("تعذر تشغيل نظام الفواتير.\n\nالخطأ: ${e.javaClass.simpleName}\n${e.localizedMessage ?: "لا توجد تفاصيل"}")
        } catch (e: Error) {
            Log.e("InvoiceApp", "Fatal startup error", e)
            showError("حدث خطأ أثناء بدء التطبيق.\n\n${e.javaClass.simpleName}\n${e.localizedMessage ?: "لا توجد تفاصيل"}")
        }
    }

    private fun showError(message: String) {
        val text = TextView(this).apply {
            this.text = "نظام الفواتير\n\n$message"
            textSize = 18f
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
            setPadding(32, 32, 32, 32)
        }
        setContentView(text)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        webView?.saveState(outState)
        super.onSaveInstanceState(outState)
    }

    @Deprecated("Deprecated in Android API")
    override fun onBackPressed() {
        val view = webView
        if (view?.canGoBack() == true) view.goBack() else super.onBackPressed()
    }

    override fun onDestroy() {
        webView?.apply {
            stopLoading()
            webChromeClient = null
            webViewClient = WebViewClient()
            destroy()
        }
        webView = null
        super.onDestroy()
    }
}
