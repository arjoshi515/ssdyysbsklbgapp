package com.shreeramarchakaru.ssdyysbsklbgapp.japa.ui.category

import android.os.Bundle
import androidx.navigation.ActionOnlyNavDirections
import androidx.navigation.NavDirections
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.R
import kotlin.Int
import kotlin.String

public class JapaCategoryFragmentDirections private constructor() {
  private data class ActionCategoryToSelection(
    public val categoryId: String,
    public val bannerCampaignId: String? = null,
  ) : NavDirections {
    public override val actionId: Int = R.id.action_category_to_selection

    public override val arguments: Bundle
      get() {
        val result = Bundle()
        result.putString("categoryId", this.categoryId)
        result.putString("bannerCampaignId", this.bannerCampaignId)
        return result
      }
  }

  public companion object {
    public fun actionCategoryToSelection(categoryId: String, bannerCampaignId: String? = null):
        NavDirections = ActionCategoryToSelection(categoryId, bannerCampaignId)

    public fun actionCategoryToHistory(): NavDirections =
        ActionOnlyNavDirections(R.id.action_category_to_history)
  }
}
