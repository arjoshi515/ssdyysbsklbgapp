package com.shreeramarchakaru.ssdyysbsklbgapp.data.kotijapa

import android.content.Context
import com.shreeramarchakaru.ssdyysbsklbgapp.data.firebase.Rtdb
import com.shreeramarchakaru.ssdyysbsklbgapp.ui.admin.AdminSuggestFields
import com.shreeramarchakaru.ssdyysbsklbgapp.utils.LogUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class JapaTrackerConfigRepository(
    @Suppress("UNUSED_PARAMETER") context: Context,
    private val rootPath: String = JapaTrackerWhatsAppConfig.RTDB_CONFIG_ROOT
) {

    private val ref
        get() = Rtdb.instance.reference
            .child(rootPath)
            .child(JapaTrackerWhatsAppConfig.RTDB_WHATSAPP_PATH)

    suspend fun loadWhatsAppConfig(): JapaTrackerWhatsAppConfig = withContext(Dispatchers.IO) {
        try {
            val snap = ref.get().await()
            if (!snap.exists()) return@withContext JapaTrackerWhatsAppConfig.DEFAULT
            val template = snap.child("message_template").getValue(String::class.java)
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?.let(JapaTrackerWhatsAppConfig::decodeNewlines)
                ?: JapaTrackerWhatsAppConfig.DEFAULT_TEMPLATE
            val listTemplate = snap.child("message_template_list").getValue(String::class.java)
                ?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?.let(JapaTrackerWhatsAppConfig::decodeNewlines)
                ?: JapaTrackerWhatsAppConfig.DEFAULT_LIST_TEMPLATE
            val autoRaw = snap.child("auto_redirect_after_save").value
            val auto = when (autoRaw) {
                is Boolean -> autoRaw
                is Number -> autoRaw.toInt() != 0
                is String -> AdminSuggestFields.storedTf(autoRaw) == "T"
                else -> false
            }
            JapaTrackerWhatsAppConfig(
                messageTemplate = template,
                listMessageTemplate = listTemplate,
                autoRedirectAfterSave = auto
            )
        } catch (e: Exception) {
            LogUtils.logException(e)
            JapaTrackerWhatsAppConfig.DEFAULT
        }
    }

    suspend fun saveWhatsAppConfig(config: JapaTrackerWhatsAppConfig) = withContext(Dispatchers.IO) {
        ref.setValue(
            mapOf(
                "message_template" to config.messageTemplate.trim(),
                "message_template_list" to config.listMessageTemplate.trim(),
                "auto_redirect_after_save" to if (config.autoRedirectAfterSave) "T" else "F"
            )
        ).await()
    }
}