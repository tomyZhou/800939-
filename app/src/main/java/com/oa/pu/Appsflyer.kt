package com.oa.pu

import com.appsflyer.AppsFlyerConversionListener


class Appsflyer  : AppsFlyerConversionListener{

    override fun onConversionDataSuccess(p0: MutableMap<String, Any>?) {
        val channel = p0?.get("af_status").toString()

        Log.e("xxx","获取自然量:"+ channel);

        PrefsUtil.putString("status",channel);

        Log.e("xxx",p0.toString())
    }

    override fun onConversionDataFail(p0: String?) {
        val channel = "Organic"
        PrefsUtil.putString("status",channel);
    }

    override fun onAppOpenAttribution(p0: MutableMap<String, String>?) {}

    override fun onAttributionFailure(p0: String?) {}

}