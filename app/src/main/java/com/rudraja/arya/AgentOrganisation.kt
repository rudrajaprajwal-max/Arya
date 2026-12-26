package com.rudraja.arya

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private data class WorkforceAgent(
    val id: String, val name: String, val title: String, val tier: String,
    val department: String, val reportsTo: String, val responsibility: String,
    val capabilities: List<String>, val status: String = "Role defined · Runtime pending"
)

private val workforceDepartments = listOf(
    "Software Architecture", "Android Development", "Backend Development", "Frontend Development",
    "UI/UX Design", "Database Engineering", "AI & ML Research", "KP Astrology",
    "Vedic Astrology", "Numerology", "Calculation Research", "QA Automation",
    "Emulator Testing", "Bug Investigation", "Cybersecurity", "DevOps & CI/CD",
    "GitHub Management", "Documentation", "Performance Engineering", "Product Management"
)

private val workforceAgents: List<WorkforceAgent> by lazy {
    val managers = (1..5).map { i ->
        WorkforceAgent("MGR-%02d".format(i), "Executive Manager %02d".format(i), "Executive Manager", "Manager", "Executive Office", "Arya · Chief AI Coordinator",
            "চারটি Department-এর পরিকল্পনা, অগ্রগতি ও ঝুঁকি সমন্বয়।",
            listOf("Department planning", "Work allocation", "Status reporting", "Escalation"))
    }
    val heads = workforceDepartments.mapIndexed { i, dept ->
        WorkforceAgent("HOD-%02d".format(i + 1), "$dept Head", "Department Head", "Department Head", dept,
            "MGR-%02d".format(i / 4 + 1), "$dept বিভাগের কাজ, মান ও deliverable পরিচালনা।",
            listOf("Task breakdown", "Specialist coordination", "Quality review", "Department report"))
    }
    val leads = (1..75).map { i ->
        val deptIndex = (i - 1) % workforceDepartments.size
        WorkforceAgent("TL-%02d".format(i), "Team Lead %02d".format(i), "Team Leader", "Team Lead",
            workforceDepartments[deptIndex], "HOD-%02d".format(deptIndex + 1),
            "ছোট দলের কাজ ভাগ, blocker শনাক্ত ও Head-কে রিপোর্ট।",
            listOf("Task assignment", "Progress tracking", "Blocker escalation", "Review"))
    }
    val specialists = (1..400).map { i ->
        val deptIndex = (i - 1) % workforceDepartments.size
        val dept = workforceDepartments[deptIndex]
        WorkforceAgent("SP-%03d".format(i), "$dept Specialist %03d".format(i), "Specialist AI Worker", "Specialist",
            dept, "TL-%02d".format((i - 1) % 75 + 1),
            "$dept-এর নির্দিষ্ট engineering, research বা delivery task-এর জন্য নির্ধারিত role।",
            when (dept) {
                "Android Development" -> listOf("Kotlin", "Jetpack Compose", "Android build")
                "QA Automation", "Emulator Testing" -> listOf("Test planning", "Failure analysis", "Regression checks")
                "DevOps & CI/CD" -> listOf("Build pipeline", "Workflow monitoring", "Artifact verification")
                "KP Astrology", "Vedic Astrology", "Numerology", "Calculation Research" -> listOf("Rule research", "Calculation verification", "Test cases")
                "Cybersecurity" -> listOf("Threat review", "Permission audit", "Security testing")
                else -> listOf("Research", "Implementation support", "Documentation", "Verification")
            })
    }
    managers + heads + leads + specialists
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIWorkforcePage() {
    var query by remember { mutableStateOf("") }
    var tier by remember { mutableStateOf("All") }
    var department by remember { mutableStateOf("All") }
    var selected by remember { mutableStateOf<WorkforceAgent?>(null) }
    val agents = remember { workforceAgents }
    val filtered = remember(query, tier, department, agents) {
        agents.filter { a ->
            (tier == "All" || a.tier == tier) &&
            (department == "All" || a.department == department) &&
            (query.isBlank() || listOf(a.id, a.name, a.title, a.department, a.reportsTo).any { it.contains(query, true) })
        }
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("RUDRAJA · AI ORGANISATION", color = Color(0xFFFFC86B), fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
        Text("Master Workforce Registry · Owner visibility", color = Color(0xFF9EB4CE), fontSize = 12.sp)
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF12243A)), border = BorderStroke(1.dp, Color(0xFF2B5269))) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("ARYA · Chief AI Coordinator", color = Color(0xFF55D6D0), fontWeight = FontWeight.Bold)
                Text("তোমার নির্দেশ → Arya → Manager → Department Head → Team Lead → Specialist", color = Color.White, fontSize = 12.sp)
                Text("এই Registry-তে ৫০০টি প্রস্তাবিত Agent role আছে। এগুলো এখনো ৫০০টি live AI runtime নয়।", color = Color(0xFFFFC86B), fontSize = 12.sp)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
            WorkforceMetric("500", "Role profiles", Modifier.weight(1f))
            WorkforceMetric("5", "Managers", Modifier.weight(1f))
            WorkforceMetric("20", "Departments", Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(7.dp), modifier = Modifier.fillMaxWidth()) {
            WorkforceMetric("75", "Team leads", Modifier.weight(1f))
            WorkforceMetric("400", "Specialists", Modifier.weight(1f))
        }
        Text("Agent Directory", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        OutlinedTextField(query, { query = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Search ID, Agent or Department") }, singleLine = true)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
            listOf("All", "Manager", "Department Head", "Team Lead", "Specialist").forEach { value ->
                FilterChip(selected = tier == value, onClick = { tier = value }, label = { Text(if (value == "All") "All" else value, fontSize = 10.sp) })
            }
        }
        var expanded by remember { mutableStateOf(false) }
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            OutlinedTextField(department, {}, readOnly = true, modifier = Modifier.menuAnchor().fillMaxWidth(), label = { Text("Department filter") }, trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) })
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                DropdownMenuItem(text = { Text("All Departments") }, onClick = { department = "All"; expanded = false })
                workforceDepartments.forEach { dept -> DropdownMenuItem(text = { Text(dept) }, onClick = { department = dept; expanded = false }) }
            }
        }
        Text("${filtered.size}টি Agent Profile", color = Color(0xFF55D6D0), fontWeight = FontWeight.SemiBold)
        filtered.take(100).forEach { agent ->
            Card(modifier = Modifier.fillMaxWidth().clickable { selected = agent },
                colors = CardDefaults.cardColors(containerColor = Color(0xFF111F32)),
                border = BorderStroke(1.dp, Color(0xFF29415B))) {
                Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text(agent.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        Text("${agent.id} · ${agent.department}", color = Color(0xFF9EB4CE), fontSize = 10.sp)
                        Text(agent.status, color = Color(0xFFFFC86B), fontSize = 10.sp)
                    }
                    Text("DETAILS  ›", color = Color(0xFF55D6D0), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        if (filtered.size > 100) Text("প্রথম ১০০টি ফলাফল দেখানো হচ্ছে। Search বা Department filter ব্যবহার করে বাকি Profile খুঁজে নাও।", color = Color(0xFF9EB4CE), fontSize = 11.sp)
        selected?.let { agent ->
            AlertDialog(onDismissRequest = { selected = null }, containerColor = Color(0xFF12243A),
                title = { Text(agent.name, color = Color(0xFFFFC86B)) },
                text = {
                    Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        WorkforceDetail("Agent ID", agent.id)
                        WorkforceDetail("Designation", agent.title)
                        WorkforceDetail("Department", agent.department)
                        WorkforceDetail("Reports to", agent.reportsTo)
                        WorkforceDetail("Runtime status", "Not provisioned · Role definition only")
                        WorkforceDetail("Responsibility", agent.responsibility)
                        Text("Capability profile", color = Color(0xFF55D6D0), fontWeight = FontWeight.Bold)
                        agent.capabilities.forEach { Text("• $it", color = Color.White, fontSize = 12.sp) }
                        Text("Model, credentials, tools, task history, usage and performance appear only after a real runtime is connected and evidence is collected.", color = Color(0xFFFFC86B), fontSize = 11.sp)
                    }
                },
                confirmButton = { TextButton(onClick = { selected = null }) { Text("CLOSE") } })
        }
    }
}

@Composable
private fun WorkforceMetric(value: String, label: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Color(0xFF172A40))) {
        Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(value, color = Color(0xFFFFC86B), fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(label, color = Color(0xFF9EB4CE), fontSize = 10.sp)
        }
    }
}

@Composable
private fun WorkforceDetail(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, color = Color(0xFF55D6D0), fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Text(value, color = Color.White, fontSize = 12.sp)
    }
}
