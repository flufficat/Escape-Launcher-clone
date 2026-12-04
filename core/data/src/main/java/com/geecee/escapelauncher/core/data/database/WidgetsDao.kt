package com.geecee.escapelauncher.core.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.geecee.escapelauncher.core.data.entity.PlacedWidgetEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WidgetsDao {
    @Query("SELECT * FROM placed_widgets ORDER BY orderIndex ASC, appWidgetId ASC")
    fun getWidgetsInOrderFlow(): Flow<List<PlacedWidgetEntity>>

    @Query("SELECT * FROM placed_widgets ORDER BY orderIndex ASC, appWidgetId ASC")
    suspend fun getWidgetsInOrder(): List<PlacedWidgetEntity>

    @Query("SELECT MAX(orderIndex) FROM placed_widgets")
    suspend fun getMaxOrderIndex(): Int?

    @Query("SELECT COUNT(*) FROM placed_widgets")
    suspend fun getCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(widget: PlacedWidgetEntity)

    @Update
    suspend fun updateAll(widgets: List<PlacedWidgetEntity>)

    @Query("DELETE FROM placed_widgets WHERE appWidgetId = :appWidgetId")
    suspend fun deleteById(appWidgetId: Int)
}
