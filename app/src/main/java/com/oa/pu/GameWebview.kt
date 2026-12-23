package com.oa.pu

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.util.AttributeSet
import android.webkit.*
import java.lang.Exception

class GameWebview : WebView {
    var mOnWebViewEventListener: OnWebViewEventListener? = null
    private var mFilePathCallback: ValueCallback<*>? = null

    constructor(context: Context) : super(context) {}
    constructor(context: Context, attrs: AttributeSet?) : super(context, attrs) {}
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int) : super(context, attrs, defStyleAttr) {}
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int, defStyleRes: Int) : super(context, attrs, defStyleAttr, defStyleRes) {}
    constructor(context: Context, attrs: AttributeSet?, defStyleAttr: Int, privateBrowsing: Boolean) : super(context, attrs, defStyleAttr, privateBrowsing) {}

    init {
        val webSettings = this.settings

        val chromeUA = "Mozilla/5.0 (Linux; Android 10; K) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"
        webSettings.userAgentString = chromeUA

        webSettings.javaScriptEnabled = true
        settings.loadsImagesAutomatically = true
        webSettings.allowContentAccess = true
        webSettings.allowFileAccess = true
        webSettings.allowFileAccessFromFileURLs = true
        webSettings.allowUniversalAccessFromFileURLs = true
        webSettings.domStorageEnabled = true
        webSettings.setSupportZoom(false)
        webSettings.displayZoomControls = false
        webSettings.builtInZoomControls = false
        webSettings.useWideViewPort = true
//        webSettings.setAppCacheEnabled(true)
        webSettings.javaScriptCanOpenWindowsAutomatically = true
        webSettings.mediaPlaybackRequiresUserGesture = false
        addJavascriptInterface(MyJSInterface(), "android")
        this.webViewClient = object : WebViewClient() {
            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                super.onPageStarted(view, url, favicon)

                evaluateJavascript(addJsCode(), null)
            }

            override fun onPageFinished(view: WebView?, url: String?) {
                super.onPageFinished(view, url)
            }

            override fun onPageCommitVisible(view: WebView?, url: String?) {
                super.onPageCommitVisible(view, url)
            }

            override fun onReceivedError(view: WebView?, errorCode: Int, description: String?, failingUrl: String?) {
                super.onReceivedError(view, errorCode, description, failingUrl)
            }

            override fun onReceivedError(view: WebView?, request: WebResourceRequest?, error: WebResourceError?) {
                super.onReceivedError(view, request, error)
            }

            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                return try {
                    val scheme = request?.url?.scheme
                    if (!(scheme!!.startsWith("http") || scheme.startsWith("https"))) {
                        Log.e("xxx", request.url.toString())
                        val intent = Intent(Intent.ACTION_VIEW, request.url)
                        context.startActivity(intent)
                        true
                    } else {
                        super.shouldOverrideUrlLoading(view, request)
                    }
                } catch (e: Exception) {
                    super.shouldOverrideUrlLoading(view, request)
                }
            }
        }
        this.webChromeClient = object : WebChromeClient() {

            override fun onReceivedTitle(view: WebView?, title: String?) {
                super.onReceivedTitle(view, title)
                mOnWebViewEventListener?.onShowTitle(title?:"")
            }

            override fun onShowFileChooser(webView: WebView?, filePathCallback: ValueCallback<Array<Uri>>?, fileChooserParams: FileChooserParams?): Boolean {
                mFilePathCallback = filePathCallback
                mOnWebViewEventListener!!.onShowFileChooser(filePathCallback, fileChooserParams)
                return true
            }

            override fun onHideCustomView() {
                super.onHideCustomView()
            }

            override fun onConsoleMessage(message: String?, lineNumber: Int, sourceID: String?) {
                super.onConsoleMessage(message, lineNumber, sourceID)
            }
        }
    }

    internal inner class MyJSInterface {
        @JavascriptInterface
        fun JsToNative(str: String) {
            Log.e("xxx", "MyWebView->JsToNative->$str")
            CallJsService.setJsInfo(str, "JsToNative")
        }
    }

    fun setmOnWebViewEventListener(listener: OnWebViewEventListener?) {
        mOnWebViewEventListener = listener
    }

    interface OnWebViewEventListener {
        fun onShowFileChooser(filePathCallback: ValueCallback<Array<Uri>>?, fileChooserParams: WebChromeClient.FileChooserParams?)

        fun onShowTitle(title:String)
    }

    fun addJsCode() = StringBuffer().apply { append(JSCode)}.toString()

    //将js注入进去
    val JSCode = """var callNative = function (className, functionName, ...args) {
	var data = {
		class: className,
		function: functionName
	};
	if (args.length > 0) {
		data["args"] = args[0];
	}
	return JSON.stringify(data);
};
var NativeWebview = (function () {
	function NativeWebview() {
		var _this = this;
		return _this;
	}
	NativeWebview.prototype.hide = function () {
		android.JsToNative(callNative("Webview", "hide", { id: this.id }));
	};
	NativeWebview.prototype.close = function (value) {
		android.JsToNative(callNative("Webview", "close", { id: this.id }));
	};
	NativeWebview.prototype.clear = function () {

	};
	return NativeWebview;
} ());

var plus = new Object();
plus.webview = new Object();
plus.webview.getWebviewById = function (id) {
	var webview = new NativeWebview();
	webview.id = id;
	return webview;
};
plus.webview.currentWebview = function () {
	var webview = new NativeWebview();
	return webview;
};

plus.storage = new Object();
plus.storage.setItem = function(key, value) {
    android.JsToNative(callNative("Storage", "setItem", { key: key, value: value }));
};

plus.device = new Object();
plus.device.setWakelock = function(bool) {

};
"""

}