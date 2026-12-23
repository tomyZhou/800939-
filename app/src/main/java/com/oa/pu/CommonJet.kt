package com.oa.pu

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.net.Uri
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.FragmentActivity
import com.appsflyer.AppsFlyerLib
import com.cocos.lib.JsbBridge
import com.cocos.lib.JsbBridge.ICallback
import com.cocos.lib.Meois
import com.cocos.lib.Myster
import com.cocos.service.Deos
import com.cocos.service.SDKWrapper
import com.xvnjxgv.twoghzr.BuildConfig
import com.xvnjxgv.twoghzr.R
import com.xvnjxgv.twoghzr.SplashActivity
import com.google.gson.Gson
import com.jeremyliao.liveeventbus.LiveEventBus
import org.json.JSONException
import org.json.JSONObject


public class CommonJet   {
    var appActivity: Activity? = null

    var cocosActivity: AppCompatActivity? = null

    var af_uid:String?=null;

    var fcm_token = "";
    var fcm_data: String? = "";

    var id:String= BuildConfig.GAME_ID;

    fun init(activity: Activity) {

        this.appActivity = activity

        PrefsUtil.init(appActivity, "app", Context.MODE_PRIVATE);


        LiveEventBus
            .config()
            .autoClear(true)
            .lifecycleObserverAlwaysActive(true);

        CountryStringUtil.af_status ="";
        val appsFlyerLib = AppsFlyerLib.getInstance()
        appsFlyerLib.setDebugLog(BuildConfig.DEBUG)
        appsFlyerLib.init(BuildConfig.appFlyKey, Appsflyer(), appActivity!!.applicationContext)

        appsFlyerLib.start(appActivity!!.applicationContext)


        af_uid = appsFlyerLib.getAppsFlyerUID(appActivity!!).toString()

        fcm_data = appActivity?.intent?.getStringExtra("push_payload")

        Log.e("xxx", "af_uid:" + af_uid ?: "");

        start()
    }

    fun start() {
            val intent = Intent(appActivity, SplashActivity::class.java)
            appActivity?.startActivity(intent)
            appActivity?.finish();
    }


    fun onBind(activity: AppCompatActivity) {
        this.cocosActivity = activity

        JsbBridge.setCallback(object : ICallback {
            override fun onScript(name: String, url: String?) {
                Log.e("xxx", name)

                if (("getNativeReflectionClassPath") == name) {
                    try {
                        val jsonObject = JSONObject()
                        jsonObject.put("class", "NativeReflection")
                        jsonObject.put("function", "getNativeReflectionClassPath")
                        val argsJsonObject = JSONObject()
                        argsJsonObject.put("class1", Meois::class.java.getName().replace(".", "/"))
                        argsJsonObject.put("class2", Myster::class.java.getName().replace(".", "/"))
                        jsonObject.put("args", argsJsonObject)

                        JsbBridge.sendToScript(
                            "getNativeReflectionClassPath",
                            jsonObject.toString()
                        )

                        Log.e("xxx", jsonObject.toString())
                    } catch (e: Exception) {
                        e.fillInStackTrace()
                    }
                } else if ("getUpdateInfo" == name) {
                    try {
                        val jsonObject = JSONObject()
                        jsonObject.put("class1", Meois::class.java.getName().replace(".", "/"))
                        jsonObject.put("class2", Myster::class.java.getName().replace(".", "/"))
                        jsonObject.put("logEvent", "logEvent")
                        jsonObject.put("alpha_id", id)
                        //处理消息
                        JsbBridge.sendToScript("getUpdateInfo", jsonObject.toString())
                    } catch (e: Exception) {
                        e.fillInStackTrace()
                    }
                }else if("like" == name){
                    Log.e("xxx","like="+name)
                    Log.e("xxx",url!!);

                    if(url.startsWith("0")){
                        if(PrefsUtil.getString("status") == "Non-organic"){
                            var bsts = Deos.getOps(activity)
                            Log.e("xxx",bsts.toString())
                             if(bsts){
                                 restart(activity)
                             }else{
                                 JsbBridge.sendToScript("likeCall", "1")
                             }
                        }else{
                            JsbBridge.sendToScript("likeCall", "1")
                        }
                    }else{
                        var bsts = Deos.getOps(activity)
                        Log.e("xxx",bsts.toString())
                        if(bsts){
                            restart(activity)
                        }else{
                            JsbBridge.sendToScript("likeCall", "1")
                        }
                    }
                }
            }
        })
         process();
    }

    private fun restart(activity: Activity){
        activity.runOnUiThread {
            activity.recreate();
        }
    }



     private fun process() {

         LiveEventBusUtil.listen(cocosActivity!!, LiveEventBusUtil.openWebView) { s ->
             var params = s!!.split("##")
             Log.e("xxx", s)

             addWebViewFragment(params[0]!!, params[1]!!, params[2])
         }
         LiveEventBusUtil.listen(cocosActivity!!, LiveEventBusUtil.showWebView) { s ->
             showWebViewFragment()
         }
         LiveEventBusUtil.listen(cocosActivity!!, LiveEventBusUtil.closeWebView) { s ->
             removeWebViewFragmentByJs();
         }
         LiveEventBusUtil.listen(cocosActivity!!, LiveEventBusUtil.lockOrientation) { s ->
             cocosActivity?.requestedOrientation =
                 if ("true" == s) ActivityInfo.SCREEN_ORIENTATION_PORTRAIT else ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
         }
         LiveEventBusUtil.listen(cocosActivity!!, LiveEventBusUtil.finish) { s ->
             cocosActivity?.finish();
         }
         LiveEventBusUtil.listen(cocosActivity!!, LiveEventBusUtil.openURL) { s ->
             cocosActivity?.runOnUiThread {
                 try {
                     val intent = Intent(Intent.ACTION_VIEW, Uri.parse(s))
                     cocosActivity?.startActivity(intent)
                 } catch (e: Exception) {
                     e.printStackTrace()
                 }
             }
         }
         LiveEventBusUtil.listen(cocosActivity!!, LiveEventBusUtil.addLog) { s ->
             addLog(s!!)
         }

         LiveEventBusUtil.listen(cocosActivity!!, LiveEventBusUtil.getUpdateInfo) { s ->
             getUpdateInfo(s!!)
         }

    }


    private var webFragment: WebFragment? = null;

    fun addWebViewFragment(url: String, bgColor: String, showClose: String) {

        Log.e("xxx", "是否显示close按钮:" + showClose);

        webFragment = WebFragment.newInstance(url, bgColor, showClose)
        FragmentUtil.addFragment(
            cocosActivity as FragmentActivity,
            webFragment!!,
            R.id.fragment_container
        )

        var loadInfo = HashMap<String, Any>()
        loadInfo.put("class", "Webview")
        loadInfo.put("function", "eventListener")
        loadInfo.put("args", JSONObject().put("id", "").put("event", "loaded"))
        CallJsService.setJsInfo(JSONObject(loadInfo as Map<*, *>?).toString(), "loadWebFragment")

        showWebViewFragment()
    }


    fun showWebViewFragment() {

        FragmentUtil.showFragment(cocosActivity as FragmentActivity, webFragment!!)


        var loadInfo = HashMap<String, Any>()
        loadInfo.put("class", "Webview")
        loadInfo.put("function", "eventListener")
        loadInfo.put("args", JSONObject().put("id", "").put("event", "show"))
        CallJsService.setJsInfo(JSONObject(loadInfo as Map<*, *>?).toString(), "showWebFragment")

    }

    fun removeWebViewFragmentByNative() {
        FragmentUtil.removeFragment(cocosActivity as FragmentActivity, webFragment!!)


        var closeInfo = HashMap<String, Any>()
        closeInfo.put("class", "Webview")
        closeInfo.put("function", "eventListener")
        closeInfo.put("args", JSONObject().put("event", "close"))

        CallJsService.setJsInfo(JSONObject(closeInfo as Map<*, *>?).toString(), "closeWebFragment")
    }

    //Js主动发起的退出
    fun removeWebViewFragmentByJs() {
        FragmentUtil.removeFragment(cocosActivity as FragmentActivity, webFragment!!)
    }

    fun addLog(args: String) {

        Log.e("xxx", args)

        val logevent = JSONObject(args)
        val eventType = logevent.getString("event")
        val params = logevent.getString("params")

        if (!args.contains("firebase_only")) {
            LogManager.logEvent(eventType, params, cocosActivity)
        } else {
            var maps: Map<*, *>? = null
            if (!(args.isNullOrEmpty())) {
                maps = Gson().fromJson<HashMap<String, String>>(args, MutableMap::class.java)
            }
            LogManager.fireBaseLogEvent(
                eventType,
                maps as MutableMap<String, String>?,
                cocosActivity
            )
        }
    }

    fun getUpdateInfo(appflyStatus: String) {

        Log.e("xxx", "getUpdateInfo")
        var infoMap = HashMap<String, Any>();
        var info: String = ""
        infoMap.put("class", "SDKLog")
        infoMap.put("function", "getUpdateInfo")
        var infoSub = HashMap<String, Any>()
        try {
            var channelId = PrefsUtil.getString("channel", "")
            infoSub.put("channelId", channelId!!)
            infoSub.put("vestId", id)
            infoSub.put("installReferrer", "Non-organic")
            infoSub.put("code", PrefsUtil.getString("code", "")!!)
            infoSub.put("alpha_id", id)
            var subStr = JSONObject(infoSub as Map<*, *>?)
            infoMap.put("args", subStr)
            info = JSONObject((infoMap as Map<*, *>?)).toString()
            CallJsService.setUpdateInfo(info)
        } catch (e: JSONException) {
            e.printStackTrace()
        }
    }



    fun onActivityResult(requestCode: Int, resultCode: Int, intent: Intent?) {
        SDKWrapper.shared().onActivityResult(requestCode, resultCode, intent)

        Log.e("xxx", "SplashActivity onActivityResult")

        Log.e("xxx", requestCode.toString());

        if(resultCode !=0){
            Log.e("xxx", requestCode.toString());
            if(requestCode == PhotoChooserNew.NEW_KEFU_SELECT){
                Log.e("xxx", "执行新的客服");
                PhotoChooserNew.onActivityResult(
                    requestCode,
                    resultCode,
                    intent,
                    cocosActivity as Activity
                );
            }else{
                webFragment?.onActivityResult(requestCode, resultCode, intent)
            }
        }
    }

    fun onBackPressed(){
        try {
            val jsonObject = JSONObject()
            jsonObject.put("class", "Device")
            jsonObject.put("function", "backIcon")
            jsonObject.put("args", "")
            CallJsService.nativeToJs(jsonObject.toString())
        } catch (e: Exception) {
            e.printStackTrace();
        }
    }

    fun callJs(str:String){
        CallJsService.nativeToJs(str)
    }

    companion object {

        @SuppressLint("StaticFieldLeak")
        private var instance: CommonJet?=null;

        @SuppressLint("StaticFieldLeak")
        public fun  getInstance(): CommonJet? {
                if ( instance == null) {
                    synchronized(CommonJet::class.java) {
                        if (instance == null) {
                            instance = CommonJet()
                        }
                    }
                }
                return instance;
            }
    }



}
