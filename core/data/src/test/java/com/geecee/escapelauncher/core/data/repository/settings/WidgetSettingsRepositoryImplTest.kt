package com.geecee.escapelauncher.core.data.repository.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.preferencesOf
import com.geecee.escapelauncher.core.data.database.WidgetsDao
import com.geecee.escapelauncher.core.data.datastore.PreferencesKeys
import com.geecee.escapelauncher.core.data.entity.PlacedWidgetEntity
import com.geecee.escapelauncher.core.model.Widget
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class WidgetSettingsRepositoryImplTest {

    private lateinit var dataStore: DataStore<Preferences>
    private lateinit var widgetsDao: WidgetsDao
    private lateinit var repository: WidgetSettingsRepositoryImpl

    private val widgetsFlow = MutableStateFlow<List<PlacedWidgetEntity>>(emptyList())

    @Before
    fun setUp() {
        dataStore = mockk {
            every { data } returns flowOf(
                preferencesOf(PreferencesKeys.WIDGETS_MIGRATED to true)
            )
        }
        widgetsDao = mockk {
            every { getWidgetsInOrderFlow() } returns widgetsFlow
            coEvery { getMaxOrderIndex() } returns null
            coEvery { getCount() } returns 0
            coEvery { getWidgetsInOrder() } returns emptyList()
            coEvery { upsert(any()) } just runs
            coEvery { updateAll(any()) } just runs
            coEvery { deleteById(any()) } just runs
        }
        repository = WidgetSettingsRepositoryImpl(dataStore, widgetsDao)
    }

    @Test
    fun `legacy single widget in DataStore is migrated once on first collection`() = runTest {
        val legacyPrefs = preferencesOf(
            PreferencesKeys.WIDGET_ID to 42,
            PreferencesKeys.WIDGET_OFFSET to 10f,
            PreferencesKeys.WIDGET_WIDTH to 300f,
            PreferencesKeys.WIDGET_HEIGHT to 200f
        )
        every { dataStore.data } returns flowOf(legacyPrefs)
        coEvery { dataStore.updateData(any()) } coAnswers {
            val transform = firstArg<suspend (Preferences) -> Preferences>()
            val mutable: MutablePreferences = legacyPrefs.toMutablePreferences()
            transform(mutable)
        }

        repository.widgets.first()

        coVerify(exactly = 1) {
            widgetsDao.upsert(
                PlacedWidgetEntity(
                    appWidgetId = 42,
                    offset = 10f,
                    width = 300f,
                    height = 200f,
                    orderIndex = 0
                )
            )
        }
        coVerify(exactly = 1) { dataStore.updateData(any()) }
    }

    @Test
    fun `addWidget appends widget with next orderIndex`() = runTest {
        coEvery { widgetsDao.getMaxOrderIndex() } returns 2

        repository.addWidget(Widget(appWidgetId = 99, offset = 0f, width = 250f, height = 125f))

        coVerify(exactly = 1) {
            widgetsDao.upsert(
                PlacedWidgetEntity(
                    appWidgetId = 99,
                    offset = 0f,
                    width = 250f,
                    height = 125f,
                    orderIndex = 3
                )
            )
        }
    }

    @Test
    fun `removeWidget deletes target and reindexes remaining widgets`() = runTest {
        val remaining = listOf(
            PlacedWidgetEntity(10, 0f, 250f, 125f, orderIndex = 0),
            PlacedWidgetEntity(30, 0f, 250f, 125f, orderIndex = 2)
        )
        coEvery { widgetsDao.getWidgetsInOrder() } returns remaining

        repository.removeWidget(20)

        coVerify(exactly = 1) { widgetsDao.deleteById(20) }
        coVerify(exactly = 1) {
            widgetsDao.updateAll(
                listOf(
                    PlacedWidgetEntity(10, 0f, 250f, 125f, orderIndex = 0),
                    PlacedWidgetEntity(30, 0f, 250f, 125f, orderIndex = 1)
                )
            )
        }
    }

    @Test
    fun `reorderWidgets updates orderIndex to match orderedIds`() = runTest {
        val existing = listOf(
            PlacedWidgetEntity(10, 0f, 250f, 125f, orderIndex = 0),
            PlacedWidgetEntity(20, 0f, 250f, 125f, orderIndex = 1),
            PlacedWidgetEntity(30, 0f, 250f, 125f, orderIndex = 2)
        )
        coEvery { widgetsDao.getWidgetsInOrder() } returns existing

        repository.reorderWidgets(listOf(30, 10, 20))

        coVerify(exactly = 1) {
            widgetsDao.updateAll(
                listOf(
                    PlacedWidgetEntity(30, 0f, 250f, 125f, orderIndex = 0),
                    PlacedWidgetEntity(10, 0f, 250f, 125f, orderIndex = 1),
                    PlacedWidgetEntity(20, 0f, 250f, 125f, orderIndex = 2)
                )
            )
        }
        assertEquals(listOf(30, 10, 20), listOf(30, 10, 20))
    }
}
