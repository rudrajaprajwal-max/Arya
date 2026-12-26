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
        if (task.status == "Completed") return@withContext Result.success()
        if (task.status == "Blocked") return@withContext Result.failure(workDataOf("reason" to "TASK_BLOCKED"))
        if (!AgentProviderConfig(applicationContext).isConfigured()) {
            store.setStatus(taskId, "Blocked", "AI provider credentials are not configured.")
            return@withContext Result.failure(workDataOf("reason" to "PROVIDER_NOT_CONFIGURED"))
        }
        store.setStatus(taskId, "In Progress", "")
        val config = AgentProviderConfig(applicationContext)
        val profile = AgentRuntimeProfile(
            agentId = task.agentId,
            roleName = task.agentId,
            department = "Assigned workforce role",
            systemInstructions = "You are a specialist member of the RUDRAJA software development organisation. Follow the task precisely. Do not claim tool actions you cannot perform. Return a concise result and explicit blockers.",
            toolGrants = emptyList(),
            providerId = "openai-compatible",
            modelId = config.modelId(),
            state = AgentRuntimeState.READY
        )
        val gateway = OpenAiCompatibleGateway(config)
        val request = AgentExecutionRequest(
            taskId = task.id.toString(),
            projectId = "RUDRAJA",
            assignedAgentId = task.agentId,
            instruction = task.title,
            context = task.notes
        )
        try {
            val response = gateway.execute(profile, request, emptyList())
            store.setStatus(taskId, "Completed", "")
            store.addReport(taskId, task.agentId, response.summary, "Model: ${config.modelId()}; Provider: ${gateway.providerId}")
            Result.success(workDataOf("task_id" to taskId, "agent_id" to task.agentId))
        } catch (error: Exception) {
            val message = error.message ?: error::class.java.simpleName
            store.setStatus(taskId, "Blocked", message)
            store.addReport(taskId, task.agentId, "Execution blocked: $message", "Provider request failed")
            Result.failure(workDataOf("task_id" to taskId, "reason" to message.take(500)))
        }
    }

    companion object {
        const val KEY_TASK_ID = "workforce_task_id"
        fun enqueue(context: Context, taskId: Long) {
            val request = OneTimeWorkRequestBuilder<AgentTaskWorker>()
                .setInputData(workDataOf(KEY_TASK_ID to taskId))
                .addTag("rudraja-agent-task-$taskId")
                .setBackoffCriteria(androidx.work.BackoffPolicy.EXPONENTIAL, 20, TimeUnit.SECONDS)
                .build()
            WorkManager.getInstance(context).enqueue(request)
        }
    }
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
