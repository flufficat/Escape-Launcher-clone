package com.geecee.escapelauncher.core.domain.repository.settings

import com.geecee.escapelauncher.core.model.Widget
import kotlinx.coroutines.flow.Flow

interface WidgetSettingsRepository {
    val widgets: Flow<List<Widget>>
    suspend fun addWidget(widget: Widget)
    suspend fun updateWidget(widget: Widget)
    suspend fun removeWidget(appWidgetId: Int)
    suspend fun reorderWidgets(orderedIds: List<Int>)
}
