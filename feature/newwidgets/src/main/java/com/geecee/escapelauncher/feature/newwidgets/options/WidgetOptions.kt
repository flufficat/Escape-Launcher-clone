package com.geecee.escapelauncher.feature.newwidgets.options

import android.appwidget.AppWidgetProviderInfo
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.geecee.escapelauncher.core.ui.R
import com.geecee.escapelauncher.core.ui.composables.EscapeHeader
import com.geecee.escapelauncher.core.ui.composables.SettingsButton
import com.geecee.escapelauncher.core.ui.composables.SettingsSmallSpacer
import com.geecee.escapelauncher.core.ui.composables.SettingsSpacer
import com.geecee.escapelauncher.feature.newwidgets.WidgetAddFlow
import com.geecee.escapelauncher.feature.newwidgets.picker.CustomWidgetPicker

/**
 * Widget Setup screen supporting multiple placed widgets.
 *
 * @param onBackClick When back button is pressed
 */
@Composable
fun WidgetOptions(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: WidgetOptionsViewModel = hiltViewModel()
) {
    var showCustomPicker by rememberSaveable { mutableStateOf(false) }
    var selectedProviderInfo by remember { mutableStateOf<AppWidgetProviderInfo?>(null) }
    var expandedWidgetId by rememberSaveable { mutableStateOf<Int?>(null) }

    val widgets by viewModel.widgets.collectAsState()

    LaunchedEffect(widgets) {
        if (widgets.isNotEmpty() && widgets.none { it.appWidgetId == expandedWidgetId }) {
            expandedWidgetId = widgets.first().appWidgetId
        } else if (widgets.isEmpty()) {
            expandedWidgetId = null
        }
    }

    selectedProviderInfo?.let { info ->
        WidgetAddFlow(
            providerInfo = info,
            onWidgetConfigured = { newId ->
                viewModel.addWidget(newId)
                expandedWidgetId = newId
                selectedProviderInfo = null
            },
            onCancel = {
                selectedProviderInfo = null
            }
        )
    }

    if (showCustomPicker) {
        CustomWidgetPicker(
            onWidgetSelected = { info ->
                selectedProviderInfo = info
                showCustomPicker = false
            },
            onDismiss = { showCustomPicker = false }
        )
    }

    Box(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        LazyColumn(
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.Start,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            item(key = "header") {
                EscapeHeader(onBackClick, stringResource(R.string.widgets))
            }

            item(key = "add_widget") {
                SettingsButton(
                    label = stringResource(R.string.add_widget),
                    isTopOfGroup = true,
                    isBottomOfGroup = true,
                    onClick = { showCustomPicker = true }
                )
            }

            item(key = "spacer_top") { SettingsSpacer() }

            if (widgets.isEmpty()) {
                item(key = "empty_widgets") {
                    EmptyWidgetsNotice()
                }
            } else {
                itemsIndexed(
                    items = widgets,
                    key = { _, widget -> widget.appWidgetId }
                ) { index, widget ->
                    WidgetOptionCard(
                        widget = widget,
                        index = index,
                        totalCount = widgets.size,
                        isExpanded = expandedWidgetId == widget.appWidgetId,
                        widgetHostManager = viewModel.widgetHostManager,
                        onToggleExpand = {
                            expandedWidgetId = if (expandedWidgetId == widget.appWidgetId) {
                                null
                            } else {
                                widget.appWidgetId
                            }
                        },
                        onMoveUp = { viewModel.moveWidget(widget.appWidgetId, moveUp = true) },
                        onMoveDown = { viewModel.moveWidget(widget.appWidgetId, moveUp = false) },
                        onUpdateWidget = viewModel::updateWidget,
                        onRemoveWidget = { viewModel.removeWidget(widget.appWidgetId) }
                    )

                    if (index < widgets.lastIndex) {
                        SettingsSmallSpacer()
                    }
                }
            }

            item(key = "spacer_bottom_1") { SettingsSpacer() }
            item(key = "spacer_bottom_2") { SettingsSpacer() }
        }
    }
}
