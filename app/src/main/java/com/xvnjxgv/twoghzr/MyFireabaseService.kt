package com.xvnjxgv.twoghzr

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.oa.pu.PrefsUtil

class MyFireabaseService :FirebaseMessagingService() {


    private val TAG: String = "xxx"

    // 一旦token有变化，onNewToken方法就会被回调
    override fun onNewToken(token: String) {
        super.onNewToken(token)

        Log.e(TAG, "new token $token")
        PrefsUtil.getInstance()?.putString("fcm_token",token)

    }
}