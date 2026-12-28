package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.base

import androidx.fragment.app.Fragment
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.di.JapaShellHost

abstract class JapaBaseFragment : Fragment() {

    protected val shellHost: JapaShellHost?
        get() = activity as? JapaShellHost
}