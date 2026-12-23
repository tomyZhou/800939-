package com.oa.pu

import com.cocos.lib.CocosHelper
import com.cocos.lib.CocosJavascriptJavaBridge
import java.io.IOException
import java.net.URLEncoder
import kotlin.text.format

class CallJsService {

    companion object {

        fun setUpdateInfo(info:String){
            nativeToJs(info)
        }

        fun setDeviceInfo(info:String){
            nativeToJs(info)
        }

        fun hideWebView(info:String){
            nativeToJs(info)
        }

        fun setJsInfo(info:String,eventName:String){
            nativeToJs(info)
        }

        fun nativeToJs(message: String?) {
            CocosHelper.runOnGameThread {
                try {

                    Log.e("xxx",message?:"");

                    val evalStr = String.format("handlerPlatformMessage(\"%s\")", URLEncoder.encode(message, "UTF-8"))

                    CocosJavascriptJavaBridge.evalString(evalStr)
                } catch (e: IOException) {
                    e.printStackTrace()
                }
            }
        }
    }
}