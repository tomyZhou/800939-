package com.xvnjxgv.twoghzr

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.jeremyliao.liveeventbus.LiveEventBus
import com.oa.pu.CommonJet

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (intent.flags and Intent.FLAG_ACTIVITY_BROUGHT_TO_FRONT != 0) {
            finish()
            return
        }
        setContentView(R.layout.main_activity)
        setImmersiveMode()
        LiveEventBus
            .config()
            .autoClear(true)
            .lifecycleObserverAlwaysActive(true);

        MApplication.Companion.mCurentActivity = this

        CommonJet.Companion.getInstance()?.init(this)

    }




    private fun setImmersiveMode() {
        val lp = window.attributes
        try {
            val field = lp.javaClass.getField("layoutInDisplayCutoutMode")
            //Field constValue = lp.getClass().getDeclaredField("LAYOUT_IN_DISPLAY_CUTOUT_MODE_NEVER");
            val constValue = lp.javaClass.getDeclaredField("LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES")
            field.setInt(lp, constValue.getInt(null))

            // https://developer.android.com/training/system-ui/immersive
            var flag = (View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                    or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    or View.SYSTEM_UI_FLAG_LAYOUT_STABLE)
            flag = flag or View::class.java.getDeclaredField("SYSTEM_UI_FLAG_IMMERSIVE_STICKY").getInt(null)
            val view = window.decorView
            view.systemUiVisibility = flag
        } catch (e: NoSuchFieldException) {
            e.printStackTrace()
        } catch (e: IllegalAccessException) {
            e.printStackTrace()
        }
    }

}