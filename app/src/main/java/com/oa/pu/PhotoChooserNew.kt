package com.oa.pu

import android.app.Activity
import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import android.util.Base64
import android.webkit.ValueCallback
import com.vincent.videocompressor.VideoCompress
import com.vincent.videocompressor.VideoCompress.CompressListener
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import java.io.FileNotFoundException
import java.io.IOException


object PhotoChooserNew {


    private var mPhotoChooserCallback: ValueCallback<Array<Uri>>? = null

    var NEW_KEFU_SELECT = 10;

    fun showFileChooser(fileChooserCallback: ValueCallback<Array<Uri>>?) {

        startGetFile(CommonJet.getInstance()?.cocosActivity as Activity, fileChooserCallback)
    }

    /**
     * 在Android开发中，在应用中选择图片通常是通过Intent实现的，这涉及到使用ACTION_PICK和ACTION_GET_CONTENT这两种方式。以下是这两种方法的详细说明和示例代码。
     *
     * 使用ACTION_PICK
     * ACTION_PICK用于从设备的图片库中选择图片。这种方法适用于较早的Android版本，但不推荐在新的应用中使用，因为它限制了用户只能从图库中选择图片。
     *
     * 使用ACTION_GET_CONTENT
     * ACTION_GET_CONTENT提供了一个更灵活的方式来选择媒体文件，如图片、视频等。用户可以选择从设备存储、外部存储或其他支持的应用中获取文件。
     */
    private fun startGetFile(
        activity: Activity,
        fileChooserCallback: ValueCallback<Array<Uri>>?,
    ) {

        val types = arrayOf("image/*","video/*");
        val mainType = getMainType(types)

        startGetContentSystemOnly(activity, mainType, types, false, NEW_KEFU_SELECT)
    }


    /**
     * 使用系统app启动选择文件
     *
     * @param mainType
     */
    private fun startGetContentSystemOnly(
        activity: Activity,
        mainType: String?,
        types: Array<String>?,
        isMultiple: Boolean,
        requestCode: Int
    ) {
        //因为 ACTION_GET_CONTENT 会调用系统文件选择器或其他支持该 Intent 的应用。通过这种方式获取用户选择的相册图片，通常不需要申请任何存储读写权限。
        val getContentIntent = Intent(Intent.ACTION_GET_CONTENT)
        getContentIntent.addCategory(Intent.CATEGORY_OPENABLE)
        getContentIntent.setType(mainType)
        if (types != null && types.size > 0) {
            getContentIntent.putExtra(Intent.EXTRA_MIME_TYPES, types)
        }
        if (isMultiple) {
            getContentIntent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        }
        activity.startActivityForResult(getContentIntent, requestCode)
    }

    fun getMainType(types: Array<String>?): String? {
        if (types != null && types.size > 0) {
            if (types.size == 1) {
                return types[0]
            } else {
                var baseType = ""
                for (type in types) {
                    val index = type.indexOf("/")
                    if (!type.isEmpty() && index != -1) {
                        val tempBaseType = type.substring(0, index)
                        if (tempBaseType != null && !tempBaseType.isEmpty()) {
                            //当数字里存在两种或以上的基础类型，直接返回“*/*”，选择所有类型文件
                            if (!baseType.isEmpty() && baseType != tempBaseType) {
                                return "*/*"
                            }
                            baseType = tempBaseType
                        }
                    }
                }
                return baseType + "/*"
            }
        }
        return "*/*"
    }

    fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?,
        activity: Activity
    ) {
        when (requestCode) {
            NEW_KEFU_SELECT -> {
                var imageUri: Uri? = data?.getData(); // 获取图片的Uri

                val contentResolver: ContentResolver = activity.contentResolver
                val mimeType = contentResolver.getType(imageUri!!)

                if (mimeType != null) {
                    Log.e("MimeType", "文件类型: " + mimeType)

                    if(mimeType.startsWith("image/")){
                        convertImageToBase64(imageUri,activity); // 调用方法转换图片为Base64
                    }else{
                        val proj = arrayOf<String?>(MediaStore.Video.Media.DATA)
                        var cursor = activity.getContentResolver()
                            .query(imageUri, proj, null, null, null)
                        var realpath= "";
                        try {
                            val column_index: Int = cursor!!.getColumnIndexOrThrow(MediaStore.Video.Media.DATA)
                            cursor.moveToFirst()
                            realpath=  cursor.getString(column_index)
                        } finally {
                            if (cursor != null) {
                                cursor.close()
                            }
                        }
                        Log.e("xxx1", realpath)
                        var file:File = File(realpath);

                        //var destPath = realpath.replace(".mp4","")+"_compressed.mp4"

                        var destPath = activity.filesDir.path+"/"+ file.name;
                        Log.e("xxx3", destPath)

                        VideoCompress.compressVideoLow(
                            realpath,
                            destPath,
                            object : CompressListener {
                                override fun onStart() {
                                    //Start Compress
                                }

                                override fun onSuccess() {
                                    //Finish successfully
                                    Log.e("xxx", "压缩成功")

                                    //转Base64
                                    file2Base64(destPath,mimeType);
                                }

                                override fun onFail() {
                                    //Failed
                                }

                                override fun onProgress(percent: Float) {
                                    //Progress
                                }
                            })
                    }
                } else {
                    Log.e("MimeType", "无法获取文件类型")
                }
            }
        }}


    /**
     * 视频
     */
    fun file2Base64(filePath: String?,mimeType:String): String? {

        var objFileIS: FileInputStream? = null
        try {
            objFileIS = FileInputStream(filePath)
        } catch (e: FileNotFoundException) {
            e.printStackTrace()
        }
        val objByteArrayOS = ByteArrayOutputStream()
        val byteBufferString = ByteArray(1024)
        try {
            var readNum: Int
            while ((objFileIS!!.read(byteBufferString).also { readNum = it }) != -1) {
                objByteArrayOS.write(byteBufferString, 0, readNum)
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }

        var videodata = Base64.encodeToString(objByteArrayOS.toByteArray(), Base64.DEFAULT)

        if (videodata != null) {
            videodata = videodata.replace("\n", "");
        }

        Log.e("xxx", mimeType);

        val jsonObject = JSONObject()
        jsonObject.put("class", "File")
        jsonObject.put("function", "chooseFile")
        val argsJSONObject = JSONObject()
        argsJSONObject.put("fileBase64", "data:"+mimeType+";base64,"+videodata);
        jsonObject.put("args", argsJSONObject)
        CallJsService.nativeToJs(jsonObject.toString())

        return videodata
    }


    /**
     * 图片
     */
    private fun convertImageToBase64(uri: Uri?,activity: Activity) {
        try {
            Log.e("xxx", uri?.path!!)

            val contentResolver: ContentResolver = activity.contentResolver
            val mimeType = contentResolver.getType(uri)

            if (mimeType != null) {
                Log.e("MimeType", "文件类型: " + mimeType)
            } else {
                Log.e("MimeType", "无法获取文件类型")
            }

            val bitmap = MediaStore.Images.Media.getBitmap(contentResolver, uri)
            var byteArray = FileUtil.convertBitmapToBase64(bitmap, mimeType!!);

            val encodedImage = Base64.encodeToString(byteArray, Base64.NO_WRAP);
            Log.e("xxx", "ImageBase64:" + encodedImage) // 打印或使用Base64编码的字符串


            val jsonObject = JSONObject()
            jsonObject.put("class", "File")
            jsonObject.put("function", "chooseFile")
            val argsJSONObject = JSONObject()
            argsJSONObject.put("fileBase64", "data:"+mimeType+";base64,"+encodedImage)
            jsonObject.put("args", argsJSONObject)
            CallJsService.nativeToJs(jsonObject.toString())

        } catch (e: IOException) {
            e.printStackTrace()
        }
    }


}