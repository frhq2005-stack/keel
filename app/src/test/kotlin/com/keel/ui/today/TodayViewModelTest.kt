package com.keel.ui.today

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.keel.data.EventMetaFactory
import com.keel.data.EventRepository
import com.keel.data.KeelDatabase
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class TodayViewModelTest {

    private val day = LocalDate.of(2026, 12, 22)
    private val dispatcher = StandardTestDispatcher()
    private lateinit var db: KeelDatabase

    @Before
    fun setUp() {
        Dispatchers.setMain(dispatcher)
        val context: Context = RuntimeEnvironment.getApplication()
        db = Room.inMemoryDatabaseBuilder<KeelDatabase>(context)
            .setDriver(AndroidSQLiteDriver())
            .build()
    }

    @After
    fun tearDown() {
        db.close()
        Dispatchers.resetMain()
    }

    private fun viewModel() = TodayViewModel(
        events = EventRepository(db.eventDao()),
        meta = EventMetaFactory(deviceId = "phone-a"),
        today = { day },
    )

    @Test
    fun addTickUndoAndReopen() = runTest(dispatcher.scheduler) {
        val vm = viewModel()

        vm.addHabit("Read 10 pages")
        advanceUntilIdle()
        val item = vm.uiState.first { it.items.isNotEmpty() }.items.single()
        assertEquals("Read 10 pages", item.habit.name)
        assertFalse(item.done)

        vm.toggle(item.habit.id)
        advanceUntilIdle()
        assertTrue(vm.uiState.first { it.items.single().done }.items.single().done)

        vm.undo()
        advanceUntilIdle()
        assertFalse(vm.uiState.first { !it.items.single().done }.items.single().done)

        // A new ViewModel over the same stored log still sees the habit.
        val reopened = viewModel()
        assertEquals("Read 10 pages", reopened.uiState.first { it.items.isNotEmpty() }.items.single().habit.name)
    }
}
