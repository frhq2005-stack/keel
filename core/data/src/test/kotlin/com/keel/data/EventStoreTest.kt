package com.keel.data

import android.content.Context
import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class EventStoreTest {

    private val context: Context = RuntimeEnvironment.getApplication()
    private lateinit var db: KeelDatabase
    private lateinit var dao: EventDao

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder<KeelDatabase>(context)
            .setDriver(AndroidSQLiteDriver())
            .build()
        dao = db.eventDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun event(id: String, hlc: String = "0001", payload: String = "{}") = EventEntity(
        id = id,
        deviceId = "phone-a",
        hlc = hlc,
        schema = 1,
        type = "Ticked",
        payload = payload,
    )

    @Test
    fun roundTrip() = runTest {
        val first = event("a", hlc = "0001")
        val second = event("b", hlc = "0002")
        dao.insert(second)
        dao.insert(first)

        assertEquals(listOf(first, second), dao.getAll())
        assertEquals(listOf(first, second), dao.observeAll().first())
    }

    @Test
    fun duplicateInsertChangesNothing() = runTest {
        val original = event("a", payload = "original")
        assertEquals(1L, dao.insert(original))

        val duplicate = original.copy(payload = "changed")
        assertEquals(-1L, dao.insert(duplicate))

        assertEquals(1, dao.count())
        assertEquals("original", dao.getAll().single().payload)
    }

    @Test
    fun dataSurvivesAppRestart() = runTest {
        val name = "restart-test.db"
        context.deleteDatabase(name)
        try {
            val before = open(name)
            before.eventDao().insert(event("a", payload = "kept"))
            before.close()

            val after = open(name)
            assertEquals(1, after.eventDao().count())
            assertEquals("kept", after.eventDao().getAll().single().payload)
            after.close()
        } finally {
            context.deleteDatabase(name)
        }
    }

    @Test
    fun schemaWasExported() {
        val schema = java.io.File("schemas/com.keel.data.KeelDatabase/1.json")
        assertTrue("missing $schema", schema.isFile)
    }

    private fun open(name: String): KeelDatabase = Room.databaseBuilder<KeelDatabase>(context, name)
        .setDriver(AndroidSQLiteDriver())
        .build()
}
