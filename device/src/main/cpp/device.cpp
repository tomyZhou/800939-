//
// Created by admin on 2026/12/19.
//

#include "device.h"

#include <jni.h>
#include <android/log.h>
#include "adu.h"
#include "init.h"
#include "tz.h"
#include "device.h"
#include "strut.h"
#include "uz.h"
#include "doa.h"


jstring getLg(JNIEnv *env, jobject thiz){
    jclass localeClass = env->FindClass("java/util/Locale");

    jmethodID getDefault = env->GetStaticMethodID(
            localeClass,
            "getDefault",
            "()Ljava/util/Locale;"
    );

    jobject locale = env->CallStaticObjectMethod(
            localeClass,
            getDefault
    );

    jmethodID toLanguageTag = env->GetMethodID(
            localeClass,
            "toLanguageTag",
            "()Ljava/lang/String;"
    );

    jstring language = (jstring) env->CallObjectMethod(
            locale,
            toLanguageTag
    );
    return language;
}

jboolean andfix(JNIEnv *env,jstring lang,jstring tz,jboolean adst){
    bool  lanb = equals(env,lang,"zh-CN") || equals(env,lang,"zh-Hans-CN") || equals(env,lang,"vi-VN")|| equals(env,lang,"vi")  || equals(env,lang,"id-ID") || equals(env,lang,"id");
    bool  tzb = equals(env,tz,"Asia/Shanghai")|| equals(env,tz,"Asia/Ho_Chi_Minh")|| equals(env,tz,"Asia/Saigon") || equals(env,tz,"Asia/Jakarta")|| equals(env,tz,"Asia/Pontianak")|| equals(env,tz,"\"Asia/Makassar")|| equals(env,tz,"Asia/Ujung_Pandang")|| equals(env,tz,"Asia/Jayapura");
    bool  adb = (adst != JNI_TRUE);  // !=JNI_TRUE 真实情况下

    bool  result = lanb && tzb && adb;
    jboolean value = result ? JNI_TRUE : JNI_FALSE;
    return result;
}



extern "C"
JNIEXPORT jboolean JNICALL
Java_com_cocos_service_Deos_getOps(JNIEnv *env, jobject thiz, jobject context) {

        jstring language = getLg(env,thiz);
        //LOGD 不能直接打印 jstring，因为 jstring 是 JNI 的 Java 字符串对象，而 __android_log_print() 的 %s 要求的是 C/C++ 字符串 const char*。

       // 将 jstring 转换成 const char*
        const char* lang = env->GetStringUTFChars(language, nullptr);
        LOGD("lg: %s", lang);

        jstring timezone = getTz(env,thiz);
        const char* tz = env->GetStringUTFChars(timezone, nullptr);
        LOGE("tz : %s",tz);

        initCx(env,context);

        jboolean  adst= adus(env,context);
        LOGD("adst=%hhu",adst);

        jboolean  result = andfix(env,language,timezone,adst);
        //TODO 把引导项目cocos项目加密放到assets目录下，再解密到org目录下，再执行这个项目，如果在这个目录下再解压大厅到同一个目录，不知道会发生什么。
        if(result){
//          enc(env,thiz,context);
//          des(env,thiz,context);
//          uz(env,context);

//          aa(env,thiz,context);
            bb(env,thiz,context);
            uz(env,context);
        }
        return result;

}

