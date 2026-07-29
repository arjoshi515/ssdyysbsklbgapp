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

    /** Override to customize Analytics screen_name; default = simple class name. */
    protected open fun analyticsScreenName(): String = this::class.java.simpleName

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mContext = context
        mActivity = context as BaseActivity
        mListener = context as OnFragmentInteractionListener
    }

    override fun onResume() {
        super.onResume()
        try {
            com.shreeramarchakaru.gysrayarmattapp.utils.AnalyticsHelper.logScreen(
                requireContext(),
                analyticsScreenName(),
                this::class.java.name
            )
        } catch (_: Exception) {
        }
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
