package com.oa.pu;

import android.content.Context;

import com.google.android.gms.ads.identifier.AdvertisingIdClient;
import com.google.android.gms.ads.identifier.AdvertisingIdClient.Info;

public class AdvertisingIdHelper {

    public static String getAdvertisingId(Context context) {

        String ad_id = "";
        Info adInfo = null;
        try {
                adInfo = AdvertisingIdClient.getAdvertisingIdInfo(context);
                ad_id = adInfo.getId();
                return ad_id;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return ad_id;

    }


}
