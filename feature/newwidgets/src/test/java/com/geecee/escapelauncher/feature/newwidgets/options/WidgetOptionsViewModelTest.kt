package com.geecee.escapelauncher.feature.newwidgets.options

import com.geecee.escapelauncher.core.common.DefaultSettings
import com.geecee.escapelauncher.core.domain.repository.settings.WidgetSettingsRepository
import com.geecee.escapelauncher.core.model.Widget
import com.geecee.escapelauncher.feature.newwidgets.WidgetHostManager
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class WidgetOptionsViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()
    private val widgetsFlow = MutableStateFlow<List<Widget>>(emptyList())

    private lateinit var widgetSettingsRepository: WidgetSettingsRepository
    private lateinit var widgetHostManager: WidgetHostManager
    private lateinit var viewModel: WidgetOptionsViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        widgetSettingsRepository = mockk {
            every { widgets } returns widgetsFlow
            coEvery { addWidget(any()) } just runs
            coEvery { updateWidget(any()) } just runs
            coEvery { removeWidget(any()) } just runs
            coEvery { reorderWidgets(any()) } just runs
        }
        widgetHostManager = mockk(relaxed = true)
        viewModel = WidgetOptionsViewModel(widgetSettingsRepository, widgetHostManager)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `widgets StateFlow emits repository widgets`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.widgets.collect {} }

        val list = listOf(Widget(101), Widget(102))
        widgetsFlow.value = list

        assertEquals(list, viewModel.widgets.value)
    }

    @Test
    fun `addWidget persists widget with default dimensions`() = runTest {
        viewModel.addWidget(55)
        advanceUntilIdle()

        coVerify(exactly = 1) {
            widgetSettingsRepository.addWidget(
                Widget(
                    appWidgetId = 55,
                    offset = DefaultSettings.WIDGET_OFFSET,
                    width = DefaultSettings.WIDGET_WIDTH,
                    height = DefaultSettings.WIDGET_HEIGHT
                )
            )
        }
    }

    @Test
    fun `removeWidget deletes host id and removes from repository`() = runTest {
        viewModel.removeWidget(77)
        advanceUntilIdle()

        verify(exactly = 1) { widgetHostManager.deleteWidgetId(77) }
        coVerify(exactly = 1) { widgetSettingsRepository.removeWidget(77) }
    }

    @Test
    fun `moveWidget swaps adjacent widgets and persists order`() = runTest {
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.widgets.collect {} }
        widgetsFlow.value = listOf(Widget(1), Widget(2), Widget(3))

        viewModel.moveWidget(appWidgetId = 2, moveUp = true)
        advanceUntilIdle()

        coVerify(exactly = 1) {
            widgetSettingsRepository.reorderWidgets(listOf(2, 1, 3))
        }
    }
}
