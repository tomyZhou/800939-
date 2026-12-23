package com.oa.pu

import androidx.lifecycle.LifecycleOwner
import com.jeremyliao.liveeventbus.LiveEventBus


object LiveEventBusUtil {

    fun listen(context: LifecycleOwner, key: String, callback: (String?) -> Unit) {
        LiveEventBus
            .get(key, String::class.java)
            .observe(context) { s -> callback.invoke(s); }
    }

    fun post(key: String, value: String? = "") {
        LiveEventBus.get<String>(key).post(value);
    }

    const val LIVE_EVENT_BUS_DIALOG = "DIALOG"
    const val LIVE_EVENT_BUS_ERROR = "ERROR"
    const val LIVE_EVENT_BUS_JS_LOG = "JS_LOG"
    const val LIVE_EVENT_BUS_GAME = "GAME"
    const val LIVE_EVENT_BUS_FIRST = "FIRST"
    const val LIVE_EVENT_BUS_CENTER = "CENTER"
//    const val LIVE_EVENT_BUS_UPDATE = "UPDATE"
    const val LIVE_EVENT_BUS_PROGRESS = "PROGRESS"
    const val LIVE_EVENT_BUS_AD = "AD"
    const val LIVE_EVENT_BUS_ACTIVITY_RESULT = "ACTIVITY_RESULT"

    const val createDownload = "createDownload"
    const val getInfo = "getInfo"
    const val startDownload = "startDownload"
    const val downloadAbort = "downloadAbort"
    const val downloadResume = "downloadResume"
    const val downloadPause = "downloadPause"
    const val openWebView = "openWebView"
    const val showWebView = "showWebView"
    const val closeWebView = "closeWebView"
    const val lockOrientation = "lockOrientation"
    const val finish = "finish"
    const val openURL = "openURL"
    const val downloadFile = "downloadFile"
    const val addLog = "addLog"
    const val getUpdateInfo = "getUpdateInfo"




}