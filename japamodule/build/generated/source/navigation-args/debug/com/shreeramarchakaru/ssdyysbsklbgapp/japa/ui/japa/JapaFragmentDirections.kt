package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.japa

import androidx.navigation.ActionOnlyNavDirections
import androidx.navigation.NavDirections
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.R

public class JapaFragmentDirections private constructor() {
  public companion object {
    public fun actionJapaToHistory(): NavDirections =
        ActionOnlyNavDirections(R.id.action_japa_to_history)

    public fun actionJapaToSelection(): NavDirections =
        ActionOnlyNavDirections(R.id.action_japa_to_selection)
  }
}
