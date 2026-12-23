package com.oa.pu

import android.util.Log
import com.xvnjxgv.twoghzr.BuildConfig

class Log {
    companion object{
        fun e(tag:String,msg:String){
            if(BuildConfig.DEBUG){
                Log.e(tag,msg)
            }
        }
    }
}