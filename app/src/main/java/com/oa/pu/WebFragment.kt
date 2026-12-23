package com.oa.pu

import android.R
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.ValueCallback
import android.webkit.WebChromeClient
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.Fragment
import org.json.JSONObject


class WebFragment : Fragment() {

    private var mUrl: String? = null
    private var bgColor: String? = null
    private var mIsClose: Boolean = false

    private var mFilePathCallback: ValueCallback<Array<Uri>>? = null
    private var mPhotoPath = "";

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mUrl = arguments?.getString(ARG_GAME_FILE_PATH)
        bgColor = arguments?.getString(ARG_WEB_VIEW_BACKGROUND)
        mIsClose = arguments?.getString(ARG_SHOW_CLOSE_BTN) == "true"
    }

    companion object {
        val REQUEST_IMAGE_CAPTURE = 1
        val REQUEST_PICK = 2
        val REQUEST_GET_CONTENT = 3

        val ARG_GAME_FILE_PATH = "key_game_file_path"
        val ARG_WEB_VIEW_BACKGROUND = "key_web_view_background"
        val ARG_SHOW_CLOSE_BTN = "key_show_close_btn"

        fun newInstance(url: String?, backgroundColor: String?, showClose: String): WebFragment? {
            val fragment: WebFragment = WebFragment()
            val args = Bundle()
            args.putString(ARG_GAME_FILE_PATH, url)
            args.putString(ARG_WEB_VIEW_BACKGROUND, backgroundColor)
            args.putString(ARG_SHOW_CLOSE_BTN, showClose)
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {

        initView();

        return layout!!

    }

    var layout: FrameLayout? = null
    var gameWebView: GameWebview? = null
    var closeImage: ImageView? = null


    fun dip2px(context: Context, dpValue: Float): Int {
        val scale = context.resources.displayMetrics.density
        return (dpValue * scale + 0.5f).toInt()
    }


    private fun createView(showClose: Boolean) {
        layout = FrameLayout(requireContext())
        var layout2 = RelativeLayout(requireContext())


        gameWebView = GameWebview(requireContext())
        var webViewParams = FrameLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.MATCH_PARENT)
        gameWebView?.layoutParams = webViewParams;

        layout?.addView(gameWebView)

        Log.e("xxx", "显示返回" + showClose)
        if (showClose) {
            var layoutParams2 = FrameLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, dip2px(requireContext(), 44f))
            layout2.layoutParams = layoutParams2;

            layout2.setPadding(30,10,0,0)
            closeImage = ImageView(requireContext())
            closeImage?.setImageResource(R.drawable.ic_menu_close_clear_cancel)

            layout2.gravity = Gravity.CENTER_VERTICAL and Gravity.RIGHT
            layout2.addView(closeImage)
            layout?.addView(layout2)

        }

    }

    private var mSoftKeyHideInputUtil: SoftKeyHideInputUtil? = null

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        mSoftKeyHideInputUtil = SoftKeyHideInputUtil(requireActivity(), view)
        mSoftKeyHideInputUtil?.onCreate()
    }

    override fun onDestroy() {
        super.onDestroy()
        mSoftKeyHideInputUtil?.onDestroy()
    }

    public fun customBack(){

//        Log.e("xxx","从Activity传过来的返回")
        if (gameWebView?.canGoBack() == true) {
            gameWebView?.goBack()
        }
    }

    private fun initView() {

        createView(mIsClose)

        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {

                    if (gameWebView?.canGoBack() == true) {
                        gameWebView?.goBack()
                    }
                }
            })

        if (bgColor != null && !bgColor!!.isEmpty()) {
            try {
                gameWebView?.setBackgroundColor(Color.parseColor(bgColor))
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        if (!mUrl.isNullOrBlank()) {
            var realUrl = mUrl;
            if (!mUrl!!.startsWith("http")) {
                realUrl = "file://$mUrl"
            }
            gameWebView?.loadUrl(realUrl!!)
        }


        closeImage?.setOnClickListener {
            //{"class":"Webview","function":"hide","args":{"id":"CHAT"}}
            var hideInfo = HashMap<String, String>()
            hideInfo.put("class", "Webview")
            hideInfo.put("function", "hide")
            hideInfo.put("args", JSONObject().put("event", "close").toString())
            CallJsService.hideWebView(JSONObject(hideInfo as Map<*, *>?).toString())
        }


        gameWebView?.setmOnWebViewEventListener(object : GameWebview.OnWebViewEventListener {
            override fun onShowFileChooser(filePathCallback: ValueCallback<Array<Uri>>?, fileChooserParams: WebChromeClient.FileChooserParams?) {
                mFilePathCallback = filePathCallback
                PhotoChooser.showFileChooser(
                    requireActivity(),
                    filePathCallback,
                    fileChooserParams
                ) {
                    mPhotoPath = it?.absolutePath ?: ""
                }
            }

            override fun onShowTitle(title: String) {

            }

        })
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        Log.e("xxx", "Fragment  onActivityResult")
        PhotoChooser.onActivityResult(requestCode, resultCode, data, mPhotoPath)
    }

    override fun onResume() {
        super.onResume()
        gameWebView?.evaluateJavascript("javascript:document.dispatchEvent(new Event('resume'))", null)
        gameWebView?.onResume()
    }

    override fun onPause() {
        super.onPause()
        gameWebView?.evaluateJavascript("javascript:document.dispatchEvent(new Event('pause'))", null)
        gameWebView?.onPause()
    }


}