package com.cocos.lib

import android.app.Activity
import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.media.MediaScannerConnection
import android.media.MediaScannerConnection.OnScanCompletedListener
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.FileUtils
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.provider.MediaStore
import android.util.DisplayMetrics
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.util.Locale
import android.provider.Settings
import com.xvnjxgv.twoghzr.BuildConfig
import com.oa.pu.AdvertisingIdHelper
import com.oa.pu.CallJsService
import com.oa.pu.CommonJet
import com.oa.pu.FileUtil
import com.oa.pu.LiveEventBusUtil
import com.oa.pu.Log
import com.oa.pu.PhotoChooserNew
import com.oa.pu.PrefsUtil
import java.io.File
import java.io.FileInputStream
import java.io.IOException

object Meois  {

    fun getResolution(activity: Activity): String {
        val windowManager = activity?.window?.windowManager
        val displayMetrics = DisplayMetrics()
        windowManager?.defaultDisplay?.getRealMetrics(displayMetrics)
        return "${displayMetrics.widthPixels}*${displayMetrics.heightPixels}"
    }


    @JvmStatic
    fun getInfo() {

        Log.Companion.e("xxx", "getInfo")

        val agentCode = PrefsUtil.getString("code")
        val systemLanguage: String = Locale.getDefault().getLanguage();
        val systemCountry: String = Locale.getDefault().getCountry();

        Log.Companion.e("xxx", "systemLanguage=" + systemLanguage)

        Log.Companion.e("xxx", "systemCountry =" + systemCountry);

        val lang = systemLanguage + (if (systemCountry.isEmpty()) "" else "-$systemCountry")

        Log.Companion.e("xxx-lang", lang)

//        val agentCode = 1092;
        val jsonObject = JSONObject()
        jsonObject.put("class", "Device")
        jsonObject.put("function", "info")
        val infoJSONObject = JSONObject().apply {
            put("androidSdkVersion", Build.VERSION.SDK_INT.toString())
            put("appVersionCode", BuildConfig.VERSION_CODE.toString())
            put("appVersionName", BuildConfig.VERSION_NAME)
            put("installTime", "")
            put("lang", lang)
            put("memory", "")
            put("model", Build.MODEL)
            put("nativeVersion", 1)
            put("nativeType", 3)
            put("network", "")
            put("operator", "")
            put("packageName", BuildConfig.APPLICATION_ID)
            put("platform", "android")
            put("resolution", "")
//            put("safeArea", getSafeArea())
            put("sdk", "1,2")
            put("systemVersionName", Build.VERSION.RELEASE)
            put("uuid", Settings.Secure.getString(CommonJet.Companion.getInstance()?.cocosActivity?.contentResolver, Settings.Secure.ANDROID_ID))
            put("version", Build.VERSION.RELEASE)
            put("versionCode", Build.VERSION.SDK_INT.toString())

            //添加几个信息。
            put("android_id", Settings.Secure.getString(CommonJet.Companion.getInstance()?.cocosActivity?.contentResolver, Settings.Secure.ANDROID_ID))
            put("ad_id",
                AdvertisingIdHelper.getAdvertisingId(CommonJet.Companion.getInstance()?.cocosActivity)
            )
            put("country_code", "VN")
            put("af_uid", CommonJet.Companion.getInstance()?.af_uid)
            put("brand", Build.BRAND)
            put("user_agent",System.getProperty("http.agent"));
            put("agentCode", agentCode)
        }
        jsonObject.put("args", JSONObject().apply { put("info", infoJSONObject.toString()) })
        CallJsService.Companion.nativeToJs(jsonObject.toString())
    }



    @JvmStatic
    fun createDownload(
        id: String,
        url: String,
        fileName: String,
        timeOut: Int,
        priority: Int,
        retry: Int,
        retryInterval: Int
    ) {

        Log.Companion.e("xxx", "createDownload")

        val jsonObject = JSONObject()
        jsonObject.put("class", "Download")
        jsonObject.put("function", "create")
        jsonObject.put("args", JSONObject().apply {
            put("id", id)
            put("url", url)
            put("fileName", fileName)
            put("timeout", timeOut)
            put("priority", priority)
            put("retry", retry)
            put("retryInterval", retryInterval)
        })
        FileUtil.addDownloadJob(id, jsonObject.toString())
    }

    @JvmStatic
    fun startDownload(id: String) {
        Log.Companion.e("xxx", "startDownload")
        FileUtil.startDownloadJob(id);
    }

    @JvmStatic
    fun downloadAbort(id: String) {
        Log.Companion.e("xxx", "downloadAbort")
        FileUtil.cancelDownloadJob(id)
    }

    @JvmStatic
    fun downloadResume(id: String) {
        Log.Companion.e("xxx", "downloadResume")

        startDownload(id)
    }

    @JvmStatic
    fun downloadPause(id: String) {
        Log.Companion.e("xxx", "downloadPause")
        downloadAbort(id)
    }

    @JvmStatic
    fun zipDecompress(id: String, fileName: String, targetPath: String) {
        CoroutineScope(Dispatchers.IO).launch { FileUtil.unZipJob(id, fileName, targetPath) }
    }
    @JvmStatic
    fun openWebView(url: String?) {
        Log.Companion.e("xxx", "openWebView1:" + url);

        openWebView(url!!, "", false)
    }

    @JvmStatic
    fun openWebView(url: String, bgColor: String = "", showClose: Boolean = false) {

        Log.Companion.e("xxx", "openWebView2:" + url);

        Log.Companion.e("xxx", url + ":" + bgColor + ":" + showClose)
        LiveEventBusUtil.post(LiveEventBusUtil.openWebView, "$url##$bgColor##$showClose")
    }

    @JvmStatic
    fun showWebView() {
        Log.Companion.e("xxx", "showWebView")
        LiveEventBusUtil.post(LiveEventBusUtil.showWebView, "")
    }
    @JvmStatic
    fun closeWebView() {
        LiveEventBusUtil.post(LiveEventBusUtil.closeWebView, "")
    }
    @JvmStatic
    fun lockOrientation(isPortrait: Boolean) {
        LiveEventBusUtil.post(LiveEventBusUtil.lockOrientation, isPortrait.toString())
    }
    @JvmStatic
    fun setKeepScreenOn(keepScreenOn: Boolean) {
        CocosHelper.setKeepScreenOn(keepScreenOn)
    }
    @JvmStatic
    fun quit() {
        Log.Companion.e("xxx", "quit");
        LiveEventBusUtil.post(LiveEventBusUtil.finish, "")
    }
    @JvmStatic
    fun openURL(url: String) {
        LiveEventBusUtil.post(LiveEventBusUtil.openURL, url)
    }

    @JvmStatic
    fun downloadFile(url: String, fileName: String) {
        FileUtil.downloadFile2(url, fileName)
    }
    @JvmStatic
    fun setClipboard(str: String) {

        Log.Companion.e("xxx", "setClipboard")

    }

    @JvmStatic
    fun chooseFile(){
        Log.Companion.e("xxx", "xx kefu")
        PhotoChooserNew.showFileChooser() {

        };
    }

    /**
     * 思路很简单：
     *
     * 通过 ContentResolver 向 MediaStore 插入一条记录，得到一个 Uri（相当于在相册中“占了个位”）。
     *
     * 通过该 Uri 打开一个输出流（OutputStream）。
     *
     * 用 FileInputStream 读取你的私有文件，将数据直接复制到输出流中。
     */
    @JvmStatic
    fun saveImageToGallery(path: String) {

        Log.Companion.e("xxx", path);

        var file = File(path);

        var contentResolver: ContentResolver = CommonJet.Companion.getInstance()?.cocosActivity!!.getContentResolver();


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {

            var values: ContentValues = ContentValues();

            values.put(MediaStore.MediaColumns.DISPLAY_NAME, System.currentTimeMillis().toString()+".png");

            values.put(MediaStore.MediaColumns.MIME_TYPE, FileUtil.getMimeType(file));

            values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DCIM);

            var uri: Uri? = contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);

            if (uri == null) {
                Log.Companion.e("xxx", "获取转存地址失败");

//                CommonJet.Companion.getInstance()?.cocosActivity?.runOnUiThread {
//                    Toast.makeText(CommonJet.Companion.getInstance()?.cocosActivity,"获取转存地址失败",0).show();
//                }

                return;
            }else{
                Log.Companion.e("xxx", "获取转存地址成功" + uri)

//                CommonJet.Companion.getInstance()?.cocosActivity?.runOnUiThread {
//                    Toast.makeText(CommonJet.Companion.getInstance()?.cocosActivity,"获取转存地址成功",0).show();
//                }
            }

            try {
                var outputStream = contentResolver.openOutputStream(uri)

                val fileInputStream = FileInputStream(file)

                FileUtils.copy(fileInputStream, outputStream!!)

                fileInputStream.close()

                outputStream.close()


//                CommonJet.Companion.getInstance()?.cocosActivity?.runOnUiThread {
//                    Toast.makeText(CommonJet.Companion.getInstance()?.cocosActivity,"保存成功了,finish",0).show();
//                }

                val jsonObject = JSONObject()
                jsonObject.put("class", "File")
                jsonObject.put("function", "saveImageToGallery")

                val infoJSONObject = JSONObject().apply {
                    put("success", true)
                }

                jsonObject.put("args", infoJSONObject)
                CallJsService.Companion.nativeToJs(jsonObject.toString())

            } catch (e: IOException) {
//                CommonJet.Companion.getInstance()?.cocosActivity?.runOnUiThread {
//                    Toast.makeText(CommonJet.Companion.getInstance()?.cocosActivity,e.message,0).show();
//                }

                e.printStackTrace()
            }

        } else {

            MediaScannerConnection.scanFile(
                CommonJet.Companion.getInstance()?.cocosActivity,
                arrayOf<String?>(path.toString()), null,
                object : OnScanCompletedListener {
                    override fun onScanCompleted(path: String?, uri: Uri?) {
                        Log.Companion.e("ExternalStorage", "Scanned " + path + ":")
                        Log.Companion.e("ExternalStorage", "-> uri=" + uri)
                    }
                })
        }
    }

    @JvmStatic
    fun vibrate(milliseconds:Long, amplitude: Int){

        var vibrator: Vibrator? = null
        if (vibrator == null) {
            val appContext = CommonJet.Companion.getInstance()?.cocosActivity

            try{
                vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    val vibratorManager = appContext?.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                    vibratorManager.defaultVibrator
                } else {
                    appContext?.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                }

                val effect = VibrationEffect.createOneShot(milliseconds, VibrationEffect.DEFAULT_AMPLITUDE)
                vibrator.vibrate(effect)
            }catch (e: Exception){
                e.printStackTrace()
            }
        }

    }
    
    




}