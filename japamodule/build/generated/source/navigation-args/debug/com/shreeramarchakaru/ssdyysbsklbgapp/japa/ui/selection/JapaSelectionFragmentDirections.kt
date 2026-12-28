package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.selection

import android.os.Bundle
import androidx.navigation.ActionOnlyNavDirections
import androidx.navigation.NavDirections
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.R
import kotlin.Int
import kotlin.Long

public class JapaSelectionFragmentDirections private constructor() {
  private data class ActionSelectionToSankalp(
    public val japaId: Long = 1L,
  ) : NavDirections {
    public override val actionId: Int = R.id.action_selection_to_sankalp

    public override val arguments: Bundle
      get() {
        val result = Bundle()
        result.putLong("japaId", this.japaId)
        return result
      }
  }

  private data class ActionSelectionToJapa(
    public val japaId: Long = 1L,
  ) : NavDirections {
    public override val actionId: Int = R.id.action_selection_to_japa

    public override val arguments: Bundle
      get() {
        val result = Bundle()
        result.putLong("japaId", this.japaId)
        return result
      }
  }

  public companion object {
    public fun actionSelectionToSankalp(japaId: Long = 1L): NavDirections =
        ActionSelectionToSankalp(japaId)

    public fun actionSelectionToJapa(japaId: Long = 1L): NavDirections =
        ActionSelectionToJapa(japaId)

    public fun actionSelectionToHistory(): NavDirections =
        ActionOnlyNavDirections(R.id.action_selection_to_history)
  }
}
