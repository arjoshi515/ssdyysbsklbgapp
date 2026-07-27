package com.example.app.callbacks

interface IDialogCallbacks {

    fun onOK(aRequestId: Int, `object`: Any?)

    fun onCancel(aRequestId: Int, `object`: Any?)

}