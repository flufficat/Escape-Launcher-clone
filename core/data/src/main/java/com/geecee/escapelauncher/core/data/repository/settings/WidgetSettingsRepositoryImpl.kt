package com.geecee.escapelauncher.core.data.repository.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import com.geecee.escapelauncher.core.common.DefaultSettings
import com.geecee.escapelauncher.core.data.database.WidgetsDao
import com.geecee.escapelauncher.core.data.datastore.PreferencesKeys
import com.geecee.escapelauncher.core.data.entity.PlacedWidgetEntity
import com.geecee.escapelauncher.core.data.entity.asEntity
import com.geecee.escapelauncher.core.domain.repository.settings.WidgetSettingsRepository
import com.geecee.escapelauncher.core.model.Widget
import jakarta.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class WidgetSettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>,
    private val widgetsDao: WidgetsDao
) : WidgetSettingsRepository {

    private val migrationMutex = Mutex()
    @Volatile
    private var migrationChecked = false

    override val widgets: Flow<List<Widget>> = flow {
        migrateLegacyWidgetIfNeeded()
        emitAll(
            widgetsDao.getWidgetsInOrderFlow().map { entities ->
                entities.map { it.asExternalModel() }
            }
        )
    }

    override suspend fun addWidget(widget: Widget) {
        migrateLegacyWidgetIfNeeded()
        if (widget.appWidgetId <= 0) return
        val nextOrder = (widgetsDao.getMaxOrderIndex() ?: -1) + 1
        widgetsDao.upsert(widget.copy(orderIndex = nextOrder).asEntity())
    }

    override suspend fun updateWidget(widget: Widget) {
        migrateLegacyWidgetIfNeeded()
        widgetsDao.upsert(widget.asEntity())
    }

    override suspend fun removeWidget(appWidgetId: Int) {
        migrateLegacyWidgetIfNeeded()
        widgetsDao.deleteById(appWidgetId)
        val remaining = widgetsDao.getWidgetsInOrder()
        if (remaining.isNotEmpty()) {
            val reindexed = remaining.mapIndexed { index, entity ->
                entity.copy(orderIndex = index)
            }
            widgetsDao.updateAll(reindexed)
        }
    }

    override suspend fun reorderWidgets(orderedIds: List<Int>) {
        migrateLegacyWidgetIfNeeded()
        val currentById = widgetsDao.getWidgetsInOrder().associateBy { it.appWidgetId }.toMutableMap()
        if (currentById.isEmpty()) return

        val updated = mutableListOf<PlacedWidgetEntity>()
        orderedIds.forEach { id ->
            currentById.remove(id)?.let { entity ->
                updated.add(entity.copy(orderIndex = updated.size))
            }
        }
        currentById.values.sortedBy { it.orderIndex }.forEach { remaining ->
            updated.add(remaining.copy(orderIndex = updated.size))
        }
        widgetsDao.updateAll(updated)
    }

    private suspend fun migrateLegacyWidgetIfNeeded() {
        if (migrationChecked) return
        migrationMutex.withLock {
            if (migrationChecked) return
            val prefs = dataStore.data.first()
            val alreadyMigrated = prefs[PreferencesKeys.WIDGETS_MIGRATED] == true
            if (!alreadyMigrated) {
                val legacyId = prefs[PreferencesKeys.WIDGET_ID] ?: DefaultSettings.WIDGET_ID
                if (legacyId > 0 && widgetsDao.getCount() == 0) {
                    widgetsDao.upsert(
                        PlacedWidgetEntity(
                            appWidgetId = legacyId,
                            offset = prefs[PreferencesKeys.WIDGET_OFFSET] ?: DefaultSettings.WIDGET_OFFSET,
                            width = prefs[PreferencesKeys.WIDGET_WIDTH] ?: DefaultSettings.WIDGET_WIDTH,
                            height = prefs[PreferencesKeys.WIDGET_HEIGHT] ?: DefaultSettings.WIDGET_HEIGHT,
                            orderIndex = 0
                        )
                    )
                }
                dataStore.edit { mutablePrefs ->
                    mutablePrefs[PreferencesKeys.WIDGETS_MIGRATED] = true
                    mutablePrefs[PreferencesKeys.WIDGET_ID] = DefaultSettings.WIDGET_ID
                }
            }
            migrationChecked = true
        }
    }
}
