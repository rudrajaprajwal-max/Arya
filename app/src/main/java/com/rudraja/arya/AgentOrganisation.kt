package com.rudraja.arya

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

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
import kotlinx.coroutines.launch

internal data class WorkforceAgent(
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

internal val workforceAgents: List<WorkforceAgent> by lazy {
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

/** Returns the registered role definition; a profile is not proof of a live agent instance. */
internal fun registeredRuntimeProfile(agentId: String, modelId: String?): AgentRuntimeProfile? {
    val role = workforceAgents.firstOrNull { it.id == agentId } ?: return null
    val capabilities = role.capabilities.joinToString(", ")
    return AgentRuntimeProfile(
        agentId = role.id,
        roleName = role.title,
        department = role.department,
        systemInstructions = listOf(
            "You are " + role.name + ", a " + role.title + " in the RUDRAJA " + role.department + " department.",
            "Reporting line: " + role.reportsTo,
            "Core responsibility: " + role.responsibility,
            "Registered capabilities: " + capabilities + ".",
            "Work only within this role and the assigned task. Do not claim to run tools, edit repositories, build APKs, operate emulators, or verify external systems unless an enabled adapter returns evidence.",
            "Separate completed work, assumptions, blockers, and tests. Escalate work outside your authority."
        ).joinToString("\\n"),
        toolGrants = emptyList(),
        providerId = "openai-compatible",
        modelId = modelId,
        state = if (modelId.isNullOrBlank()) AgentRuntimeState.NOT_CONFIGURED else AgentRuntimeState.READY
    )
}

@OptIn(ExperimentalMaterial3Api::class)
private data class WorkforceTaskRow(val id:Long,val title:String,val agentId:String,val status:String,val notes:String)
private class WorkforceTaskStore(context:android.content.Context):SQLiteOpenHelper(context,"rudraja_workforce.db",null,1){
 override fun onCreate(db:SQLiteDatabase){db.execSQL("CREATE TABLE tasks(id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT NOT NULL,agent_id TEXT NOT NULL,status TEXT NOT NULL DEFAULT 'Queued',notes TEXT,created_at TEXT DEFAULT CURRENT_TIMESTAMP)");db.execSQL("CREATE TABLE reports(id INTEGER PRIMARY KEY AUTOINCREMENT,task_id INTEGER NOT NULL,agent_id TEXT NOT NULL,summary TEXT NOT NULL,evidence TEXT,created_at TEXT DEFAULT CURRENT_TIMESTAMP,FOREIGN KEY(task_id) REFERENCES tasks(id))")}
 override fun onUpgrade(db:SQLiteDatabase,oldVersion:Int,newVersion:Int){}
 override fun onOpen(db:SQLiteDatabase){super.onOpen(db);db.execSQL("CREATE TABLE IF NOT EXISTS task_events(id INTEGER PRIMARY KEY AUTOINCREMENT,task_id INTEGER NOT NULL,agent_id TEXT NOT NULL,event_type TEXT NOT NULL,details TEXT NOT NULL,created_at TEXT DEFAULT CURRENT_TIMESTAMP,FOREIGN KEY(task_id) REFERENCES tasks(id))");db.execSQL("CREATE TABLE IF NOT EXISTS task_links(parent_task_id INTEGER NOT NULL,child_task_id INTEGER NOT NULL UNIQUE,created_at TEXT DEFAULT CURRENT_TIMESTAMP,PRIMARY KEY(parent_task_id,child_task_id))");db.execSQL("CREATE TABLE IF NOT EXISTS model_usage(id INTEGER PRIMARY KEY AUTOINCREMENT,task_id INTEGER NOT NULL,agent_id TEXT NOT NULL,provider_id TEXT NOT NULL,model_id TEXT NOT NULL,prompt_tokens INTEGER,completion_tokens INTEGER,created_at TEXT DEFAULT CURRENT_TIMESTAMP)")}
 fun addTask(title:String,agent:String,notes:String):Long{ return writableDatabase.insertOrThrow("tasks",null,ContentValues().apply{put("title",title);put("agent_id",agent);put("notes",notes)}) }
 fun updateTask(id:Long,status:String){val agent=readableDatabase.rawQuery("SELECT agent_id FROM tasks WHERE id=?",arrayOf(id.toString())).use{if(it.moveToFirst())it.getString(0) else "OWNER"};writableDatabase.update("tasks",ContentValues().apply{put("status",status)},"id=?",arrayOf(id.toString()));writableDatabase.insertOrThrow("task_events",null,ContentValues().apply{put("task_id",id);put("agent_id","OWNER");put("event_type","OWNER_STATUS_CHANGE");put("details","Owner changed task $agent to $status")})}
 fun tasks():List<WorkforceTaskRow>{val out=mutableListOf<WorkforceTaskRow>();readableDatabase.rawQuery("SELECT id,title,agent_id,status,COALESCE(notes,'') FROM tasks ORDER BY id DESC",null).use{while(it.moveToNext())out.add(WorkforceTaskRow(it.getLong(0),it.getString(1),it.getString(2),it.getString(3),it.getString(4)))};return out}
 fun addReport(taskId:Long,agent:String,summary:String,evidence:String){writableDatabase.insertOrThrow("reports",null,ContentValues().apply{put("task_id",taskId);put("agent_id",agent);put("summary",summary);put("evidence",evidence)})}
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun WorkforceTaskBoard(){
 val context=androidx.compose.ui.platform.LocalContext.current
 val store=remember{WorkforceTaskStore(context)}
 var refresh by remember{mutableIntStateOf(0)}
 var title by remember{mutableStateOf("")};var instruction by remember{mutableStateOf("")}
 var selectedAgent by remember{mutableStateOf("MGR-01")};var reportTask by remember{mutableStateOf<WorkforceTaskRow?>(null)}
 var summary by remember{mutableStateOf("")};var evidence by remember{mutableStateOf("")}
 var workflowRuns by remember{mutableStateOf<List<GitHubWorkflowRun>>(emptyList())}
 var workflowMessage by remember{mutableStateOf("GitHub Actions status not loaded.")}
 var workflowLoading by remember{mutableStateOf(false)}
 val scope=rememberCoroutineScope()
 val tasks=remember(refresh){store.tasks()}
 Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
  Text("TASK ASSIGNMENT & REPORTING",color=Color(0xFF55D6D0),fontWeight=FontWeight.Bold,fontSize=15.sp)
  val organisationSprint = listOf(
   Triple("MGR-01","Organisation Runtime & Delegation Verification","Audit the existing workforce runtime, profile readiness, Manager→HOD→Team Lead→Specialist delegation, task persistence, retries and status accuracy. Identify and implement only verifiable fixes. Add focused tests. Do not claim 500 live agents; distinguish role profiles from running model workers."),
   Triple("MGR-02","Owner Authentication & Approval Queue","Complete secure Owner authentication for protected actions and an approval queue UI backed by the persistent single-use approval repository. Never use a default Owner identity or bypass authentication. Add tests for unauthorized, expired, rejected, exact-action and replay attempts."),
   Triple("MGR-03","Approved Tool Adapter Readiness","Audit GitHub, CI, build and emulator integration. Implement only real, permission-scoped adapters that are available in this app architecture; otherwise document exact blockers and leave capability PENDING. Protected writes must require authenticated Owner approval and audit evidence."),
   Triple("MGR-04","Token Budget & Execution Controls","Implement per-request and per-task token ceilings using provider-reported usage, safe handling when usage is missing, bounded concurrency and transparent usage reporting. Do not invent provider prices or claim monetary cost tracking without verified rates."),
   Triple("MGR-05","End-to-End QA & Acceptance","Create end-to-end tests for task creation, hierarchical delegation, worker execution, reports, evidence, audit events, retries, blocked states, Owner review and recovery. Produce a traceable acceptance checklist; do not mark unimplemented tools or agents Active.")
  )
  Button(
   onClick={
    organisationSprint.forEach { (agentId,taskTitle,taskNotes) ->
     val taskId=store.addTask(taskTitle,agentId,taskNotes)
     AgentTaskWorker.enqueue(context,taskId)
    }
    refresh++
   },
   modifier=Modifier.fillMaxWidth()
  ){ Text("DISPATCH 5 MANAGER WORKSTREAMS IN PARALLEL") }
  Text("এই dispatch পাঁচটি Manager-level task WorkManager queue-তে পাঠাবে। বাস্তব model execution-এর জন্য ডিভাইসে provider configuration থাকতে হবে; বর্তমান worker text-only, তাই এটি নিজে থেকে GitHub/build/emulator action চালাবে না।",color=Color(0xFFFFC86B),fontSize=10.sp)
  Text("Manager/HOD/Team Lead task হলে model-এর পরিকল্পনা যাচাই করে immediate reporting layer-এ child task তৈরি হয়। Specialist output ফিরে এলে parent task Owner review-তে যায়। Provider credential দরকার; GitHub/build/emulator execution এখনও সীমিত read-only integration ও approval adapter-এর অপেক্ষায়।",color=Color(0xFFFFC86B),fontSize=11.sp)
  OutlinedTextField(title,{title=it},modifier=Modifier.fillMaxWidth(),label={Text("Task title")},singleLine=true)
  OutlinedTextField(instruction,{instruction=it},modifier=Modifier.fillMaxWidth(),label={Text("Instruction / context")})
  var expanded by remember{mutableStateOf(false)}
  ExposedDropdownMenuBox(expanded=expanded,onExpandedChange={expanded=!expanded}){
   OutlinedTextField(selectedAgent,{selectedAgent=it},readOnly=true,modifier=Modifier.menuAnchor().fillMaxWidth(),label={Text("Assigned Agent ID")})
   ExposedDropdownMenu(expanded=expanded,onDismissRequest={expanded=false}){
    workforceAgents.forEach{agent->DropdownMenuItem(text={Text(agent.id+" · "+agent.name)},onClick={selectedAgent=agent.id;expanded=false})}
   }
  }
  Button(onClick={if(title.isNotBlank()){val taskId=store.addTask(title.trim(),selectedAgent,instruction.trim());AgentTaskWorker.enqueue(context,taskId);title="";instruction="";refresh++}},enabled=title.isNotBlank(),modifier=Modifier.fillMaxWidth()){Text("CREATE & QUEUE AI TASK")}
  OutlinedButton(enabled=!workflowLoading,onClick={
   workflowLoading=true;workflowMessage="Loading public GitHub Actions status…"
   scope.launch {
    try { workflowRuns=GitHubWorkflowStatusAdapter().latestRuns(10);workflowMessage="Read-only GitHub Actions status · public repository" }
    catch(error:Exception){workflowMessage="GitHub status unavailable: "+(error.message?:error::class.java.simpleName)}
    finally { workflowLoading=false }
   }
  },modifier=Modifier.fillMaxWidth()){Text(if(workflowLoading) "CHECKING GITHUB ACTIONS…" else "REFRESH GITHUB BUILD / EMULATOR STATUS")}
  Text(workflowMessage,color=Color(0xFFFFC86B),fontSize=10.sp)
  workflowRuns.forEach { run ->
   Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF172A40)),modifier=Modifier.fillMaxWidth()) {
    Column(Modifier.padding(8.dp),verticalArrangement=Arrangement.spacedBy(2.dp)) {
     Text(run.name,color=Color.White,fontWeight=FontWeight.SemiBold,fontSize=11.sp)
     Text("${run.status} · ${run.conclusion?: "pending"} · ${run.commit}",color=Color(0xFF55D6D0),fontSize=10.sp)
     Text(run.branch,color=Color(0xFF9EB4CE),fontSize=9.sp)
    }
   }
  }
  Text("Saved tasks: "+tasks.size,color=Color.White,fontWeight=FontWeight.SemiBold)
  tasks.forEach{task->Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF111F32)),modifier=Modifier.fillMaxWidth()){
   Column(Modifier.padding(10.dp),verticalArrangement=Arrangement.spacedBy(4.dp)){
    Text("#"+task.id+" · "+task.title,color=Color.White,fontWeight=FontWeight.Bold)
    Text(task.agentId+" · "+task.status,color=Color(0xFFFFC86B),fontSize=11.sp)
    if(task.notes.isNotBlank())Text(task.notes,color=Color(0xFFB9CBE0),fontSize=11.sp)
    Row{listOf("Queued","In Progress","Delegated","Awaiting Review","Blocked","Completed").forEach{status->TextButton(onClick={store.updateTask(task.id,status);refresh++}){Text(status,fontSize=9.sp)}};TextButton(onClick={reportTask=task}){Text("REPORT",fontSize=9.sp,color=Color(0xFF55D6D0))}}
   }
  }}
  reportTask?.let{task->AlertDialog(onDismissRequest={reportTask=null},title={Text("Agent report · #"+task.id)},text={Column{OutlinedTextField(summary,{summary=it},label={Text("Summary")});OutlinedTextField(evidence,{evidence=it},label={Text("Evidence / commit / test")})}},confirmButton={TextButton(onClick={if(summary.isNotBlank()){store.addReport(task.id,task.agentId,summary,evidence);summary="";evidence="";reportTask=null;refresh++}}){Text("SAVE REPORT")}},dismissButton={TextButton(onClick={reportTask=null}){Text("CANCEL")}})}
 }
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
        WorkforceTaskBoard()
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
