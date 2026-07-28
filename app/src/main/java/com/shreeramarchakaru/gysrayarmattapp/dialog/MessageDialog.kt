package com.shreeramarchakaru.gysrayarmattapp.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.core.text.HtmlCompat
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.shreeramarchakaru.gysrayarmattapp.R
import com.shreeramarchakaru.gysrayarmattapp.callbacks.IDialogCallbacks
import com.shreeramarchakaru.gysrayarmattapp.databinding.DialogPopupMessageBinding
import com.shreeramarchakaru.gysrayarmattapp.utils.LogUtils

class MessageDialog : BaseDialog() {

    private lateinit var mBinding: DialogPopupMessageBinding

    private var mCallbacks: IDialogCallbacks? = null

    var mObject: Any? = null

    companion object {
        @JvmStatic
        fun newInstance(bundle: Bundle?) = MessageDialog().apply { arguments = bundle }
    }

    fun setIDialogListener(aCallbacks: IDialogCallbacks?) {
        mCallbacks = aCallbacks
    }

    fun setObject(aObject: Any) {
        mObject = aObject
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        mBinding = DialogPopupMessageBinding.inflate(inflater, container, false)
        dialogSettings()
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val message = getString("message", arguments)

        when (getString("title", arguments).isEmpty()) {

            true -> mBinding.tvTitle.visibility = View.GONE

            false -> setHTMLText(mBinding.tvTitle, getString("title", arguments))

        }

        when (message.isEmpty()) {

            true -> mBinding.tvMessage.visibility = View.GONE

            false -> setHTMLText(mBinding.tvMessage, message)

        }


        Glide.with(requireContext())
                .load(getInt("drawableId", arguments, R.mipmap.ic_launcher))
                .placeholder(R.mipmap.ic_launcher)
                .error(R.mipmap.ic_launcher)
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(mBinding.ivIcon)

        val requestId = getInt("requestId", arguments, 0)

        val positiveBut = getString("positiveBut", arguments)

        when (positiveBut.isEmpty()) {

            true -> mBinding.tvOK.visibility = View.GONE

            false -> {

                mBinding.tvOK.apply {

                    text = positiveBut

                    setOnClickListener {
                        mCallbacks?.onOK(requestId, mObject)
                        dismiss()
                    }

                }

            }

        }

        val negativeBut = getString("negativeBut", arguments)

        when (negativeBut.isEmpty()) {

            true -> mBinding.tvCancel.visibility = View.GONE

            false -> {

                mBinding.tvCancel.apply {

                    text = negativeBut

                    setOnClickListener {
                        mCallbacks?.onCancel(requestId, mObject)
                        dismiss()
                    }

                }

            }

        }

    }

    private fun setHTMLText(aTextView: TextView, aText: String) {

        try {

            aTextView.text = HtmlCompat.fromHtml(aText, HtmlCompat.FROM_HTML_MODE_LEGACY)

        } catch (e: Exception) {

            LogUtils.logException(e)

        }

    }

}