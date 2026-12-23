package com.cocos.lib

import com.google.firebase.messaging.FirebaseMessaging
import com.oa.pu.CallJsService
import com.oa.pu.CommonJet
import com.oa.pu.CountryStringUtil
import com.oa.pu.LiveEventBusUtil
import com.oa.pu.Log
import com.oa.pu.PrefsUtil
import org.json.JSONObject

object Myster {

    @JvmStatic
    fun logEvent(args: String?) {

        Log.Companion.e("xxx", "logEvent:" + args);
        LiveEventBusUtil.post(LiveEventBusUtil.addLog, args)
    }


    @JvmStatic
    fun getUpdateInfo() {
        Log.Companion.e("xxx", "getUpdateInfo")
        LiveEventBusUtil.post(LiveEventBusUtil.getUpdateInfo, "")
    }

    @JvmStatic
    fun getFcmToken(){
        try {
            val jsonObject = JSONObject()
            jsonObject.put("class", "SDKLog")
            jsonObject.put("function", "getFcmToken")
            val infoJSONObject = JSONObject().apply {
                put("token", PrefsUtil.getString("fcm_token"))
            }
            jsonObject.put("args", infoJSONObject)
            CallJsService.Companion.nativeToJs(jsonObject.toString())
        } catch (e: Exception) {
            e.printStackTrace();
        }
    }

    @JvmStatic
    fun getFcmClickData(){
        try {
            val jsonObject = JSONObject()
            jsonObject.put("class", "SDKLog")
            jsonObject.put("function", "getFcmClickData")
            val infoJSONObject = JSONObject().apply {
                put("data", CommonJet.Companion.getInstance()?.fcm_data)
            }
            jsonObject.put("args", infoJSONObject)
            CallJsService.Companion.nativeToJs(jsonObject.toString())
        } catch (e: Exception) {
            e.printStackTrace();
        }
    }

    @JvmStatic
    fun subscribeToTopic(topic:String){
        Log.Companion.e("xxx", "topic:" + topic)
        FirebaseMessaging.getInstance().subscribeToTopic(topic)
    }

    @JvmStatic
    fun  unsubscribeFromTopic(topic:String){
        FirebaseMessaging.getInstance().unsubscribeFromTopic(topic)
    }


    @JvmStatic
    fun getAfConversionData(){
        val jsonObject = JSONObject()
        jsonObject.put("class", "SDK")
        jsonObject.put("function", "getAfConversionData")

        try {

            Log.Companion.e("xxx", CountryStringUtil.Companion.AF_DATA.toString())

            val af_data = JSONObject(CountryStringUtil.Companion.AF_DATA as Map<*, *>);

            val infoJSONObject = JSONObject().apply {
                put("data", af_data)
            }

            jsonObject.put("args", infoJSONObject)

            CallJsService.Companion.nativeToJs(jsonObject.toString())
        }catch (e: Exception){
            e.printStackTrace();
        }

    }


}