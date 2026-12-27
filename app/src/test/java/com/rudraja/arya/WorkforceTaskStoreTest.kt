package com.rudraja.arya

import android.content.ContentValues
import org.robolectric.RuntimeEnvironment
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class WorkforceTaskStoreTest {
    private fun newStore(): WorkforceTaskStore {
        val context = RuntimeEnvironment.getApplication()
        context.deleteDatabase("rudraja_workforce.db")
        return WorkforceTaskStore(context)
    }

    @Test fun ownerCannotAcceptAwaitingReviewTaskWithoutSavedReport() {
        val store = newStore()
        val taskId = store.addTask("Review evidence", "qa-engineer", "Verify output")
        store.writableDatabase.update("tasks", ContentValues().apply { put("status", "Awaiting Review") }, "id=?", arrayOf(taskId.toString()))
        assertFalse(store.acceptReviewedTask(taskId))
        val status = store.readableDatabase.rawQuery("SELECT status FROM tasks WHERE id=?", arrayOf(taskId.toString()))
            .use { cursor -> cursor.moveToFirst(); cursor.getString(0) }
        assertEquals("Awaiting Review", status)
        val auditCount = store.readableDatabase.rawQuery("SELECT COUNT(*) FROM task_events WHERE task_id=?", arrayOf(taskId.toString()))
            .use { cursor -> cursor.moveToFirst(); cursor.getInt(0) }
        assertEquals(0, auditCount)
    }

    @Test fun ownerCanAcceptOnlyAfterSavedReportAndAuditIsWritten() {
        val store = newStore()
        val taskId = store.addTask("Review evidence", "qa-engineer", "Verify output")
        store.writableDatabase.update("tasks", ContentValues().apply { put("status", "Awaiting Review") }, "id=?", arrayOf(taskId.toString()))
        store.writableDatabase.insertOrThrow("reports", null, ContentValues().apply {
            put("task_id", taskId); put("agent_id", "qa-engineer"); put("summary", "Verified unit test output"); put("evidence", "CI run #123")
        })
        assertTrue(store.acceptReviewedTask(taskId))
        val status = store.readableDatabase.rawQuery("SELECT status FROM tasks WHERE id=?", arrayOf(taskId.toString()))
            .use { cursor -> cursor.moveToFirst(); cursor.getString(0) }
        assertEquals("Completed", status)
        val auditCount = store.readableDatabase.rawQuery("SELECT COUNT(*) FROM task_events WHERE task_id=? AND event_type='OWNER_ACCEPTED_VERIFIED_RESULT'", arrayOf(taskId.toString()))
            .use { cursor -> cursor.moveToFirst(); cursor.getInt(0) }
        assertEquals(1, auditCount)
    }

    @Test fun retryOnlyChangesBlockedTasksAndWritesAuditEvent() {
        val store = newStore()
        val taskId = store.addTask("Retry check", "qa-engineer", "Check retry gate")
        assertFalse(store.retryBlockedTask(taskId))
        store.writableDatabase.update("tasks", ContentValues().apply { put("status", "Blocked") }, "id=?", arrayOf(taskId.toString()))
        assertTrue(store.retryBlockedTask(taskId))
        val status = store.readableDatabase.rawQuery("SELECT status FROM tasks WHERE id=?", arrayOf(taskId.toString()))
            .use { cursor -> cursor.moveToFirst(); cursor.getString(0) }
        assertEquals("Queued", status)
        val auditCount = store.readableDatabase.rawQuery("SELECT COUNT(*) FROM task_events WHERE task_id=? AND event_type='OWNER_RETRY_APPROVED'", arrayOf(taskId.toString()))
            .use { cursor -> cursor.moveToFirst(); cursor.getInt(0) }
        assertEquals(1, auditCount)
    }
    @Test fun ownerCanQueueEightDistinctCoreAgentTasksInOneBatch() {
        val store = newStore()
        val assignments = store.addCoreTeamTasks("Complete pending RUDRAJA work", "Inspect assigned scope and deliver evidence.")
        assertEquals(8, assignments.size)
        assertEquals(8, assignments.map { it.second }.toSet().size)
        assertEquals(RudrajaAgentOrganization.roles.map { it.agentId }.toSet(), assignments.map { it.second }.toSet())
        val queued = assignments.count { (id, _) ->
            store.readableDatabase.rawQuery("SELECT status FROM tasks WHERE id=?", arrayOf(id.toString())).use { cursor ->
                cursor.moveToFirst() && cursor.getString(0) == "Queued"
            }
        }
        assertEquals(8, queued)
        val auditEvents = assignments.sumOf { (id, _) ->
            store.readableDatabase.rawQuery("SELECT COUNT(*) FROM task_events WHERE task_id=? AND event_type='OWNER_ASSIGNED_CORE_TEAM'", arrayOf(id.toString())).use { cursor ->
                cursor.moveToFirst(); cursor.getInt(0)
            }
        }
        assertEquals(8, auditEvents)
    }

    @Test fun ownerApprovedBuildDispatchIsPersistedInTaskAudit() {
        val store = newStore()
        val taskId = store.addTask("Android build", "SP-002", "Build after review")
        store.recordEvent(taskId, "OWNER", "OWNER_APPROVED_BUILD_DISPATCH", "GitHub accepted workflow dispatch")
        val event = store.readableDatabase.rawQuery(
            "SELECT agent_id, details FROM task_events WHERE task_id=? AND event_type='OWNER_APPROVED_BUILD_DISPATCH'",
            arrayOf(taskId.toString())
        ).use { cursor -> cursor.moveToFirst(); cursor.getString(0) to cursor.getString(1) }
        assertEquals("OWNER", event.first)
        assertEquals("GitHub accepted workflow dispatch", event.second)
    }

}
