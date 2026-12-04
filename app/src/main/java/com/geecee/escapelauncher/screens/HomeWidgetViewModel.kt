package com.geecee.escapelauncher.screens

import androidx.compose.ui.Alignment
import androidx.lifecycle.ViewModel
import com.geecee.escapelauncher.core.domain.repository.settings.AppearanceRepository
import com.geecee.escapelauncher.core.domain.repository.settings.WidgetSettingsRepository
import com.geecee.escapelauncher.feature.newwidgets.WidgetHostManager
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.flow.map

@HiltViewModel
class HomeWidgetViewModel @Inject constructor(
    widgetSettingsRepository: WidgetSettingsRepository,
    appearanceRepository: AppearanceRepository,
    val widgetHostManager: WidgetHostManager
) : ViewModel() {
    val widgets = widgetSettingsRepository.widgets

    val homeAlignment = appearanceRepository.homeAlignment.map { alignment ->
        when (alignment) {
            "Left" -> Alignment.Start
            "Center" -> Alignment.CenterHorizontally
            else -> Alignment.End
        }
    }
}
