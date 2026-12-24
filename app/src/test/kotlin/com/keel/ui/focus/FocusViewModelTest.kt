package com.keel.ui.focus

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.keel.data.EventMetaFactory
import com.keel.data.EventRepository
import com.keel.data.KeelDatabase
import com.keel.domain.BlockGroup
import com.keel.domain.BlockGroupId
import com.keel.domain.BlockTarget
import com.keel.domain.EMERGENCY_PASSES_PER_MONTH
import com.keel.domain.HabitId
import com.keel.domain.Strictness
import com.keel.domain.UnlockRule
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
class FocusViewModelTest {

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

    private fun viewModel() = FocusViewModel(
        events = EventRepository(db.eventDao()),
        meta = EventMetaFactory(deviceId = "phone-a"),
        context = RuntimeEnvironment.getApplication(),
    )

    @Test
    fun saveAndRemoveGroup() = runTest(dispatcher.scheduler) {
        val vm = viewModel()
        val group = BlockGroup(
            id = BlockGroupId("social"),
            name = "Social",
            targets = setOf(BlockTarget.App("com.instagram.android")),
            unlock = UnlockRule.One(HabitId("read")),
            strictness = Strictness.Soft,
        )

        vm.saveGroup(group)
        advanceUntilIdle()
        assertEquals(listOf(group), vm.uiState.first { it.groups.isNotEmpty() }.groups)

        vm.removeGroup(group.id)
        advanceUntilIdle()
        assertTrue(vm.uiState.first { it.groups.isEmpty() }.groups.isEmpty())
    }

    @Test
    fun looseningALockedGroupWaitsButTighteningIsInstant() = runTest(dispatcher.scheduler) {
        val vm = viewModel()
        val locked = BlockGroup(
            id = BlockGroupId("social"),
            name = "Social",
            targets = setOf(BlockTarget.App("com.instagram.android")),
            unlock = UnlockRule.One(HabitId("read")),
            strictness = Strictness.Locked,
        )
        val firm = locked.copy(strictness = Strictness.Firm)
        vm.saveGroup(firm)
        advanceUntilIdle()
        assertEquals(listOf(firm), vm.uiState.first { it.groups.size == 1 }.groups)

        vm.saveGroup(locked)
        advanceUntilIdle()
        val tightened = vm.uiState.first { it.groups.first().strictness == Strictness.Locked }
        assertEquals(listOf(locked), tightened.groups)
        assertTrue(tightened.pendingRuleChanges.isEmpty())

        vm.saveGroup(locked.copy(unlock = UnlockRule.All(setOf(HabitId("read"), HabitId("walk")))))
        advanceUntilIdle()
        val queued = vm.uiState.first { it.pendingRuleChanges.size == 1 }
        assertEquals(listOf(locked), queued.groups)
    }

    @Test
    fun emergencyPassIsLoggedAndLimited() = runTest(dispatcher.scheduler) {
        val vm = viewModel()
        assertTrue(vm.useEmergencyPass())
        val active = vm.uiState.first { it.emergencyPasses.size == 1 }
        assertTrue(active.passActive)
        assertEquals(EMERGENCY_PASSES_PER_MONTH - 1, active.passesLeft)
        assertEquals(false, vm.useEmergencyPass())
        advanceUntilIdle()
        assertEquals(1, vm.uiState.value.emergencyPasses.size)
    }
}
