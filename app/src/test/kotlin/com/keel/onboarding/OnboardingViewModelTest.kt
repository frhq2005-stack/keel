package com.keel.onboarding

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.keel.data.EventMetaFactory
import com.keel.data.EventRepository
import com.keel.data.KeelDatabase
import com.keel.domain.BlockTarget
import com.keel.domain.UnlockRule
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
class OnboardingViewModelTest {

    private val day = LocalDate.of(2026, 12, 23)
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

    private fun viewModel(ids: List<String> = listOf("habit-1", "group-1")): OnboardingViewModel {
        val queue = ids.toMutableList()
        return OnboardingViewModel(
            events = EventRepository(db.eventDao()),
            meta = EventMetaFactory(deviceId = "phone-a"),
            today = { day },
            newId = { queue.removeFirst() },
        )
    }

    @Test
    fun finishSavesTheFirstHabitAndItsBlockGroup() = runTest(dispatcher.scheduler) {
        var saved = false
        viewModel().finish("Read 10 pages", "com.instagram.android", "Instagram") { saved = true }
        advanceUntilIdle()

        val state = EventRepository(db.eventDao()).state.first { it.blockGroups.isNotEmpty() }
        advanceUntilIdle()
        val habit = state.habits.values.single()
        assertEquals("Read 10 pages", habit.name)
        assertEquals(day, habit.createdAt)
        val group = state.blockGroups.values.single()
        assertEquals(setOf(BlockTarget.App("com.instagram.android")), group.targets)
        assertEquals(UnlockRule.One(habit.id), group.unlock)
        assertTrue(saved)
    }

    @Test
    fun incompleteChoicesSaveNothing() = runTest(dispatcher.scheduler) {
        var saved = false
        viewModel().finish("  ", "com.instagram.android", "Instagram") { saved = true }
        advanceUntilIdle()

        assertEquals(0, db.eventDao().count())
        assertFalse(saved)
    }
}
