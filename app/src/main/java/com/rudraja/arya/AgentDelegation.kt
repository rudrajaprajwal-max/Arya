package com.rudraja.arya

import org.json.JSONArray
import org.json.JSONObject

data class DelegatedWorkItem(val agentId: String, val title: String, val instruction: String)

/**
 * Validates model-proposed delegation against the fixed RUDRAJA reporting hierarchy.
 * The model may propose work, but cannot assign outside the immediate reporting layer.
 */
object AgentDelegationRules {
    fun immediateReports(agentId: String): List<String> = when {
        agentId.matches(Regex("MGR-[0-9]{2}")) -> {
            val manager = agentId.substringAfter('-').toIntOrNull() ?: 0
            if (manager !in 1..5) emptyList() else {
            val first = (manager - 1) * 4 + 1
            (first..(first + 3)).map { "HOD-%02d".format(it) }.filter { it.toInt() <= 20 }
            }
        }
        agentId.matches(Regex("HOD-[0-9]{2}")) -> {
            val department = agentId.substringAfter('-').toIntOrNull() ?: 0
            if (department !in 1..20) emptyList() else (1..75).filter { (it - 1) % 20 + 1 == department }.map { "TL-%02d".format(it) }
        }
        agentId.matches(Regex("TL-[0-9]{2,3}")) -> {
            val team = agentId.substringAfter('-').toIntOrNull() ?: 0
            if (team !in 1..75) emptyList() else {
                val department = (team - 1) % 20 + 1
                (1..400).filter { (it - 1) % 20 + 1 == department }.map { "SP-%03d".format(it) }
            }
        }
        else -> emptyList()
    }

    fun parseAndValidate(agentId: String, raw: String, maxItems: Int = 4): List<DelegatedWorkItem> {
        val allowed = immediateReports(agentId).toSet()
        require(allowed.isNotEmpty()) { "Agent $agentId has no delegatable reporting layer." }
        val json = JSONObject(raw)
        val tasks = json.optJSONArray("tasks") ?: JSONArray()
        require(tasks.length() in 1..maxItems) { "Delegation must contain between 1 and $maxItems child tasks." }
        val seen = mutableSetOf<String>()
        return (0 until tasks.length()).map { index ->
            val item = tasks.getJSONObject(index)
            val childAgent = item.optString("agentId").trim()
            require(childAgent in allowed) { "Delegation target $childAgent is not an immediate report of $agentId." }
            require(seen.add(childAgent)) { "Duplicate delegation target: $childAgent." }
            val title = item.optString("title").trim()
            val instruction = item.optString("instruction").trim()
            require(title.isNotBlank() && instruction.isNotBlank()) { "Every delegated task needs a title and instruction." }
            DelegatedWorkItem(childAgent, title.take(160), instruction.take(4000))
        }
    }
}
