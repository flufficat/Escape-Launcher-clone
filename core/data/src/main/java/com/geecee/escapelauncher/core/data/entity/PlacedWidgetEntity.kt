package com.geecee.escapelauncher.core.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.geecee.escapelauncher.core.model.Widget

@Entity(tableName = "placed_widgets")
data class PlacedWidgetEntity(
    @PrimaryKey val appWidgetId: Int,
    val offset: Float,
    val width: Float,
    val height: Float,
    val orderIndex: Int
) {
    fun asExternalModel(): Widget = Widget(
        appWidgetId = appWidgetId,
        offset = offset,
        width = width,
        height = height,
        orderIndex = orderIndex
    )
}

fun Widget.asEntity(): PlacedWidgetEntity = PlacedWidgetEntity(
    appWidgetId = appWidgetId,
    offset = offset,
    width = width,
    height = height,
    orderIndex = orderIndex
)
