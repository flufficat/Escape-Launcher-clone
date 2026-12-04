package com.geecee.escapelauncher.core.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.geecee.escapelauncher.core.data.entity.PlacedWidgetEntity

@Database(entities = [PlacedWidgetEntity::class], version = 1, exportSchema = false)
abstract class WidgetsDatabase : RoomDatabase() {
    abstract fun widgetsDao(): WidgetsDao
}
