package com.keel.data

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import com.keel.domain.Habit
import com.keel.domain.HabitEvent
import com.keel.domain.HabitId
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import java.time.LocalDate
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class EventRepositoryTest {

    private lateinit var db: KeelDatabase
    private lateinit var repository: EventRepository
    private val id = HabitId("read")
    private val day = LocalDate.of(2026, 12, 22)
    private val habit = Habit(id = id, name = "Read", createdAt = day)

    @Before
    fun setUp() {
        val context: Context = RuntimeEnvironment.getApplication()
        db = Room.inMemoryDatabaseBuilder<KeelDatabase>(context)
            .setDriver(AndroidSQLiteDriver())
            .build()
        repository = EventRepository(db.eventDao())
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun meta(n: Int) = EventMeta(id = "e$n", deviceId = "phone-a", hlc = "%04d".format(n))

    @Test
    fun flowEmitsFoldedState() = runTest {
        assertTrue(repository.append(HabitEvent.Created(habit), meta(1)))
        assertTrue(repository.append(HabitEvent.Ticked(id, day), meta(2)))

        val state = repository.state.first()
        assertEquals(habit, state.habit(id))
        assertTrue(state.isDone(id, day))
    }

    @Test
    fun duplicateAppendChangesNothing() = runTest {
        assertTrue(repository.append(HabitEvent.Ticked(id, day), meta(1)))
        assertFalse(repository.append(HabitEvent.Unticked(id, day), meta(1)))

        val state = repository.state.first()
        assertTrue("the first event wins", state.isDone(id, day))
    }

    @Test
    fun brokenRowDoesNotHideGoodOnes() = runTest {
        db.eventDao().insert(EventEntity("bad", "phone-a", "0000", 1, "Ticked", "not json"))
        assertTrue(repository.append(HabitEvent.Ticked(id, day), meta(2)))

        val state = repository.state.first()
        assertTrue(state.isDone(id, day))
    }
}
