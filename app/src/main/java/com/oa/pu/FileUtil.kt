package com.oa.pu

import android.app.Activity
import android.graphics.Bitmap
import com.blankj.utilcode.util.FileUtils
import com.blankj.utilcode.util.ZipUtils
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.RandomAccessFile
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.ConcurrentMap
import java.util.concurrent.TimeUnit


object FileUtil {
    private val TAG = FileUtil::class.java.simpleName
    private val mDownloadFileMap: ConcurrentMap<String, String> by lazy { ConcurrentHashMap() }
    private val mDownloadListenerMap: ConcurrentMap<String, String> by lazy { ConcurrentHashMap() }
    private val mDownloadJobMap: ConcurrentMap<String, Job> by lazy { ConcurrentHashMap() }

    fun addDownloadJob(id: String, downloadData: String) {
        mDownloadFileMap[id] = downloadData
        val jsonObject = JSONObject()
        jsonObject.put("class", "Download")
        jsonObject.put("function", "eventListener")
        jsonObject.put("args", JSONObject().apply { put("id", id) })
        mDownloadListenerMap[id] = jsonObject.toString()
    }

    fun startDownloadJob(id: String) {
        val downloadListener = mDownloadListenerMap[id]
        val jsonObject = JSONObject(downloadListener!!)
        val argsJSONObject = JSONObject()
        argsJSONObject.put("id", id)
        argsJSONObject.put("state", 1)
        jsonObject.put("args", argsJSONObject)
        CallJsService.nativeToJs(jsonObject.toString())
        val job = CoroutineScope(CoroutineExceptionHandler { _, throwable ->
            sendDownloadFailMessage(mDownloadListenerMap[id])
        }).launch(Dispatchers.IO) { downloadFile(mDownloadFileMap[id]) }
        mDownloadJobMap[id] = job
    }

    fun downloadFile(data: String?) = data?.let {
        val jsonObject = JSONObject(data)
        val argsJSONObject = jsonObject.optJSONObject("args")
        val url = argsJSONObject?.optString("url") ?: ""
        val fileName = argsJSONObject?.optString("fileName") ?: ""
        val id = argsJSONObject?.optString("id") ?: ""
        val eventJSONObject = JSONObject(mDownloadListenerMap[id]!!)
        val eventArgsJSONObject = eventJSONObject.optJSONObject("args")
        val file = File(fileName)
        val parentFile = file.parentFile
        if (parentFile?.exists() != true) {
            parentFile?.mkdirs()
        }
        val downloadLength = 0L

        val client = OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
        val request = Request.Builder()
            .addHeader("RANGE", "bytes=$downloadLength-")
            .url(url)
            .build()

        val response = client.newCall(request).execute()
        val contentLength = response.body?.contentLength()
        response.body?.byteStream()?.use {
            RandomAccessFile(fileName, "rw").use { randomAccessFile ->
                randomAccessFile.seek(downloadLength)
                val buffer = ByteArray(1024)
                var readLen: Int
                var total = downloadLength
                while (it.read(buffer).also { readLen = it } != -1 && mDownloadJobMap[id]?.isCancelled != true) {
                    total += readLen
                    randomAccessFile.write(buffer, 0, readLen)
                    eventArgsJSONObject?.put("downloadedSize", total)
                    eventArgsJSONObject?.put("id", id)
                    if (total == contentLength) {
                        eventArgsJSONObject?.put("state", 4)
                        eventArgsJSONObject?.put("status", 200)
                    } else {
                        eventArgsJSONObject?.put("state", 3)
                        eventArgsJSONObject?.put("status", 0)
                    }
                    eventJSONObject.put("args", eventArgsJSONObject)
                    CallJsService.nativeToJs(eventJSONObject.toString())
                }
                if (total == contentLength) {
                    file.renameTo(File(fileName))
                }
            }
        }
    }

    fun downloadFile2(url: String, fileName: String) {
        val jsonObject = JSONObject()
        jsonObject.put("class", "DownloadFile")
        jsonObject.put("function", "eventListener")
        val argsJSONObject = JSONObject()
        CoroutineScope(CoroutineExceptionHandler { _, throwable ->
            argsJSONObject.put("state", 4)
            argsJSONObject.put("status", 0)
            jsonObject.put("args", argsJSONObject)
            CallJsService.nativeToJs(jsonObject.toString())
        }).launch(Dispatchers.IO) {
            val downloadLength = 0L
            val file = File(fileName)
            val parentFile = file.parentFile
            if (parentFile?.exists() != true) {
                parentFile?.mkdirs()
            }
            val client = OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(10, TimeUnit.SECONDS)
                .build()
            val request = Request.Builder()
                .addHeader("RANGE", "bytes=$downloadLength-")
                .url(url)
                .build()

            val response = client.newCall(request).execute()
            val contentLength = response.body?.contentLength()
            response.body?.byteStream()?.use {
                RandomAccessFile(fileName, "rw").use { randomAccessFile ->
                    randomAccessFile.seek(downloadLength)
                    val buffer = ByteArray(1024)
                    var readLen: Int
                    var total = downloadLength
                    while (it.read(buffer).also { readLen = it } != -1) {
                        total += readLen
                        randomAccessFile.write(buffer, 0, readLen)
                        if (total == contentLength) {
                            argsJSONObject.put("state", 4)
                            argsJSONObject.put("status", 200)
                            jsonObject.put("args", argsJSONObject)

                            //notice h5 download progress
                            CallJsService.nativeToJs(jsonObject.toString())
                        }
                    }
                    file.renameTo(File(fileName))
                }
            }
        }
    }

    /**
     * Send message to Cocos when download fail.
     */
    private fun sendDownloadFailMessage(data: String?) = data?.let {
        val jsonObject = JSONObject(it)
        val id = jsonObject.optJSONObject("args")?.optString("id")
        val argsJSONObject = JSONObject()
        argsJSONObject.put("state", 4)
        argsJSONObject.put("status", 0)
        argsJSONObject.put("id", id)
        jsonObject.put("args", argsJSONObject)
        CallJsService.nativeToJs(jsonObject.toString())
    }

    /**
     * Cancel download job according to id.
     */
    fun cancelDownloadJob(id: String) {
        mDownloadJobMap[id]?.cancel()
    }

    /**
     * Unzip the download zip file.
     */
    fun unZipJob(id: String, filePath: String, unzipPath: String) {
        val result = try {
            val files = ZipUtils.unzipFile(filePath, unzipPath)
            if (!files.isNullOrEmpty()) {
                FileUtils.delete(filePath)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
        val jsonObject = JSONObject()
        jsonObject.put("class", "Zip")
        jsonObject.put("function", "decompress")
        val argsJSONObject = JSONObject()
        argsJSONObject.put("id", id)
        argsJSONObject.put("status", if (result) "suc" else "fail")
        jsonObject.put("args", argsJSONObject)
        CallJsService.nativeToJs(jsonObject.toString())
    }

    public fun createImageFile(activity: Activity): File {
        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())
        val imageFileName = "JPEG_" + timeStamp + "_"
        val storageDir = File(activity.cacheDir.absolutePath + "/image")
        if (!storageDir.exists()) {
            storageDir.mkdirs()
        }
        val image = File.createTempFile(imageFileName, ".jpg", storageDir)
        return image
    }

    fun encrypt(plaintext: String, shift: Int): String? {
        val encrypted = StringBuilder();
        var temp:Char = 'a';
        for (c in plaintext.toCharArray()) {
            if (Character.isLetter(c)) {
                val base = if (Character.isLowerCase(c)) 'a' else 'A'
                temp = ((c.code - base.code + shift) % 26 + base.code).toChar()
            }else{
                temp = c;
            }
            encrypted.append(temp)
        }
        return encrypted.toString()
    }

    fun decrypt(ciphertext: String, shift: Int): String? {

        return encrypt(ciphertext, 26 - shift); // 解密就是反向位移
    }

    fun convertBitmapToBase64(bitmap: Bitmap,mineType:String): ByteArray {
        val byteArrayOutputStream = ByteArrayOutputStream()

        Log.e("xxx", mineType)
        if(mineType == "image/jpeg"){
            bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
        }else if(mineType == "image/png"){
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, byteArrayOutputStream)
        }

        val byteArray = byteArrayOutputStream.toByteArray()
        return byteArray;
//        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }

    fun getMimeType(file: File?): String? {
        if (file == null || !file.exists() || file.isDirectory()) {
            return null;
        }

        var  fileName:String = file!!.getName();
        if (fileName.equals("") || fileName.endsWith(".")) {
            return null;
        }

        var index = fileName.lastIndexOf(".");
        if (index != -1) {
            return fileName.substring(index + 1).toLowerCase(Locale.US);
        } else {
            return null;
        }
    }


}