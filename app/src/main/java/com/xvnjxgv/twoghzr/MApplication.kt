package com.xvnjxgv.twoghzr

import android.app.Activity
import android.app.Application
import android.content.Context
import android.util.Log
import com.appsflyer.AppsFlyerLib
import com.cocos.lib.CocosTouchHandler.TAG
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.messaging.FirebaseMessaging
import com.oa.pu.Appsflyer
import com.oa.pu.PrefsUtil


class MApplication : Application() {

    companion object{
         var  mCurentActivity: Activity? = null
    }

    override fun onCreate() {
        super.onCreate()

        val appsFlyerLib = AppsFlyerLib.getInstance()
        appsFlyerLib.setDebugLog(BuildConfig.DEBUG)
        appsFlyerLib.setMinTimeBetweenSessions(5)
        appsFlyerLib.init(BuildConfig.appFlyKey, Appsflyer(), this)

        appsFlyerLib.start(this)


        FirebaseMessaging.getInstance().token.addOnCompleteListener(OnCompleteListener { task ->
            if (!task.isSuccessful) {
                Log.e(TAG, "Fetching FCM registration token failed", task.exception)
                return@OnCompleteListener
            }

            // Get new FCM registration token
            val token = task.result
            PrefsUtil.getInstance()?.putString("fcm_token",token)
        })

    }

    override fun getApplicationContext(): Context? {
        return super.getApplicationContext()
    }



}