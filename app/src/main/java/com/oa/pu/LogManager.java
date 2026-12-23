package com.oa.pu;

import android.content.Context;
import android.os.Bundle;

import androidx.annotation.NonNull;

import com.appsflyer.AppsFlyerLib;
import com.appsflyer.attribution.AppsFlyerRequestListener;
import com.xvnjxgv.twoghzr.BuildConfig;
import com.google.firebase.analytics.FirebaseAnalytics;
import com.google.gson.Gson;

import java.text.SimpleDateFormat;
import java.util.Map;

public class LogManager {

    public static void logEvent(String eventType, Context context) {
        logEvent(eventType, "", context);


    }
    public static void logEvent(String eventType, String jsonStr, Context context) {

        String result = eventType;
        FirebaseAnalytics.getInstance(context).logEvent(result, null);

        String afDevKey = BuildConfig.appFlyKey;
        if (afDevKey != null && !afDevKey.isEmpty()) {
            Log.Companion.e("xxx", "appsFlyerLogEvent................." + eventType);

            Map params = null;
            if (!("".equals(jsonStr) || jsonStr == null)) {
                params = new Gson().fromJson(jsonStr, Map.class);
            }
            AppsFlyerLib.getInstance().logEvent(context, eventType, params, new AppsFlyerRequestListener() {
                @Override
                public void onSuccess() {
                    Log.Companion.e("xxx", "af 打点 success");
                }

                @Override
                public void onError(int i, @NonNull String s) {
                    Log.Companion.e("xxx", "af打点失败 code->" + i + " message->" + s);
                }
            });
        }
    }


    public static void fireBaseLogEvent(String eventName, Map<String, String> params, Context context) {
        Bundle values = new Bundle();
        if(params!=null){
            for (String key : params.keySet()) {
                String value = params.get(key).toString();
                values.putString(key, value);
            }
        }
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        if(params == null){
            Log.Companion.e("xxx","api log："+ eventName);
        }else {
            Log.Companion.e("xxx","api log："+ eventName +":"+ params.get("msg"));
        }

        FirebaseAnalytics.getInstance(context).logEvent(eventName, values);
    }


}

