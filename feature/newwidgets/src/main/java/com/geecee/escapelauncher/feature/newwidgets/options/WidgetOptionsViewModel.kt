package com.geecee.escapelauncher.feature.newwidgets.options

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.geecee.escapelauncher.core.common.DefaultSettings
import com.geecee.escapelauncher.core.domain.repository.settings.WidgetSettingsRepository
import com.geecee.escapelauncher.core.model.Widget
import com.geecee.escapelauncher.feature.newwidgets.WidgetHostManager
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class WidgetOptionsViewModel @Inject constructor(
    private val widgetSettingsRepository: WidgetSettingsRepository,
    val widgetHostManager: WidgetHostManager
) : ViewModel() {

    val widgets: StateFlow<List<Widget>> = widgetSettingsRepository.widgets
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    fun addWidget(appWidgetId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            widgetSettingsRepository.addWidget(
                Widget(
                    appWidgetId = appWidgetId,
                    offset = DefaultSettings.WIDGET_OFFSET,
                    width = DefaultSettings.WIDGET_WIDTH,
                    height = DefaultSettings.WIDGET_HEIGHT
                )
            )
        }
    }

    fun updateWidget(widget: Widget) {
        viewModelScope.launch(Dispatchers.IO) {
            widgetSettingsRepository.updateWidget(widget)
        }
    }

    fun removeWidget(appWidgetId: Int) {
        widgetHostManager.deleteWidgetId(appWidgetId)
        viewModelScope.launch(Dispatchers.IO) {
            widgetSettingsRepository.removeWidget(appWidgetId)
        }
    }

    fun moveWidget(appWidgetId: Int, moveUp: Boolean) {
        val current = widgets.value
        val index = current.indexOfFirst { it.appWidgetId == appWidgetId }
        if (index == -1) return

        val targetIndex = if (moveUp) index - 1 else index + 1
        if (targetIndex !in current.indices) return

        val reordered = current.map { it.appWidgetId }.toMutableList()
        val movedId = reordered.removeAt(index)
        reordered.add(targetIndex, movedId)

        viewModelScope.launch(Dispatchers.IO) {
            widgetSettingsRepository.reorderWidgets(reordered)
        }
    }
}
