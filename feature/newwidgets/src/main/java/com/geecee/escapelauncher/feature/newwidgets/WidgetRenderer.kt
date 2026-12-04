package com.geecee.escapelauncher.feature.newwidgets

import android.appwidget.AppWidgetHostView
import android.appwidget.AppWidgetManager
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.util.SizeF
import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView

/**
 * A modular Composable for rendering an Android App Widget.
 *
 * @param appWidgetId The ID of the widget to render.
 * @param widgetHostManager The manager providing the AppWidgetHost and AppWidgetManager.
 * @param modifier Modifier for sizing and positioning the widget.
 * @param widthDp Optional width in dp used to notify the widget provider of its size.
 * @param heightDp Optional height in dp used to notify the widget provider of its size.
 */
@Composable
fun WidgetRenderer(
    appWidgetId: Int,
    widgetHostManager: WidgetHostManager,
    modifier: Modifier = Modifier,
    widthDp: Int? = null,
    heightDp: Int? = null
) {
    val context = LocalContext.current

    // Widget IDs are always positive; 0 is INVALID_APPWIDGET_ID and -1 is the launcher's "no widget" default
    if (appWidgetId <= AppWidgetManager.INVALID_APPWIDGET_ID) return

    // Create or retrieve the host view
    val hostView = remember(appWidgetId) {
        try {
            val widgetInfo = widgetHostManager.manager.getAppWidgetInfo(appWidgetId)
            if (widgetInfo != null) {
                widgetHostManager.host.createView(context, appWidgetId, widgetInfo).apply {
                    setAppWidget(appWidgetId, widgetInfo)
                }
            } else {
                Log.e("WidgetRenderer", "Widget info not found for ID $appWidgetId")
                null
            }
        } catch (e: Exception) {
            Log.e("WidgetRenderer", "Error creating widget view: ${e.message}")
            null
        }
    }

    val lastAppliedSize = remember(appWidgetId) {
        object {
            var size: Pair<Int, Int>? = null
        }
    }

    hostView?.let { view ->
        key(appWidgetId) {
            AndroidView(
                factory = {
                    (view.parent as? ViewGroup)?.removeView(view)
                    view
                },
                modifier = modifier,
                update = { updatedView ->
                    if (widthDp != null && heightDp != null) {
                        val targetSize = widthDp to heightDp
                        if (lastAppliedSize.size != targetSize) {
                            lastAppliedSize.size = targetSize
                            updateWidgetHostViewSize(updatedView, widthDp, heightDp)
                        }
                    }
                }
            )
        }
    }
}

private fun updateWidgetHostViewSize(
    view: AppWidgetHostView,
    widthDp: Int,
    heightDp: Int
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        view.updateAppWidgetSize(
            Bundle.EMPTY,
            listOf(SizeF(widthDp.toFloat(), heightDp.toFloat()))
        )
    } else {
        @Suppress("DEPRECATION")
        view.updateAppWidgetSize(null, widthDp, heightDp, widthDp, heightDp)
    }
}
