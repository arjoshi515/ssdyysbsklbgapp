package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.selection

import android.os.Bundle
import androidx.lifecycle.SavedStateHandle
import androidx.navigation.NavArgs
import java.lang.IllegalArgumentException
import kotlin.String
import kotlin.jvm.JvmStatic

public data class JapaSelectionFragmentArgs(
  public val categoryId: String,
  public val bannerCampaignId: String? = null,
) : NavArgs {
  public fun toBundle(): Bundle {
    val result = Bundle()
    result.putString("categoryId", this.categoryId)
    result.putString("bannerCampaignId", this.bannerCampaignId)
    return result
  }

  public fun toSavedStateHandle(): SavedStateHandle {
    val result = SavedStateHandle()
    result.set("categoryId", this.categoryId)
    result.set("bannerCampaignId", this.bannerCampaignId)
    return result
  }

  public companion object {
    @JvmStatic
    public fun fromBundle(bundle: Bundle): JapaSelectionFragmentArgs {
      bundle.setClassLoader(JapaSelectionFragmentArgs::class.java.classLoader)
      val __categoryId : String?
      if (bundle.containsKey("categoryId")) {
        __categoryId = bundle.getString("categoryId")
        if (__categoryId == null) {
          throw IllegalArgumentException("Argument \"categoryId\" is marked as non-null but was passed a null value.")
        }
      } else {
        throw IllegalArgumentException("Required argument \"categoryId\" is missing and does not have an android:defaultValue")
      }
      val __bannerCampaignId : String?
      if (bundle.containsKey("bannerCampaignId")) {
        __bannerCampaignId = bundle.getString("bannerCampaignId")
      } else {
        __bannerCampaignId = null
      }
      return JapaSelectionFragmentArgs(__categoryId, __bannerCampaignId)
    }

    @JvmStatic
    public fun fromSavedStateHandle(savedStateHandle: SavedStateHandle): JapaSelectionFragmentArgs {
      val __categoryId : String?
      if (savedStateHandle.contains("categoryId")) {
        __categoryId = savedStateHandle["categoryId"]
        if (__categoryId == null) {
          throw IllegalArgumentException("Argument \"categoryId\" is marked as non-null but was passed a null value")
        }
      } else {
        throw IllegalArgumentException("Required argument \"categoryId\" is missing and does not have an android:defaultValue")
      }
      val __bannerCampaignId : String?
      if (savedStateHandle.contains("bannerCampaignId")) {
        __bannerCampaignId = savedStateHandle["bannerCampaignId"]
      } else {
        __bannerCampaignId = null
      }
      return JapaSelectionFragmentArgs(__categoryId, __bannerCampaignId)
    }
  }
}
