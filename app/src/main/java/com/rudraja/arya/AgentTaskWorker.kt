package com.rudraja.arya

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.util.concurrent.TimeUnit

/**
 * WorkManager-backed durable execution for one queued workforce task.
 * It performs real model inference only after a provider credential is configured.
 * No GitHub/build tools are claimed: this worker currently executes text-only tasks.
 */
class AgentTaskWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val taskId = inputData.getLong(KEY_TASK_ID, -1L)
        if (taskId <= 0L) return@withContext Result.failure(workDataOf("reason" to "INVALID_TASK_ID"))
        val store = AgentTaskRuntimeStore(applicationContext)
        val task = store.find(taskId) ?: return@withContext Result.failure(workDataOf("reason" to "TASK_NOT_FOUND"))
        if (task.status == "Completed" || task.status == "Awaiting Review") return@withContext Result.success()
        if (task.status == "Blocked") return@withContext Result.failure(workDataOf("reason" to "TASK_BLOCKED"))
        if (task.status == "Delegated") {
            val children = store.childTasks(taskId)
            if (children.isEmpty()) {
                store.setStatus(taskId, "Blocked", "Delegated task has no child task records.")
                store.recordEvent(taskId, task.agentId, "BLOCKED", "Delegated task has no child task records.")
                return@withContext Result.failure(workDataOf("reason" to "DELEGATION_EMPTY"))
            }
            if (children.any { it.status == "Blocked" }) {
                store.setStatus(taskId, "Blocked", "At least one delegated child task is blocked.")
                store.recordEvent(taskId, task.agentId, "BLOCKED", "A delegated child task is blocked.")
                return@withContext Result.failure(workDataOf("reason" to "CHILD_TASK_BLOCKED"))
            }
            if (children.any { it.status != "Awaiting Review" && it.status != "Completed" }) return@withContext Result.retry()
            val childSummary = children.joinToString("\n\n") { "${it.agentId}: ${it.title}\n${it.notes}" }
            store.setStatus(taskId, "Awaiting Review", "")
            store.addReport(taskId, task.agentId, "Delegated work returned for Owner review.\n$childSummary",
                "Child task outputs stored locally; independent verification and Owner acceptance pending.")
            store.recordEvent(taskId, task.agentId, "AWAITING_REVIEW", "All delegated child outputs have returned.")
            store.parentsFor(taskId).forEach { AgentTaskWorker.enqueue(applicationContext, it) }
            return@withContext Result.success()
        }
        if (!AgentProviderConfig(applicationContext).isConfigured()) {
            store.setStatus(taskId, "Blocked", "AI provider credentials are not configured.")
            store.recordEvent(taskId, task.agentId, "BLOCKED", "Provider credentials are not configured.")
            return@withContext Result.failure(workDataOf("reason" to "PROVIDER_NOT_CONFIGURED"))
        }
        store.setStatus(taskId, "In Progress", "")
        store.recordEvent(taskId, task.agentId, "STARTED", "Model execution started.")
        val config = AgentProviderConfig(applicationContext)
        val profile = registeredRuntimeProfile(task.agentId, config.modelId())
        if (profile == null) {
            store.setStatus(taskId, "Blocked", "No registered workforce role exists for ${task.agentId}.")
            store.recordEvent(taskId, task.agentId, "BLOCKED", "No registered workforce role exists.")
            return@withContext Result.failure(workDataOf("reason" to "AGENT_PROFILE_NOT_FOUND"))
        }
        val gateway = OpenAiCompatibleGateway(config)
        val remainingBudget = store.remainingCompletionBudget(taskId)
        if (remainingBudget <= 0) {
            store.setStatus(taskId, "Blocked", "Task completion-token budget exhausted.")
            store.recordEvent(taskId, task.agentId, "TOKEN_BUDGET_BLOCKED", "No completion-token budget remains.")
            return@withContext Result.failure(workDataOf("reason" to "TASK_TOKEN_BUDGET_EXHAUSTED"))
        }
        val request = AgentExecutionRequest(
            taskId = task.id.toString(),
            projectId = "RUDRAJA",
            assignedAgentId = task.agentId,
            instruction = task.title,
            context = task.notes,
            maxCompletionTokens = minOf(1200, remainingBudget)
        )
        try {
            if (AgentDelegationRules.immediateReports(task.agentId).isNotEmpty()) {
                val allowed = AgentDelegationRules.immediateReports(task.agentId)
                val delegationRequest = request.copy(
                    instruction = "Decompose this work into 1 to 4 independently actionable child tasks. Assign each only to one of these immediate reports: ${allowed.joinToString()}. Return ONLY JSON with a tasks array; each item must have agentId, title and instruction. No markdown.",
                    context = task.notes
                )
                val plan = modelExecutionPermits.withPermit { gateway.execute(profile, delegationRequest, emptyList()) }
                store.recordUsage(taskId, task.agentId, gateway.providerId, config.modelId() ?: "unknown", plan.promptTokens, plan.completionTokens)
                if (!AgentTokenBudgetPolicy.hasVerifiedUsage(plan.promptTokens, plan.completionTokens, request.maxCompletionTokens)) {
                    store.setStatus(taskId, "Blocked", "Provider completion-token usage is missing or exceeds the request limit.")
                    store.recordEvent(taskId, task.agentId, "TOKEN_USAGE_UNVERIFIED", "Delegation stopped; usage must be provider-reported and within budget.")
                    return@withContext Result.failure(workDataOf("reason" to "TOKEN_USAGE_UNVERIFIED"))
                }
                val items = AgentDelegationRules.parseAndValidate(task.agentId, plan.summary)
                val childIds = store.createDelegatedTasks(taskId, items)
                store.setStatus(taskId, "Delegated", "")
                store.recordEvent(taskId, task.agentId, "DELEGATED", "Created ${childIds.size} child tasks.")
                childIds.forEach { AgentTaskWorker.enqueue(applicationContext, it) }
                return@withContext Result.success(workDataOf("task_id" to taskId, "delegated_count" to childIds.size))
            }
            val response = modelExecutionPermits.withPermit { gateway.execute(profile, request, emptyList()) }
            store.recordUsage(taskId, task.agentId, gateway.providerId, config.modelId() ?: "unknown", response.promptTokens, response.completionTokens)
            if (!AgentTokenBudgetPolicy.hasVerifiedUsage(response.promptTokens, response.completionTokens, request.maxCompletionTokens)) {
                store.setStatus(taskId, "Blocked", "Provider completion-token usage is missing or exceeds the request limit.")
                store.recordEvent(taskId, task.agentId, "TOKEN_USAGE_UNVERIFIED", "Report withheld; usage must be provider-reported and within budget.")
                return@withContext Result.failure(workDataOf("reason" to "TOKEN_USAGE_UNVERIFIED"))
            }
            store.setStatus(taskId, "Awaiting Review", "")
            store.addReport(taskId, task.agentId, response.summary, "Model: ${config.modelId()}; Provider: ${gateway.providerId}; Verification: pending Owner review")
            store.recordEvent(taskId, task.agentId, "AWAITING_REVIEW", "Model response saved. Independent verification and Owner acceptance are pending.")
            store.parentsFor(taskId).forEach { AgentTaskWorker.enqueue(applicationContext, it) }
            Result.success(workDataOf("task_id" to taskId, "agent_id" to task.agentId))
        } catch (error: Exception) {
            val message = error.message ?: error::class.java.simpleName
            val transient = message.contains("HTTP 429", true) ||
                Regex("HTTP 5[0-9]{2}").containsMatchIn(message) ||
                message.contains("timeout", true) || message.contains("temporarily unavailable", true) ||
                message.contains("connection reset", true)
            if (transient && runAttemptCount < 5) {
                store.setStatus(taskId, "Queued", "")
                store.recordEvent(taskId, task.agentId, "RETRY_SCHEDULED", "Transient provider error; WorkManager retry $runAttemptCount: ${message.take(500)}")
                Result.retry()
            } else {
                store.setStatus(taskId, "Blocked", message)
                store.addReport(taskId, task.agentId, "Execution blocked: $message", "Provider request failed")
                store.recordEvent(taskId, task.agentId, "BLOCKED", message.take(1000))
                store.parentsFor(taskId).forEach { AgentTaskWorker.enqueue(applicationContext, it) }
                Result.failure(workDataOf("task_id" to taskId, "reason" to message.take(500)))
            }
        }
    }

    companion object {
        const val KEY_TASK_ID = "workforce_task_id"
        // Process-wide cap shared by all WorkManager workers in this app process.
        // This bounds simultaneous provider requests; it is not a cross-device quota.
        private val modelExecutionPermits = Semaphore(2)
        fun enqueue(context: Context, taskId: Long) {
            AgentTaskRuntimeStore(context).recordEvent(taskId, "SYSTEM", "QUEUED", "Task submitted to Android WorkManager.")
            val request = OneTimeWorkRequestBuilder<AgentTaskWorker>()
                .setInputData(workDataOf(KEY_TASK_ID to taskId))
                .addTag("rudraja-agent-task-$taskId")
                .setBackoffCriteria(androidx.work.BackoffPolicy.EXPONENTIAL, 20, TimeUnit.SECONDS)
                .build()
            WorkManager.getInstance(context).enqueueUniqueWork("rudraja-agent-task-$taskId", androidx.work.ExistingWorkPolicy.KEEP, request)
        }
    }
}

internal object AgentTokenBudgetPolicy {
    const val DEFAULT_TASK_TREE_COMPLETION_LIMIT = 6000L
    fun hasVerifiedUsage(promptTokens: Int?, completionTokens: Int?, requestLimit: Int): Boolean =
        promptTokens != null && completionTokens != null && promptTokens >= 0 && completionTokens in 0..requestLimit
    fun remainingCompletionBudget(usedCompletionTokens: Long, limit: Long = DEFAULT_TASK_TREE_COMPLETION_LIMIT): Int =
        (limit - usedCompletionTokens.coerceAtLeast(0)).coerceIn(0, Int.MAX_VALUE.toLong()).toInt()
}

private data class RuntimeTask(val id: Long, val title: String, val agentId: String, val status: String, val notes: String)

private class AgentTaskRuntimeStore(context: Context) : SQLiteOpenHelper(context, "rudraja_workforce.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE IF NOT EXISTS tasks(id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT NOT NULL,agent_id TEXT NOT NULL,status TEXT NOT NULL DEFAULT 'Queued',notes TEXT,created_at TEXT DEFAULT CURRENT_TIMESTAMP)")
        db.execSQL("CREATE TABLE IF NOT EXISTS reports(id INTEGER PRIMARY KEY AUTOINCREMENT,task_id INTEGER NOT NULL,agent_id TEXT NOT NULL,summary TEXT NOT NULL,evidence TEXT,created_at TEXT DEFAULT CURRENT_TIMESTAMP,FOREIGN KEY(task_id) REFERENCES tasks(id))")
    }
    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
    override fun onOpen(db: SQLiteDatabase) {
        super.onOpen(db)
        db.execSQL("CREATE TABLE IF NOT EXISTS tasks(id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT NOT NULL,agent_id TEXT NOT NULL,status TEXT NOT NULL DEFAULT 'Queued',notes TEXT,created_at TEXT DEFAULT CURRENT_TIMESTAMP)")
        db.execSQL("CREATE TABLE IF NOT EXISTS reports(id INTEGER PRIMARY KEY AUTOINCREMENT,task_id INTEGER NOT NULL,agent_id TEXT NOT NULL,summary TEXT NOT NULL,evidence TEXT,created_at TEXT DEFAULT CURRENT_TIMESTAMP,FOREIGN KEY(task_id) REFERENCES tasks(id))")
        db.execSQL("CREATE TABLE IF NOT EXISTS task_events(id INTEGER PRIMARY KEY AUTOINCREMENT,task_id INTEGER NOT NULL,agent_id TEXT NOT NULL,event_type TEXT NOT NULL,details TEXT NOT NULL,created_at TEXT DEFAULT CURRENT_TIMESTAMP,FOREIGN KEY(task_id) REFERENCES tasks(id))")
        db.execSQL("CREATE TABLE IF NOT EXISTS task_links(parent_task_id INTEGER NOT NULL,child_task_id INTEGER NOT NULL UNIQUE,created_at TEXT DEFAULT CURRENT_TIMESTAMP,PRIMARY KEY(parent_task_id,child_task_id))")
        db.execSQL("CREATE TABLE IF NOT EXISTS model_usage(id INTEGER PRIMARY KEY AUTOINCREMENT,task_id INTEGER NOT NULL,agent_id TEXT NOT NULL,provider_id TEXT NOT NULL,model_id TEXT NOT NULL,prompt_tokens INTEGER,completion_tokens INTEGER,created_at TEXT DEFAULT CURRENT_TIMESTAMP)")
    }
    fun remainingCompletionBudget(taskId: Long): Int {
        // Shared allowance across this task and all delegated descendants.
        val used = readableDatabase.rawQuery(
            "WITH RECURSIVE task_tree(id) AS (SELECT ? UNION SELECT links.child_task_id FROM task_links links JOIN task_tree tree ON links.parent_task_id=tree.id) SELECT COALESCE(SUM(usage.completion_tokens),0) FROM model_usage usage JOIN task_tree tree ON usage.task_id=tree.id",
            arrayOf(taskId.toString())
        ).use { cursor -> if (cursor.moveToFirst()) cursor.getLong(0) else 0L }
        return AgentTokenBudgetPolicy.remainingCompletionBudget(used)
    }
    fun recordUsage(taskId: Long, agentId: String, provider: String, model: String, prompt: Int?, completion: Int?) {
        writableDatabase.insertOrThrow("model_usage", null, ContentValues().apply {
            put("task_id", taskId); put("agent_id", agentId); put("provider_id", provider); put("model_id", model)
            if (prompt != null) put("prompt_tokens", prompt)
            if (completion != null) put("completion_tokens", completion)
        })
        recordEvent(taskId, agentId, "MODEL_USAGE", "Provider-reported prompt_tokens=$prompt, completion_tokens=$completion; no price estimate applied.")
    }
    fun createDelegatedTasks(parentId: Long, items: List<DelegatedWorkItem>): List<Long> {
        require(items.isNotEmpty()) { "Delegation cannot be empty." }
        val db = writableDatabase
        val ids = mutableListOf<Long>()
        db.beginTransaction()
        try {
            // Reuse committed children if a retry follows insertion but precedes parent status update.
            val existing = db.rawQuery(
                "SELECT child_task_id FROM task_links WHERE parent_task_id=? ORDER BY child_task_id",
                arrayOf(parentId.toString())
            ).use { cursor ->
                val found = mutableListOf<Long>()
                while (cursor.moveToNext()) found += cursor.getLong(0)
                found
            }
            if (existing.isNotEmpty()) {
                db.setTransactionSuccessful()
                return existing
            }
            items.forEach { item ->
                val childId = db.insertOrThrow("tasks", null, ContentValues().apply {
                    put("title", item.title); put("agent_id", item.agentId); put("status", "Queued"); put("notes", item.instruction)
                })
                db.insertOrThrow("task_links", null, ContentValues().apply {
                    put("parent_task_id", parentId); put("child_task_id", childId)
                })
                ids.add(childId)
            }
            db.setTransactionSuccessful()
        } finally { db.endTransaction() }
        return ids
    }
    fun childTasks(parentId: Long): List<RuntimeTask> = readableDatabase.rawQuery(
        "SELECT t.id,t.title,t.agent_id,t.status,COALESCE(t.notes,'') FROM tasks t JOIN task_links l ON l.child_task_id=t.id WHERE l.parent_task_id=? ORDER BY t.id",
        arrayOf(parentId.toString())
    ).use { cursor ->
        val rows = mutableListOf<RuntimeTask>()
        while (cursor.moveToNext()) rows.add(RuntimeTask(cursor.getLong(0),cursor.getString(1),cursor.getString(2),cursor.getString(3),cursor.getString(4)))
        rows
    }
    fun parentsFor(childId: Long): List<Long> = readableDatabase.rawQuery(
        "SELECT parent_task_id FROM task_links WHERE child_task_id=?", arrayOf(childId.toString())
    ).use { cursor -> val rows=mutableListOf<Long>(); while(cursor.moveToNext()) rows.add(cursor.getLong(0)); rows }
    fun recordEvent(taskId: Long, agentId: String, type: String, details: String) {
        writableDatabase.insertOrThrow("task_events", null, ContentValues().apply {
            put("task_id", taskId); put("agent_id", agentId); put("event_type", type); put("details", details)
        })
    }
    fun find(id: Long): RuntimeTask? = readableDatabase.rawQuery(
        "SELECT id,title,agent_id,status,COALESCE(notes,'') FROM tasks WHERE id=?",
        arrayOf(id.toString())
    ).use { cursor ->
        if (!cursor.moveToFirst()) null else RuntimeTask(
            cursor.getLong(0), cursor.getString(1), cursor.getString(2), cursor.getString(3), cursor.getString(4)
        )
    }
    fun setStatus(id: Long, status: String, error: String) {
        writableDatabase.update("tasks", ContentValues().apply {
            put("status", status)
            if (error.isNotBlank()) put("notes", error)
        }, "id=?", arrayOf(id.toString()))
    }
    fun addReport(id: Long, agent: String, summary: String, evidence: String) {
        writableDatabase.insertOrThrow("reports", null, ContentValues().apply {
            put("task_id", id); put("agent_id", agent); put("summary", summary); put("evidence", evidence)
        })
    }
}
