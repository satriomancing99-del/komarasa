package id.komarasa.pos

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import id.komarasa.pos.data.database.AppDatabase
import id.komarasa.pos.data.model.AuditLog
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AuditLogDbTest {

    private lateinit var context: Context
    private lateinit var db: AppDatabase

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        AppDatabase.closeDatabase()
        val dbFile = context.getDatabasePath("komarasa_pos_db")
        if (dbFile.exists()) {
            dbFile.delete()
        }
        db = AppDatabase.getDatabase(context)
    }

    @After
    fun tearDown() {
        AppDatabase.closeDatabase()
        val dbFile = context.getDatabasePath("komarasa_pos_db")
        if (dbFile.exists()) {
            dbFile.delete()
        }
    }

    @Test
    fun testDirectAuditLogInsertionAndRetrieval() {
        runBlocking {
            val log = AuditLog(
                timestamp = System.currentTimeMillis(),
                userId = 1,
                username = "admin1",
                role = "ADMIN",
                eventType = "TEST_EVENT",
                description = "This is a test log description",
                dataBefore = "{ \"val\": 1 }",
                dataAfter = "{ \"val\": 2 }"
            )

            db.auditLogDao().insertAuditLog(log)

            val retrieved = db.auditLogDao().getAllAuditLogs().first()
            assertEquals(1, retrieved.size)
            assertEquals("TEST_EVENT", retrieved[0].eventType)
            assertEquals("This is a test log description", retrieved[0].description)
            assertEquals("{ \"val\": 1 }", retrieved[0].dataBefore)
            assertEquals("{ \"val\": 2 }", retrieved[0].dataAfter)
        }
    }
}
