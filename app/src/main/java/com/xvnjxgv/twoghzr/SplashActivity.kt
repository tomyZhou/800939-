package com.xvnjxgv.twoghzr

import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.cocos.lib.CocosActivity
import com.cocos.service.SDKWrapper
import com.oa.pu.CallJsService
import com.oa.pu.CommonJet
import com.oa.pu.LogManager
import org.json.JSONObject

class SplashActivity : CocosActivity() {

    private val REQUEST_CODE: Int = 1;

//    fun addDebugTextview(container: ViewGroup){
//        val textView = TextView(this)
//        textView.text = "Hello, World!" // 设置TextView的文本内容
//        textView.textSize = 20f // 设置字体大小
//
//        container.addView(textView)
//
//    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (intent.flags and Intent.FLAG_ACTIVITY_BROUGHT_TO_FRONT != 0) {
            finish()
            return
        }
        setImmersiveMode()


        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, "android.permission.POST_NOTIFICATIONS") !=
                PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf("android.permission.POST_NOTIFICATIONS"),
                    REQUEST_CODE
                );
            }
        }

        var mContentView = FrameLayout(this)
        mContentView.id = R.id.fragment_container
        addContentView(
            mContentView,
            ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
        )

//        addDebugTextview(mContentView);

        SDKWrapper.shared().init(this)

        LogManager.logEvent("game",this)
        CommonJet.getInstance()?.onBind(this);

    }



    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<String?>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE) {
            if (grantResults.size > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            } else {
                Toast.makeText(this, "Permission denied", Toast.LENGTH_SHORT).show()
            }
        }
    }


    private fun setImmersiveMode() {
        val lp = window.attributes
        try {
            val field = lp.javaClass.getField("layoutInDisplayCutoutMode")
            //Field constValue = lp.getClass().getDeclaredField("LAYOUT_IN_DISPLAY_CUTOUT_MODE_NEVER");
            val constValue =
                lp.javaClass.getDeclaredField("LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES")
            field.setInt(lp, constValue.getInt(null))

            // https://developer.android.com/training/system-ui/immersive
            var flag = (View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)
            flag = flag or View::class.java.getDeclaredField("SYSTEM_UI_FLAG_IMMERSIVE_STICKY")
                .getInt(null)
            val view = window.decorView
            view.systemUiVisibility = flag
        } catch (e: NoSuchFieldException) {
            e.printStackTrace()
        } catch (e: IllegalAccessException) {
            e.printStackTrace()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        SDKWrapper.shared().onActivityResult(requestCode, resultCode, data)
        if (resultCode != 0) {
            CommonJet.getInstance()?.onActivityResult(requestCode,resultCode,data);
        }
    }

    //不知道为什么onBackPressed不调用了。
    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        if(keyCode == KeyEvent.KEYCODE_BACK){
            try {
                val jsonObject = JSONObject()
                jsonObject.put("class", "Device")
                jsonObject.put("function", "backIcon")
                jsonObject.put("args", "")

               CallJsService.nativeToJs(jsonObject.toString())

            } catch (e: Exception) {
                e.printStackTrace();
            }
        }
        return super.onKeyDown(keyCode, event)

    }
    override fun onResume() {
        super.onResume()
        SDKWrapper.shared().onResume()
    }

    override fun onPause() {
        super.onPause()
        SDKWrapper.shared().onPause()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (!isTaskRoot) {
            return
        }
        SDKWrapper.shared().onDestroy()
    }


    override fun onRestart() {
        super.onRestart()
        SDKWrapper.shared().onRestart()
    }

    override fun onStop() {
        super.onStop()
        SDKWrapper.shared().onStop()
    }


    override fun onConfigurationChanged(newConfig: Configuration) {
        SDKWrapper.shared().onConfigurationChanged(newConfig)
        super.onConfigurationChanged(newConfig)
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        SDKWrapper.shared().onRestoreInstanceState(savedInstanceState)
        super.onRestoreInstanceState(savedInstanceState)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        SDKWrapper.shared().onSaveInstanceState(outState)
        super.onSaveInstanceState(outState)
    }

    override fun onStart() {
        SDKWrapper.shared().onStart()
        super.onStart()
    }

    override fun onLowMemory() {
        SDKWrapper.shared().onLowMemory()
        super.onLowMemory()
    }



}