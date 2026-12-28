package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.sankalp

import android.os.Bundle
import androidx.navigation.NavDirections
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.R
import kotlin.Int
import kotlin.Long

public class SankalpFragmentDirections private constructor() {
  private data class ActionSankalpToJapa(
    public val japaId: Long = 1L,
  ) : NavDirections {
    public override val actionId: Int = R.id.action_sankalp_to_japa

    public override val arguments: Bundle
      get() {
        val result = Bundle()
        result.putLong("japaId", this.japaId)
        return result
      }
  }

  public companion object {
    public fun actionSankalpToJapa(japaId: Long = 1L): NavDirections = ActionSankalpToJapa(japaId)
  }
}
