package com.geecee.escapelauncher.core.model

/**
 * Data model for a placed widget on the home screen.
 */
data class Widget(
    val appWidgetId: Int,
    val offset: Float = 0f,
    val width: Float = 250f,
    val height: Float = 125f,
    val orderIndex: Int = 0
)
