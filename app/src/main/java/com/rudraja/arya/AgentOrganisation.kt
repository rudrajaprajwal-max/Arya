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
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout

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
        WorkforceAgent("TL-%03d".format(i), "Team Lead %02d".format(i), "Team Leader", "Team Lead",
            workforceDepartments[deptIndex], "HOD-%02d".format(deptIndex + 1),
            "ছোট দলের কাজ ভাগ, blocker শনাক্ত ও Head-কে রিপোর্ট।",
            listOf("Task assignment", "Progress tracking", "Blocker escalation", "Review"))
    }
    val specialists = (1..400).map { i ->
        val deptIndex = (i - 1) % workforceDepartments.size
        val dept = workforceDepartments[deptIndex]
        WorkforceAgent("SP-%03d".format(i), "$dept Specialist %03d".format(i), "Specialist AI Worker", "Specialist",
            dept, "TL-%03d".format((i - 1) % 75 + 1),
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
    val coreAgents = RudrajaAgentOrganization.roles.map { role ->
        WorkforceAgent(
            role.agentId, role.displayName, role.displayName, "Core Agent",
            role.department, "CEO Orchestrator", role.mission,
            listOf("Specialist model reasoning", "Bounded task execution", "Evidence-based reporting"),
            status = "Provider connection required · Text-only runtime"
        )
    }
    managers + heads + leads + specialists + coreAgents
}

@OptIn(ExperimentalMaterial3Api::class)
internal data class WorkforceTaskRow(val id:Long,val title:String,val agentId:String,val status:String,val notes:String)
internal class WorkforceTaskStore(context:android.content.Context):SQLiteOpenHelper(context,"rudraja_workforce.db",null,1){
 override fun onCreate(db:SQLiteDatabase){db.execSQL("CREATE TABLE tasks(id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT NOT NULL,agent_id TEXT NOT NULL,status TEXT NOT NULL DEFAULT 'Queued',notes TEXT,created_at TEXT DEFAULT CURRENT_TIMESTAMP)");db.execSQL("CREATE TABLE reports(id INTEGER PRIMARY KEY AUTOINCREMENT,task_id INTEGER NOT NULL,agent_id TEXT NOT NULL,summary TEXT NOT NULL,evidence TEXT,created_at TEXT DEFAULT CURRENT_TIMESTAMP,FOREIGN KEY(task_id) REFERENCES tasks(id))")}
 override fun onUpgrade(db:SQLiteDatabase,oldVersion:Int,newVersion:Int){}
 override fun onOpen(db:SQLiteDatabase){super.onOpen(db);db.execSQL("CREATE TABLE IF NOT EXISTS task_events(id INTEGER PRIMARY KEY AUTOINCREMENT,task_id INTEGER NOT NULL,agent_id TEXT NOT NULL,event_type TEXT NOT NULL,details TEXT NOT NULL,created_at TEXT DEFAULT CURRENT_TIMESTAMP,FOREIGN KEY(task_id) REFERENCES tasks(id))");db.execSQL("CREATE TABLE IF NOT EXISTS task_links(parent_task_id INTEGER NOT NULL,child_task_id INTEGER NOT NULL UNIQUE,created_at TEXT DEFAULT CURRENT_TIMESTAMP,PRIMARY KEY(parent_task_id,child_task_id))");db.execSQL("CREATE TABLE IF NOT EXISTS model_usage(id INTEGER PRIMARY KEY AUTOINCREMENT,task_id INTEGER NOT NULL,agent_id TEXT NOT NULL,provider_id TEXT NOT NULL,model_id TEXT NOT NULL,prompt_tokens INTEGER,completion_tokens INTEGER,created_at TEXT DEFAULT CURRENT_TIMESTAMP)")}
 fun addTask(title:String,agent:String,notes:String):Long{ return writableDatabase.insertOrThrow("tasks",null,ContentValues().apply{put("title",title);put("agent_id",agent);put("notes",notes)}) }
 fun addCoreTeamTasks(title:String,instruction:String):List<Pair<Long,String>> {
  val created=mutableListOf<Pair<Long,String>>()
  val db=writableDatabase
  db.beginTransaction()
  try {
   RudrajaAgentOrganization.roles.forEach { role ->
    val taskId=db.insertOrThrow("tasks",null,ContentValues().apply {
     put("title","[$title] ${role.displayName}")
     put("agent_id",role.agentId)
     put("status","Queued")
     put("notes","CORE TEAM ASSIGNMENT\nMission: ${role.mission}\nOwner instruction: $instruction\nRequired response: concrete work breakdown, exact files/components to change, verification steps, evidence required, blockers. Do not claim code changes or tests unless actually performed.")
    })
    db.insertOrThrow("task_events",null,ContentValues().apply {
     put("task_id",taskId);put("agent_id","OWNER");put("event_type","OWNER_ASSIGNED_CORE_TEAM")
     put("details","Owner assigned this work to the eight-agent RUDRAJA core team; provider execution and tool permissions are checked at runtime.")
    })
    created.add(taskId to role.agentId)
   }
   db.setTransactionSuccessful()
  } finally { db.endTransaction() }
  return created
 }
 fun retryBlockedTask(id:Long):Boolean {
  val db=writableDatabase
  db.beginTransaction()
  try {
   val changed=db.update("tasks",ContentValues().apply{put("status","Queued")},"id=? AND status='Blocked'",arrayOf(id.toString()))
   if(changed==1) db.insertOrThrow("task_events",null,ContentValues().apply{
    put("task_id",id);put("agent_id","OWNER");put("event_type","OWNER_RETRY_APPROVED");put("details","Owner explicitly retried a blocked task.")
   })
   db.setTransactionSuccessful()
   return changed==1
  } finally { db.endTransaction() }
 }
 fun acceptReviewedTask(id:Long):Boolean {
  val db=writableDatabase
  db.beginTransaction()
  try {
   val changed=db.update("tasks",ContentValues().apply{put("status","Completed")},
    "id=? AND status='Awaiting Review' AND EXISTS (SELECT 1 FROM reports WHERE reports.task_id=tasks.id)",arrayOf(id.toString()))
   if(changed==1) db.insertOrThrow("task_events",null,ContentValues().apply{
    put("task_id",id);put("agent_id","OWNER");put("event_type","OWNER_ACCEPTED_VERIFIED_RESULT");put("details","Owner accepted the saved model result after review.")
   })
   db.setTransactionSuccessful()
   return changed==1
  } finally { db.endTransaction() }
 }
 fun latestReport(id:Long):Pair<String,String>? =
  readableDatabase.rawQuery("SELECT summary,COALESCE(evidence,'') FROM reports WHERE task_id=? ORDER BY id DESC LIMIT 1",arrayOf(id.toString())).use {
   if(it.moveToFirst()) it.getString(0) to it.getString(1) else null
  }
 fun tasks():List<WorkforceTaskRow>{val out=mutableListOf<WorkforceTaskRow>();readableDatabase.rawQuery("SELECT id,title,agent_id,status,COALESCE(notes,'') FROM tasks ORDER BY id DESC",null).use{while(it.moveToNext())out.add(WorkforceTaskRow(it.getLong(0),it.getString(1),it.getString(2),it.getString(3),it.getString(4)))};return out}
 fun addReport(taskId:Long,agent:String,summary:String,evidence:String){writableDatabase.insertOrThrow("reports",null,ContentValues().apply{put("task_id",taskId);put("agent_id",agent);put("summary",summary);put("evidence",evidence)})}
 fun recordEvent(taskId:Long,agentId:String,eventType:String,details:String){writableDatabase.insertOrThrow("task_events",null,ContentValues().apply{put("task_id",taskId);put("agent_id",agentId);put("event_type",eventType);put("details",details)})}
 fun setStatus(taskId:Long,status:String,error:String=""){writableDatabase.update("tasks",ContentValues().apply{put("status",status);if(error.isNotBlank())put("notes",error)},"id=?",arrayOf(taskId.toString()))}
 fun recordUsage(taskId:Long,agentId:String,provider:String,model:String,prompt:Int?,completion:Int?){
  writableDatabase.insertOrThrow("model_usage",null,ContentValues().apply{
   put("task_id",taskId);put("agent_id",agentId);put("provider_id",provider);put("model_id",model)
   if(prompt!=null)put("prompt_tokens",prompt);if(completion!=null)put("completion_tokens",completion)
  })
  recordEvent(taskId,agentId,"MODEL_USAGE","Provider-reported prompt_tokens=$prompt, completion_tokens=$completion.")
 }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun WorkforceTaskBoard(){
 val context=androidx.compose.ui.platform.LocalContext.current
 val store=remember{WorkforceTaskStore(context)}
 var refresh by remember{mutableIntStateOf(0)}
 var title by remember{mutableStateOf("")};var instruction by remember{mutableStateOf("")}
 var selectedAgent by remember{mutableStateOf("MGR-01")};var reportTask by remember{mutableStateOf<WorkforceTaskRow?>(null)}
 var reportContent by remember{mutableStateOf<Pair<String,String>?>(null)}
 var workflowRuns by remember{mutableStateOf<List<GitHubWorkflowRun>>(emptyList())}
 var workflowMessage by remember{mutableStateOf("GitHub Actions status not loaded.")}
 var workflowLoading by remember{mutableStateOf(false)}
 var buildDispatchingTask by remember{mutableStateOf<Long?>(null)}
 var buildMessage by remember{mutableStateOf("")}
 var repoReadBusyTask by remember{mutableStateOf<Long?>(null)}
 var repoReadMessage by remember{mutableStateOf("")}
 var repository by remember{mutableStateOf("rudrajaprajwal-max/Arya")}
 var repositoryPath by remember{mutableStateOf("")}
 var repositoryRef by remember{mutableStateOf("feature/arya-life-journey-nexus-v1")}
 val scope=rememberCoroutineScope()
 val tasks=remember(refresh){store.tasks()}
 Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
  Text("TASK ASSIGNMENT & REPORTING",color=Color(0xFF55D6D0),fontWeight=FontWeight.Bold,fontSize=15.sp)
  Text("Manager/HOD/Team Lead task হলে model-এর পরিকল্পনা যাচাই করে immediate reporting layer-এ child task তৈরি হয়। Specialist output ফিরে এলে parent task Owner review-তে যায়। Android/QA/DevOps task-এর জন্য Owner আলাদা করে build dispatch অনুমোদন করতে পারেন; GitHub token ও বাস্তব CI result আবশ্যক।",color=Color(0xFFFFC86B),fontSize=11.sp)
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
  var coreTeamBusy by remember{mutableStateOf(false)}
  var coreTeamMessage by remember{mutableStateOf("")}
  OutlinedButton(
   enabled=!coreTeamBusy && title.isNotBlank() && instruction.isNotBlank(),
   onClick={
    coreTeamBusy=true
    var createdTaskIds=emptyList<Long>()
    try {
     val batchTitle=title.trim()
     val batchInstruction=instruction.trim()
     val assignments=store.addCoreTeamTasks(batchTitle,batchInstruction)
     createdTaskIds=assignments.map { it.first }
     AgentTaskWorker.enqueueAll(context,createdTaskIds)
     title="";instruction=""
     coreTeamMessage="Eight distinct core-agent tasks were saved and submitted together to WorkManager. Provider execution status will be recorded separately."
    } catch(error:Exception) {
     val reason=(error.message?:error::class.java.simpleName).take(400)
     createdTaskIds.forEach { taskId ->
      store.setStatus(taskId,"Blocked","WorkManager batch enqueue failed: $reason")
      store.recordEvent(taskId,"SYSTEM","QUEUE_FAILED",reason)
     }
     coreTeamMessage="Core-team dispatch failed: $reason"
    } finally {
     refresh++
     coreTeamBusy=false
    }
   },
   modifier=Modifier.fillMaxWidth()
  ){Text(if(coreTeamBusy) "ASSIGNING CORE TEAM…" else "ASSIGN TO ALL 8 CORE AGENTS")}
  if(coreTeamMessage.isNotBlank()) Text(coreTeamMessage,color=Color(0xFF55D6D0),fontSize=10.sp)
  Text("Eight separate durable tasks are created and submitted as one WorkManager batch. Real execution requires the encrypted AI provider credential; repository/build/device actions remain separately permission-gated.",color=Color(0xFFFFC86B),fontSize=10.sp)
  OutlinedButton(enabled=!workflowLoading,onClick={
   workflowLoading=true;workflowMessage="Loading public GitHub Actions status…"
   scope.launch {
    try { workflowRuns=GitHubWorkflowStatusAdapter().latestRuns(10);workflowMessage="Read-only GitHub Actions status · public repository" }
    catch(error:Exception){workflowMessage="GitHub status unavailable: "+(error.message?:error::class.java.simpleName)}
    finally { workflowLoading=false }
   }
  },modifier=Modifier.fillMaxWidth()){Text(if(workflowLoading) "CHECKING GITHUB ACTIONS…" else "REFRESH GITHUB BUILD / EMULATOR STATUS")}
  Text(workflowMessage,color=Color(0xFFFFC86B),fontSize=10.sp)
  if(buildMessage.isNotBlank()) Text(buildMessage,color=Color(0xFF55D6D0),fontSize=11.sp)
  Text("OWNER-APPROVED REPOSITORY READ · AGENT ANALYSIS",color=Color(0xFF55D6D0),fontWeight=FontWeight.Bold,fontSize=11.sp)
  OutlinedTextField(repository,{repository=it},modifier=Modifier.fillMaxWidth(),label={Text("GitHub repository · owner/repo")},singleLine=true)
  OutlinedTextField(repositoryPath,{repositoryPath=it},modifier=Modifier.fillMaxWidth(),label={Text("Repository file path")},singleLine=true)
  OutlinedTextField(repositoryRef,{repositoryRef=it},modifier=Modifier.fillMaxWidth(),label={Text("Branch / tag / commit ref")},singleLine=true)
  if(repoReadMessage.isNotBlank()) Text(repoReadMessage,color=Color(0xFF55D6D0),fontSize=11.sp)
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
     Row(horizontalArrangement=Arrangement.spacedBy(6.dp),verticalAlignment=Alignment.CenterVertically){
      if(task.status=="Blocked") OutlinedButton(onClick={
       if(store.retryBlockedTask(task.id)){AgentTaskWorker.enqueue(context,task.id);refresh++}
      }){Text("RETRY TASK")}
      val buildDepartment = workforceAgents.firstOrNull { it.id == task.agentId }?.department
      val buildEligible = (buildDepartment != null && buildDepartment in
       setOf("Android Development","QA Automation","Emulator Testing","DevOps & CI/CD","GitHub Management")) ||
       task.agentId in setOf("android-developer", "qa-engineer")
      val isCoreAgent = RudrajaAgentOrganization.roles.any { it.agentId == task.agentId }
      val repositoryEligible = buildEligible || isCoreAgent
      if(repositoryEligible && task.status!="Completed") OutlinedButton(
       enabled=repoReadBusyTask==null && repository.isNotBlank() && repositoryPath.isNotBlank() && repositoryRef.isNotBlank(),
       onClick={
        repoReadBusyTask=task.id
        repoReadMessage="Owner-approved repository read and agent analysis started for task #${task.id}…"
        scope.launch {
         try {
          val config=AgentProviderConfig(context)
          check(config.hasGitHubToken()) { "Save a GitHub Actions token in AI Provider Setup first." }
          check(config.isConfigured()) { "Save and test an AI model provider in AI Provider Setup first." }
          val training=AgentTrainingCatalog.find(task.agentId)
          val coreRole=RudrajaAgentOrganization.roles.firstOrNull { it.agentId==task.agentId }
          check(training!=null || coreRole!=null) { "No approved agent profile exists for this task." }
          val profile=AgentRuntimeProfile(
           agentId=task.agentId,
           roleName=training?.tier?.plus(" · ")?.plus(task.agentId) ?: coreRole!!.displayName,
           department=training?.department ?: coreRole!!.department,
           systemInstructions=training?.operatingInstructions ?: coreRole!!.systemInstructions,
           toolGrants=emptyList(),
           providerId="openai-compatible",
           modelId=config.modelId(),
           state=AgentRuntimeState.READY
          )
          val analysis=withTimeout(65_000) {
           GitHubRepositoryAnalysisService(GitHubRepositoryToolAdapter(config),OpenAiCompatibleGateway(config)).analyze(
            profile=profile,taskId=task.id.toString(),projectId="RUDRAJA",
            instruction="Analyze the requested GitHub repository file. Explain its purpose, key implementation details, risks and concrete next steps. Do not claim tests were run unless evidence is included.",
            repository=repository.trim(),path=repositoryPath.trim(),ref=repositoryRef.trim()
           )
          }
          val file=analysis.source
          val response=analysis.modelResponse
          store.recordUsage(task.id,task.agentId,"openai-compatible",config.modelId() ?: "unknown",response.promptTokens,response.completionTokens)
          store.addReport(task.id,task.agentId,response.summary,"GitHub read-only source: ${file.repository}/${file.path} @ ${file.branchOrRef}; file SHA ${file.sha}. Model: ${config.modelId()}. Independent verification and Owner acceptance pending.")
          store.setStatus(task.id,"Awaiting Review")
          store.recordEvent(task.id,task.agentId,"GITHUB_FILE_READ","Owner-approved read of ${file.repository}/${file.path} @ ${file.branchOrRef}; SHA ${file.sha}.")
          store.recordEvent(task.id,task.agentId,"AWAITING_REVIEW","Repository file analysis saved for Owner review.")
          repoReadMessage="Agent analysis saved for task #${task.id}. GitHub file SHA: ${file.sha}. Awaiting Owner review."
         } catch(error:Exception) {
          if(error is CancellationException && error !is kotlinx.coroutines.TimeoutCancellationException) throw error
          val message=(error.message?:error::class.java.simpleName).take(500)
          store.setStatus(task.id,"Blocked",message)
          store.addReport(task.id,task.agentId,"Repository analysis blocked: $message","GitHub read or model inference did not complete.")
          store.recordEvent(task.id,task.agentId,"GITHUB_READ_OR_ANALYSIS_FAILED",message)
          repoReadMessage="Repository analysis failed for task #${task.id}: $message"
         } finally { repoReadBusyTask=null;refresh++ }
        }
       }
      ){Text(if(repoReadBusyTask==task.id) "READING…" else "OWNER APPROVE · READ & ANALYZE")}
      if(buildEligible && task.status!="Completed") OutlinedButton(
       enabled=buildDispatchingTask==null,
       onClick={
        buildDispatchingTask=task.id
        buildMessage="Owner-approved build dispatch requested for task #${task.id}…"
        scope.launch {
         try {
          val config=AgentProviderConfig(context)
          check(config.hasGitHubToken()) { "Save a GitHub Actions token in AI Provider Setup first." }
          check(config.isConfigured()) { "Save and test an AI model provider in AI Provider Setup first." }
          val role=RudrajaAgentOrganization.roles.firstOrNull { it.agentId==task.agentId }
              ?: error("No registered core agent role is available for this build action.")
          val profile=AgentRuntimeProfile(
           agentId=role.agentId, roleName=role.displayName, department=role.department,
           systemInstructions=role.systemInstructions, toolGrants=role.toolGrants,
           providerId="openai-compatible", modelId=config.modelId(), state=AgentRuntimeState.READY
          )
          val result=AgentToolExecutor(
           GitHubRepositoryToolAdapter(config), GitHubActionsBuildToolAdapter(config)
          ).execute(profile, AgentToolRequest.DispatchBuild(
           repository="rudrajaprajwal-max/Arya", workflowFile="build-apk.yml",
           branch="feature/arya-life-journey-nexus-v1"
          ), ownerApproved=true)
          val accepted=(result as? AgentToolResult.BuildDispatched)?.receipt?.accepted == true
          check(accepted) { "GitHub did not accept the workflow dispatch." }
          store.recordEvent(task.id,"OWNER","OWNER_APPROVED_BUILD_DISPATCH","GitHub Actions accepted the allowlisted Android build workflow dispatch.")
          buildMessage="GitHub accepted the build request for task #${task.id}. This is dispatch acceptance, not a successful build; check the run result below."
          workflowRuns=GitHubWorkflowStatusAdapter().latestRuns(10)
         } catch(error:Exception) {
          store.recordEvent(task.id,"OWNER","BUILD_DISPATCH_FAILED",(error.message?:error::class.java.simpleName).take(500))
          buildMessage="Build dispatch failed: "+(error.message?:error::class.java.simpleName)
         } finally { buildDispatchingTask=null; refresh++ }
        }
       }
      ){Text(if(buildDispatchingTask==task.id) "DISPATCHING…" else "OWNER APPROVE · BUILD")}
      if(task.status=="Awaiting Review" || task.status=="Completed" || task.status=="Blocked")
       TextButton(onClick={reportContent=store.latestReport(task.id);reportTask=task}){Text("VIEW REPORT",fontSize=10.sp,color=Color(0xFF55D6D0))}
     }
    }
   }
  }
  reportTask?.let{task->
   val content=reportContent
   AlertDialog(onDismissRequest={reportTask=null},
    title={Text("Agent report · #"+task.id)},
    text={Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
     Text("Task status: "+task.status,color=Color(0xFF55D6D0),fontWeight=FontWeight.Bold)
     if(content==null) Text("No model report has been recorded for this task.",color=Color(0xFFFFC86B))
     else {
      Text("RESULT",color=Color(0xFF55D6D0),fontWeight=FontWeight.Bold)
      Text(content.first,color=Color.White)
      Text("EVIDENCE / VERIFICATION",color=Color(0xFF55D6D0),fontWeight=FontWeight.Bold)
      Text(content.second.ifBlank{"Independent verification is pending."},color=Color.White)
     }
    }},
    confirmButton={
     if(task.status=="Awaiting Review" && content!=null) TextButton(onClick={
      if(store.acceptReviewedTask(task.id)) refresh++
      reportTask=null
     }){Text("ACCEPT AFTER REVIEW")}
     else TextButton(onClick={reportTask=null}){Text("CLOSE")}
    },
    dismissButton={TextButton(onClick={reportTask=null}){Text("CANCEL")}}
   )
  }
 }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AIWorkforcePage() {
    var query by remember { mutableStateOf("") }
    var tier by remember { mutableStateOf("All") }
    var department by remember { mutableStateOf("All") }
    var selected by remember { mutableStateOf<WorkforceAgent?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val providerConfigured = remember { AgentProviderConfig(context).isConfigured() }
    val agents = remember(providerConfigured) {
        workforceAgents.map { agent ->
            if (agent.tier != "Core Agent") agent
            else agent.copy(status = if (providerConfigured)
                "Credential saved · role execution awaits a successful task"
            else "Configuration required · not active")
        }
    }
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
            WorkforceMetric(agents.size.toString(), "Role profiles", Modifier.weight(1f))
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
            listOf("All", "Manager", "Department Head", "Team Lead", "Specialist", "Core Agent").forEach { value ->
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
