package com.shreeramarchakaru.gysrayarmattapp.dialog

import android.content.DialogInterface
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.KeyEvent
import android.view.ViewGroup
import android.view.Window
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.shreeramarchakaru.gysrayarmattapp.R
import com.shreeramarchakaru.gysrayarmattapp.utils.LogUtils

open class BaseDialog : DialogFragment() {

    override fun show(manager: FragmentManager, tag: String?) {

        try {

            val ft = manager.beginTransaction()

            ft.add(this, tag)

            ft.commitAllowingStateLoss()

        } catch (e: Exception) {

            LogUtils.logException(e)

        }

    }

    fun dialogSettings() {
        try {

            if (dialog != null) {

                val window = dialog!!.window

                if (window != null) {

                    window.requestFeature(Window.FEATURE_NO_TITLE)

                    window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))

                    window.attributes.windowAnimations = R.style.DialogAnimation

                }

                dialog!!.setCanceledOnTouchOutside(false)

                dialog!!.setCancelable(false)

                dialog!!.setOnKeyListener { dialog: DialogInterface?, keyCode: Int, event: KeyEvent? -> keyCode == 4 }

            }

        } catch (e: java.lang.Exception) {

            LogUtils.logException(e)

        }

    }

    override fun onResume() {
        super.onResume()

        if (dialog != null && dialog!!.window != null) {

            val params = dialog!!.window!!.attributes

            params.width = ViewGroup.LayoutParams.MATCH_PARENT

            params.height = ViewGroup.LayoutParams.WRAP_CONTENT

            dialog!!.window!!.attributes = params

        }

    }

    fun getString(key: String, bundle: Bundle?): String {
        return bundle?.getString(key, "") ?: ""
    }

    fun getInt(key: String?, bundle: Bundle?, defaultValue: Int): Int {
        return bundle?.getInt(key, defaultValue) ?: 0
    }

    fun getBoolean(key: String?, bundle: Bundle?, defaultValue: Boolean): Boolean {
        return bundle?.getBoolean(key, defaultValue) ?: defaultValue
    }

    fun closeDialog() {
        try {
            dismissAllowingStateLoss()
        } catch (e: java.lang.Exception) {
            LogUtils.logException(e)
        }
    }

}