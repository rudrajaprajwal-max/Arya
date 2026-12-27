package com.rudraja.arya

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONArray

/**
 * Durable, single-use Owner approvals stored in the app-local workforce database.
 * Approvals are bound to one task, agent, tool and exact sorted action set.
 */
data class OwnerApprovalRequest(
    val id: Long,
    val taskId: String,
    val agentId: String,
    val toolId: String,
    val actions: Set<String>,
    val status: String,
    val requestedAt: Long,
    val expiresAt: Long,
    val approvedAt: Long?,
    val approvedBy: String?
)

class SqliteOwnerApprovalRepository(context: Context) : SQLiteOpenHelper(
    context.applicationContext, "rudraja_workforce.db", null, 1
), AgentOwnerApprovalRepository {

    override fun onCreate(db: SQLiteDatabase) {
        createSchema(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        createSchema(db)
    }

    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        createSchema(db)
    }

    private fun createSchema(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE IF NOT EXISTS owner_approvals(
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                task_id TEXT NOT NULL,
                agent_id TEXT NOT NULL,
                tool_id TEXT NOT NULL,
                actions_json TEXT NOT NULL,
                status TEXT NOT NULL CHECK(status IN ('PENDING','APPROVED','REJECTED','CONSUMED','EXPIRED')),
                requested_at INTEGER NOT NULL,
                expires_at INTEGER NOT NULL,
                approved_at INTEGER,
                approved_by TEXT,
                consumed_at INTEGER,
                decision_note TEXT
            )""".trimIndent()
        )
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_owner_approvals_lookup ON owner_approvals(task_id,agent_id,tool_id,status)")
    }

    @Synchronized
    fun requestApproval(
        taskId: String,
        agentId: String,
        grant: AgentToolGrant,
        nowEpochMillis: Long = System.currentTimeMillis(),
        ttlMillis: Long = DEFAULT_TTL_MILLIS
    ): Long {
        require(taskId.isNotBlank() && agentId.isNotBlank() && grant.toolId.isNotBlank())
        require(grant.requiresOwnerApproval) { "Only protected tool grants can enter the Owner approval queue." }
        require(grant.allowedActions.isNotEmpty()) { "An approval must name at least one exact action." }
        require(ttlMillis in 1..MAX_TTL_MILLIS) { "Approval expiry must be between 1 ms and 7 days." }
        val actions = grant.allowedActions.toSortedSet()
        val values = ContentValues().apply {
            put("task_id", taskId)
            put("agent_id", agentId)
            put("tool_id", grant.toolId)
            put("actions_json", JSONArray(actions.toList()).toString())
            put("status", "PENDING")
            put("requested_at", nowEpochMillis)
            put("expires_at", nowEpochMillis + ttlMillis)
        }
        return writableDatabase.insertOrThrow("owner_approvals", null, values)
    }

    @Synchronized
    fun approve(approvalId: Long, ownerId: String, nowEpochMillis: Long = System.currentTimeMillis()): Boolean {
        require(ownerId.isNotBlank())
        val changed = writableDatabase.update("owner_approvals", ContentValues().apply {
            put("status", "APPROVED")
            put("approved_at", nowEpochMillis)
            put("approved_by", ownerId)
        }, "id=? AND status='PENDING' AND expires_at>?", arrayOf(approvalId.toString(), nowEpochMillis.toString()))
        return changed == 1
    }

    @Synchronized
    fun reject(approvalId: Long, ownerId: String, note: String = "", nowEpochMillis: Long = System.currentTimeMillis()): Boolean {
        val changed = writableDatabase.update("owner_approvals", ContentValues().apply {
            put("status", "REJECTED")
            put("decision_note", note.take(500))
            put("approved_by", ownerId)
            put("approved_at", nowEpochMillis)
        }, "id=? AND status='PENDING' AND expires_at>?", arrayOf(approvalId.toString(), nowEpochMillis.toString()))
        return changed == 1
    }

    override suspend fun consumeApproval(taskId: String, agentId: String, grant: AgentToolGrant): Boolean {
        if (taskId.isBlank() || agentId.isBlank() || grant.toolId.isBlank() || grant.allowedActions.isEmpty()) return false
        val now = System.currentTimeMillis()
        val expectedActions = JSONArray(grant.allowedActions.toSortedSet().toList()).toString()
        val db = writableDatabase
        db.beginTransaction()
        try {
            val id = db.rawQuery(
                """SELECT id FROM owner_approvals
                   WHERE task_id=? AND agent_id=? AND tool_id=? AND actions_json=?
                     AND status='APPROVED' AND expires_at>? AND consumed_at IS NULL
                   ORDER BY approved_at DESC, id DESC LIMIT 1""".trimIndent(),
                arrayOf(taskId, agentId, grant.toolId, expectedActions, now.toString())
            ).use { cursor -> if (cursor.moveToFirst()) cursor.getLong(0) else null }
            if (id == null) {
                db.execSQL("UPDATE owner_approvals SET status='EXPIRED' WHERE status IN ('PENDING','APPROVED') AND expires_at<=?", arrayOf(now))
                db.setTransactionSuccessful()
                return false
            }
            val changed = db.update("owner_approvals", ContentValues().apply {
                put("status", "CONSUMED")
                put("consumed_at", now)
            }, "id=? AND status='APPROVED' AND consumed_at IS NULL", arrayOf(id.toString()))
            if (changed != 1) return false
            db.setTransactionSuccessful()
            return true
        } finally {
            db.endTransaction()
        }
    }

    fun pendingApprovals(): List<OwnerApprovalRequest> = queryApprovals("status='PENDING'", null)
    fun historyForTask(taskId: String): List<OwnerApprovalRequest> =
        queryApprovals("task_id=?", arrayOf(taskId))

    private fun queryApprovals(selection: String, args: Array<String>?): List<OwnerApprovalRequest> {
        val rows = mutableListOf<OwnerApprovalRequest>()
        readableDatabase.query(
            "owner_approvals",
            arrayOf("id","task_id","agent_id","tool_id","actions_json","status","requested_at","expires_at","approved_at","approved_by"),
            selection, args, null, null, "requested_at DESC"
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val json = JSONArray(cursor.getString(4))
                val actions = (0 until json.length()).map { json.getString(it) }.toSet()
                rows += OwnerApprovalRequest(
                    cursor.getLong(0), cursor.getString(1), cursor.getString(2), cursor.getString(3),
                    actions, cursor.getString(5), cursor.getLong(6), cursor.getLong(7),
                    if (cursor.isNull(8)) null else cursor.getLong(8),
                    if (cursor.isNull(9)) null else cursor.getString(9)
                )
            }
        }
        return rows
    }

    companion object {
        const val DEFAULT_TTL_MILLIS = 24L * 60 * 60 * 1000
        const val MAX_TTL_MILLIS = 7L * DEFAULT_TTL_MILLIS
    }
}
