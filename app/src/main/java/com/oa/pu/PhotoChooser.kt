package com.oa.pu

import android.app.Activity
import android.app.Dialog
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.provider.MediaStore
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.widget.LinearLayout
import android.widget.LinearLayout.LayoutParams
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.FileProvider
import androidx.core.view.setMargins
import com.xvnjxgv.twoghzr.BuildConfig.*
import com.xvnjxgv.twoghzr.R
import java.io.File
import java.io.IOException
import java.util.*

object PhotoChooser {

    val REQUEST_IMAGE_CAPTURE = 1
    val REQUEST_PICK = 2
    val REQUEST_GET_CONTENT = 3

    private var mPhotoChooserCallback: ValueCallback<Array<Uri>>? = null

    private var bottomDialog: Dialog? = null

    fun showFileChooser(
        activity: Activity,
        fileChooserCallback: ValueCallback<Array<Uri>>?,
        fileChooserParams: WebChromeClient.FileChooserParams?,
        getFileCallback: (file: File?) -> Unit
    ) {
        mPhotoChooserCallback = fileChooserCallback;

        val types: Array<String>? = fileChooserParams?.acceptTypes
        val mainType = getMainType(types)
        val isMultiple =
            fileChooserParams?.mode == WebChromeClient.FileChooserParams.MODE_OPEN_MULTIPLE
        var hasImage = false
        var hasVideo = false
        if (types != null) {
            for (t in types) {
                if (t.startsWith("image")) {
                    hasImage = true
                }
                if (t.startsWith("video")) {
                    hasVideo = true
                }
            }
        }

        Log.e("xxx", activity.javaClass.name);


        if (bottomDialog == null && !activity.isFinishing) {
            bottomDialog = Dialog(activity, R.style.File_Chooser_Dialog)
        }

        bottomDialog?.setOnCancelListener {
            if (fileChooserCallback != null) {
                fileChooserCallback?.onReceiveValue(null)
            }
        }

        val locale: Locale = Locale.getDefault();
        val language: String? = locale.getLanguage().lowercase();

        var channel_id = PrefsUtil.getString("channel", "30")!!
        if("vi".equals(language)){
            channel_id = "30";
        }else if("id".equals(language)){
            channel_id = "28";
        }else{
            channel_id="";
        }

        Log.e("xxx", "channel:" + channel_id);

        var layout = LinearLayout(activity)
        layout.orientation = LinearLayout.VERTICAL
        layout.setBackgroundColor(Color.WHITE)

        var text1 = TextView(activity)
        text1.text = CountryStringUtil.getString(channel_id, CountryStringUtil.message_camera)
        text1.height = 120
        text1.gravity = Gravity.CENTER_VERTICAL
        var layoutParams1 =
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        layoutParams1.leftMargin = 30
        text1.layoutParams = layoutParams1

        var line1 = View(activity)
        var lineParams = LayoutParams(LayoutParams.MATCH_PARENT, 1)
        lineParams.setMargins(10)
        line1.setBackgroundColor(Color.parseColor("#f2f2f2"))
        line1.layoutParams = lineParams

        var line2 = View(activity)
        lineParams.setMargins(10)
        line2.setBackgroundColor(Color.parseColor("#f2f2f2"))
        line2.layoutParams = lineParams

        var text2 = TextView(activity)
        text2.text = CountryStringUtil.getString(channel_id, CountryStringUtil.message_albumn)
        text2.height = 120
        text2.gravity = Gravity.CENTER_VERTICAL
        var layoutParams2 =
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        layoutParams2.leftMargin = 30
        text2.layoutParams = layoutParams2


        var text3 = TextView(activity)
        text3.height = 120
        text3.gravity = Gravity.CENTER_VERTICAL
        var layoutParams3 =
            LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        layoutParams3.leftMargin = 30
        text3.layoutParams = layoutParams3
        text3.text = CountryStringUtil.getString(channel_id, CountryStringUtil.message_file)

        layout.addView(text1)
        layout.addView(line1)
        layout.addView(text2)
        layout.addView(line2)
        layout.addView(text3)

        text1.setOnClickListener {
            bottomDialog?.dismiss()
            try {

                var file = FileUtil.createImageFile(activity)
                getFileCallback.invoke(file)

                var takePhotoIntent = Intent("android.media.action.IMAGE_CAPTURE")
                takePhotoIntent.putExtra(
                    MediaStore.EXTRA_OUTPUT, FileProvider.getUriForFile(
                        activity, APPLICATION_ID + ".fileProvider", file
                    )
                )
                activity.startActivityForResult(takePhotoIntent, REQUEST_IMAGE_CAPTURE)
            } catch (e: Exception) {
            }
        }

        text2.setOnClickListener {
            bottomDialog?.dismiss()
            try {
                var pickPhotoIntent = Intent(Intent.ACTION_PICK, null);
                pickPhotoIntent.setType(mainType)
                if (types != null && types.size > 0) {
                    pickPhotoIntent.putExtra(Intent.EXTRA_MIME_TYPES, types)
                }
                if (isMultiple) {
                    pickPhotoIntent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
                }
                activity.startActivityForResult(pickPhotoIntent, REQUEST_PICK)
            } catch (e: IOException) {
                Toast.makeText(activity, e.message, Toast.LENGTH_SHORT).show()
                e.printStackTrace()
            }
        }

        text3.setOnClickListener {
            bottomDialog?.dismiss()
            startGetContentSystemOnly(
                activity,
                fileChooserCallback,
                mainType,
                types,
                isMultiple
            )
        }

        bottomDialog?.setContentView(layout)

        bottomDialog?.setOnCancelListener {
            if (fileChooserCallback != null) {
                fileChooserCallback?.onReceiveValue(null)
            }
        }
        bottomDialog!!.setCanceledOnTouchOutside(true)
        bottomDialog!!.setCancelable(true)
        bottomDialog!!.window!!.setGravity(Gravity.BOTTOM)
        bottomDialog!!.window!!.setWindowAnimations(R.style.DoraView_BottomDialog_Animation)
        val window = bottomDialog!!.window
        window!!.decorView.setPadding(0, 0, 0, 0)
        val lp = window.attributes
        lp.width = WindowManager.LayoutParams.MATCH_PARENT
        lp.height = dip2px(activity,200f)
        window.attributes = lp

        bottomDialog?.show()
    }


    private fun startGetContentSystemOnly(
        activity: Activity,
        fileChooserCallback: ValueCallback<Array<Uri>>?,
        mainType: String,
        types: Array<String>?,
        isMultiple: Boolean
    ) {
        val getContentIntent = Intent(Intent.ACTION_GET_CONTENT)
        getContentIntent.addCategory(Intent.CATEGORY_OPENABLE)
        getContentIntent.setType(mainType)
        if (types != null && types.size > 0) {
            getContentIntent.putExtra(Intent.EXTRA_MIME_TYPES, types)
        }
        if (isMultiple) {
            getContentIntent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
        }
        try {
            activity.startActivityForResult(getContentIntent, REQUEST_GET_CONTENT)
        } catch (e: Exception) {
            e.printStackTrace()
            fileChooserCallback?.onReceiveValue(null)
        }
    }

    fun dip2px(context: Context, dpValue: Float): Int {
        val scale = context.resources.displayMetrics.density
        return (dpValue * scale + 0.5f).toInt()
    }

    private fun getMainType(types: Array<String>?): String {
        return if (types != null && types.size > 0) {
            if (types.size == 1) {
                types[0]
            } else {
                var baseType = ""
                for (type in types) {
                    val index = type.indexOf("/")
                    if (!type.isEmpty() && index != -1) {
                        val tempBaseType = type.substring(0, index)
                        if (tempBaseType != null && !tempBaseType.isEmpty()) {
                            if (!baseType.isEmpty() && baseType != tempBaseType) {
                                return "*/*"
                            }
                            baseType = tempBaseType
                        }
                    }
                }
                "$baseType/*"
            }
        } else "*/*"
    }

    fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?,
        photoPath: String? = ""
    ) {

        Log.e("xxx", "onActivityResult");

        when (requestCode) {
            REQUEST_PICK -> {
                if (resultCode == Activity.RESULT_OK && data != null) {
                    val dataUri: Uri? = data.getData()
                    if (dataUri != null) {
                        mPhotoChooserCallback?.onReceiveValue(arrayOf(dataUri))
                    } else {
                        mPhotoChooserCallback?.onReceiveValue(null)
                    }
                } else {
                    mPhotoChooserCallback?.onReceiveValue(null)
                }
            }

            REQUEST_GET_CONTENT -> {
                if (resultCode == Activity.RESULT_OK && data != null) {
                    val resultData = ArrayList<Uri>()
                    //单选
                    val dataUri: Uri? = data.getData()
                    if (dataUri != null) {
                        resultData.add(dataUri)
                    }
                    //多选
                    val clipData: ClipData? = data.getClipData()
                    if (clipData != null) {
                        val count: Int = clipData.getItemCount()
                        var i = 0
                        while (i < count) {
                            resultData.add(clipData.getItemAt(i).getUri())
                            i++
                        }
                    }
                    if (resultData.isEmpty()) {
                        mPhotoChooserCallback?.onReceiveValue(null)
                    } else {
                        mPhotoChooserCallback?.onReceiveValue(resultData.toTypedArray())
                    }
                } else {
                    mPhotoChooserCallback?.onReceiveValue(null)
                }
            }

            REQUEST_IMAGE_CAPTURE -> {
                if (resultCode == Activity.RESULT_OK) {
                    mPhotoChooserCallback?.onReceiveValue(arrayOf(Uri.fromFile(File(photoPath))))
                } else {
                    mPhotoChooserCallback?.onReceiveValue(null)
                }
            }
        }
    }
}