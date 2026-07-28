package com.shreeramarchakaru.gysrayarmattapp

import android.content.Context
import androidx.fragment.app.Fragment
import com.shreeramarchakaru.gysrayarmattapp.constants.HeaderTypes

/**
 * Geocoding, date/time formatting, and random-number helpers from the original
 * BaseFragment were dropped — nothing in the Japa app plan needs them.
 * What every fragment still needs is: a typed handle on the host BaseActivity,
 * and a way to tell that activity how to draw the shared header
 * (right menu icon / left notification icon / profile icon / title).
 */
open class BaseFragment : Fragment() {

    lateinit var mContext: Context

    lateinit var mActivity: BaseActivity

    var mListener: OnFragmentInteractionListener? = null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mContext = context
        mActivity = context as BaseActivity
        mListener = context as OnFragmentInteractionListener
    }

    interface OnFragmentInteractionListener {
        fun onFragmentInteraction(aType: HeaderTypes, aTitle: String?, aCount: String)
        fun onFragmentInteraction(aType: Int)
    }

    /** Call when a request comes back as a session-expired error. */
    fun sessionExpiry() {
        mActivity.showBottomAlert(mActivity.getString(R.string.yshbe))
        mActivity.launchLoginActivity()
    }
}
