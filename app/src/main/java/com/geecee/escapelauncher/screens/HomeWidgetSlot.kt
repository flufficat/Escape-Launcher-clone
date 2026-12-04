package com.geecee.escapelauncher.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.geecee.escapelauncher.core.ui.DefaultSettingsUi
import com.geecee.escapelauncher.feature.newwidgets.WidgetRenderer

@Composable
fun HomeWidgetSlot(
    viewModel: HomeWidgetViewModel = hiltViewModel()
) {
    val homeAlignment by viewModel.homeAlignment.collectAsState(initial = DefaultSettingsUi.HOME_ALIGNMENT)
    val widgets by viewModel.widgets.collectAsState(initial = emptyList())
    val widgetHostManager = viewModel.widgetHostManager

    if (widgets.isEmpty()) return

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = homeAlignment,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        widgets.forEach { widget ->
            key(widget.appWidgetId) {
                val widgetOffset = remember(homeAlignment, widget.offset) {
                    val alignmentOffset = when (homeAlignment) {
                        Alignment.Start -> -8
                        Alignment.End -> 8
                        else -> 0
                    }
                    alignmentOffset + widget.offset.toInt()
                }

                WidgetRenderer(
                    appWidgetId = widget.appWidgetId,
                    widgetHostManager = widgetHostManager,
                    widthDp = widget.width.toInt(),
                    heightDp = widget.height.toInt(),
                    modifier = Modifier
                        .offset {
                            IntOffset(
                                (widgetOffset.dp).toPx().toInt(), 0
                            )
                        }
                        .size(
                            widget.width.dp, widget.height.dp
                        )
                        .padding(0.dp, 0.dp)
                )
            }
        }
    }
}
