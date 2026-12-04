package com.geecee.escapelauncher.feature.newwidgets.options

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.geecee.escapelauncher.core.common.DefaultSettings
import com.geecee.escapelauncher.core.model.Widget
import com.geecee.escapelauncher.core.ui.R
import com.geecee.escapelauncher.core.ui.composables.SettingsButton
import com.geecee.escapelauncher.core.ui.composables.SettingsSlider
import com.geecee.escapelauncher.feature.newwidgets.WidgetHostManager
import com.geecee.escapelauncher.feature.newwidgets.WidgetRenderer

@Composable
internal fun EmptyWidgetsNotice(
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Text(
            text = stringResource(R.string.no_widgets_added),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(24.dp)
        )
    }
}

@Composable
internal fun WidgetOptionCard(
    widget: Widget,
    index: Int,
    totalCount: Int,
    isExpanded: Boolean,
    widgetHostManager: WidgetHostManager,
    onToggleExpand: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onUpdateWidget: (Widget) -> Unit,
    onRemoveWidget: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val fallbackName = stringResource(R.string.widget_fallback_name, index + 1)
    val widgetLabel = remember(widget.appWidgetId, fallbackName) {
        widgetHostManager.manager
            .getAppWidgetInfo(widget.appWidgetId)
            ?.loadLabel(context.packageManager)
            ?.toString()
            ?.takeIf { it.isNotBlank() }
            ?: fallbackName
    }

    Column(modifier = modifier.fillMaxWidth()) {
        WidgetCardHeader(
            label = widgetLabel,
            canMoveUp = index > 0,
            canMoveDown = index < totalCount - 1,
            isExpanded = isExpanded,
            onToggleExpand = onToggleExpand,
            onMoveUp = onMoveUp,
            onMoveDown = onMoveDown,
            onRemoveWidget = onRemoveWidget
        )

        AnimatedVisibility(visible = isExpanded) {
            WidgetExpandedControls(
                widget = widget,
                widgetHostManager = widgetHostManager,
                onUpdateWidget = onUpdateWidget,
                onRemoveWidget = onRemoveWidget
            )
        }
    }
}

@Composable
private fun WidgetCardHeader(
    label: String,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemoveWidget: () -> Unit
) {
    val bottomRadius = if (isExpanded) 8.dp else 24.dp

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 1.dp)
            .clickable(onClick = onToggleExpand),
        shape = RoundedCornerShape(
            topStart = 24.dp,
            topEnd = 24.dp,
            bottomStart = bottomRadius,
            bottomEnd = bottomRadius
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            )

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (canMoveUp) {
                    IconButton(onClick = onMoveUp) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowUp,
                            contentDescription = stringResource(R.string.move_widget_up)
                        )
                    }
                }
                if (canMoveDown) {
                    IconButton(onClick = onMoveDown) {
                        Icon(
                            imageVector = Icons.Default.KeyboardArrowDown,
                            contentDescription = stringResource(R.string.move_widget_down)
                        )
                    }
                }
                IconButton(onClick = onRemoveWidget) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = stringResource(R.string.remove_widget)
                    )
                }
            }
        }
    }
}

@Composable
private fun WidgetExpandedControls(
    widget: Widget,
    widgetHostManager: WidgetHostManager,
    onUpdateWidget: (Widget) -> Unit,
    onRemoveWidget: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            WidgetRenderer(
                appWidgetId = widget.appWidgetId,
                widgetHostManager = widgetHostManager,
                widthDp = widget.width.toInt(),
                heightDp = widget.height.toInt(),
                modifier = Modifier
                    .offset {
                        IntOffset((widget.offset.dp).toPx().toInt(), 0)
                    }
                    .size(widget.width.dp, widget.height.dp)
            )
        }

        SettingsSlider(
            label = stringResource(R.string.offset),
            value = widget.offset,
            onValueChange = { onUpdateWidget(widget.copy(offset = it)) },
            valueRange = -20f..20f,
            steps = 19,
            resetButtonContentDescription = stringResource(R.string.reset_to_default),
            onReset = { onUpdateWidget(widget.copy(offset = DefaultSettings.WIDGET_OFFSET)) }
        )

        SettingsSlider(
            label = stringResource(R.string.height),
            value = widget.height,
            onValueChange = { onUpdateWidget(widget.copy(height = it)) },
            valueRange = 100f..400f,
            steps = 9,
            resetButtonContentDescription = stringResource(R.string.reset_to_default),
            onReset = { onUpdateWidget(widget.copy(height = DefaultSettings.WIDGET_HEIGHT)) }
        )

        SettingsSlider(
            label = stringResource(R.string.width),
            value = widget.width,
            onValueChange = { onUpdateWidget(widget.copy(width = it)) },
            valueRange = 100f..400f,
            steps = 9,
            resetButtonContentDescription = stringResource(R.string.reset_to_default),
            onReset = { onUpdateWidget(widget.copy(width = DefaultSettings.WIDGET_WIDTH)) }
        )

        SettingsButton(
            label = stringResource(R.string.remove_widget),
            isBottomOfGroup = true,
            onClick = onRemoveWidget
        )
    }
}
