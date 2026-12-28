package com.shreeramarchakaru.ssdyysbsklbgapp.japa

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.map
import com.shreeramarchakaru.ssdyysbsklbgapp.data.database.JapaDatabase
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.Japa
import com.shreeramarchakaru.ssdyysbsklbgapp.data.models.JapaSession
import com.shreeramarchakaru.ssdyysbsklbgapp.data.popup.PopupBannerStore
import com.shreeramarchakaru.ssdyysbsklbgapp.data.repository.JapaRepository
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.constants.DefaultJapa
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.constants.JapaCategoryIds
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaCategory
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaItem
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.data.model.JapaSessionItem
import com.shreeramarchakaru.ssdyysbsklbgapp.japa.di.JapaFlowDataSource

class JapaFlowDataSourceImpl(context: Context) : JapaFlowDataSource {

    private val appContext = context.applicationContext
    private val repository: JapaRepository by lazy {
        JapaRepository(JapaDatabase.getDatabase(appContext).japaDao())
    }

    override fun observeAllJapas(): LiveData<List<JapaItem>> =
        repository.getAllJapas().map { list -> list.map { it.toItem() } }

    override fun observeJapasByCategory(categoryId: String): LiveData<List<JapaItem>> =
        repository.getJapasByCategory(categoryId).map { list -> list.map { it.toItem() } }

    override suspend fun getJapaById(japaId: Long): JapaItem? =
        repository.getJapaById(japaId)?.toItem()

    override suspend fun addJapa(japa: JapaItem): Long =
        repository.addJapa(japa.toEntity())

    override suspend fun updateJapa(japa: JapaItem) =
        repository.updateJapa(japa.toEntity())

    override suspend fun updateJapaCount(japaId: Long, count: Int) =
        repository.updateJapaCount(japaId, count)

    override suspend fun markJapaAsStarted(japaId: Long) =
        repository.markJapaAsStarted(japaId)

    override suspend fun markJapaAsCompleted(japaId: Long) =
        repository.markJapaAsCompleted(japaId)

    override suspend fun startJapaSession(japaId: Long): Long =
        repository.startJapaSession(japaId)

    override suspend fun updateJapaSession(session: JapaSessionItem) =
        repository.updateJapaSession(session.toEntity())

    override suspend fun getActiveSession(): JapaSessionItem? =
        repository.getActiveSession()?.toItem()

    override suspend fun getJapaIncrement(): Int = repository.getJapaIncrement()

    override suspend fun setJapaIncrement(increment: Int) =
        repository.setJapaIncrement(increment)

    override fun isBannerConsumed(bannerId: String): Boolean =
        PopupBannerStore.isConsumed(appContext, bannerId)

    override suspend fun syncCategoryJapaFromConfig(category: JapaCategory) {
        if (category.id == JapaCategoryIds.CUSTOM || !category.hasJapaTextConfig()) return
        val title = category.japaTitle!!.trim()
        val mantra = category.japaMantra!!.trim()
        val target = category.japaTargetCount.coerceAtLeast(1)
        val now = System.currentTimeMillis()

        if (category.id == JapaCategoryIds.SHRI_SURYANARAYAN) {
            val template = repository.getJapaById(DefaultJapa.TEMPLATE_ID)
            if (template != null) {
                repository.updateJapa(
                    template.copy(
                        name = title,
                        mantra = mantra,
                        targetCount = target,
                        categoryId = category.id,
                        updatedAt = now
                    )
                )
            }
            return
        }

        val existing = repository.getIdleCatalogJapaForCategory(category.id)
        if (existing != null) {
            repository.updateJapa(
                existing.copy(
                    name = title,
                    mantra = mantra,
                    targetCount = target,
                    updatedAt = now
                )
            )
        } else {
            repository.addJapa(
                Japa(
                    name = title,
                    mantra = mantra,
                    targetCount = target,
                    categoryId = category.id,
                    createdAt = now,
                    updatedAt = now
                )
            )
        }
    }

    private fun Japa.toItem() = JapaItem(
        id = id,
        name = name,
        mantra = mantra,
        targetCount = targetCount,
        currentCount = currentCount,
        imageUrl = imageUrl,
        localImagePath = localImagePath,
        isCompleted = isCompleted,
        isStarted = isStarted,
        completedAt = completedAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
        startJapaId = startJapaId,
        categoryId = categoryId
    )

    private fun JapaItem.toEntity() = Japa(
        id = id,
        name = name,
        mantra = mantra,
        targetCount = targetCount,
        currentCount = currentCount,
        imageUrl = imageUrl,
        localImagePath = localImagePath,
        isCompleted = isCompleted,
        isStarted = isStarted,
        completedAt = completedAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
        startJapaId = startJapaId,
        categoryId = categoryId.ifBlank { JapaCategoryIds.SHRI_SURYANARAYAN }
    )

    private fun JapaSession.toItem() = JapaSessionItem(
        id = id,
        japaId = japaId,
        sessionCount = sessionCount,
        startTime = startTime,
        endTime = endTime,
        isCompleted = isCompleted,
        remarks = remarks
    )

    private fun JapaSessionItem.toEntity() = JapaSession(
        id = id,
        japaId = japaId,
        sessionCount = sessionCount,
        startTime = startTime,
        endTime = endTime,
        isCompleted = isCompleted,
        remarks = remarks
    )
}