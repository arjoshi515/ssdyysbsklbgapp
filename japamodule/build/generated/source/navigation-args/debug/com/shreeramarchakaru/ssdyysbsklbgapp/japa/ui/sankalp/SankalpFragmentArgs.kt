package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.sankalp

import android.os.Bundle
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavArgs
import java.lang.IllegalArgumentException
import kotlin.Long
import kotlin.jvm.JvmStatic

public data class SankalpFragmentArgs(
  public val japaId: Long = 1L,
) : NavArgs {
  public fun toBundle(): Bundle {
    val result = Bundle()
    result.putLong("japaId", this.japaId)
    return result
  }

  public fun toSavedStateHandle(): SavedStateHandle {
    val result = SavedStateHandle()
    result.set("japaId", this.japaId)
    return result
  }

  public companion object {
    @JvmStatic
    public fun fromBundle(bundle: Bundle): SankalpFragmentArgs {
      bundle.setClassLoader(SankalpFragmentArgs::class.java.classLoader)
      val __japaId : Long
      if (bundle.containsKey("japaId")) {
        __japaId = bundle.getLong("japaId")
      } else {
        __japaId = 1L
      }
      return SankalpFragmentArgs(__japaId)
    }

    @JvmStatic
    public fun fromSavedStateHandle(savedStateHandle: SavedStateHandle): SankalpFragmentArgs {
      val __japaId : Long?
      if (savedStateHandle.contains("japaId")) {
        __japaId = savedStateHandle["japaId"]
        if (__japaId == null) {
          throw IllegalArgumentException("Argument \"japaId\" of type long does not support null values")
        }
      } else {
        __japaId = 1L
      }
      return SankalpFragmentArgs(__japaId)
    }
  }
}
