package com.rudraja.arya

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import android.os.Bundle
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay
import android.util.Base64
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec
import java.io.ByteArrayOutputStream
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.font.FontWeight

class MainActivity : ComponentActivity() { override fun onCreate(savedInstanceState: Bundle?) { super.onCreate(savedInstanceState); setContent { SplashGate { ConsentGate { PinGate { AryaRecordsApp() } } } } } }

@Composable private fun SplashGate(content: @Composable () -> Unit) {
 var ready by remember { mutableStateOf(false) }
 LaunchedEffect(Unit) { delay(850); ready = true }
 if (ready) content() else {
  MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFFE9C47A),background=Color(0xFF0B1220),surface=Color(0xFF111D30))) {
   Surface(Modifier.fillMaxSize(),color=Color(0xFF0B1220)) {
    Box(Modifier.fillMaxSize(),contentAlignment=androidx.compose.ui.Alignment.Center) {
     Column(horizontalAlignment=androidx.compose.ui.Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(12.dp)) {
      Image(painter=painterResource(id=R.drawable.rudraja_logo),contentDescription="RUDRAJA brand mark; exact saved original asset pending integration",modifier=Modifier.width(120.dp).height(180.dp),contentScale=ContentScale.Fit)
      Text("YOUR JOURNEY WITHIN",color=Color(0xFFE9C47A),fontSize=10.sp,fontWeight=FontWeight.SemiBold,letterSpacing=2.sp)
      CircularProgressIndicator(color=Color(0xFFE9C47A),strokeWidth=2.dp,modifier=Modifier.size(22.dp))
     }
    }
   }
  }
 }
}

@Composable private fun ConsentGate(content: @Composable () -> Unit) {
 val context = androidx.compose.ui.platform.LocalContext.current
 var accepted by remember {
  mutableStateOf(context.getSharedPreferences("rudraja_privacy", Context.MODE_PRIVATE).getBoolean("privacy_notice_v1", false))
 }
 if (accepted) {
  content()
 } else {
  MaterialTheme(colorScheme = darkColorScheme(primary=Color(0xFFFFC86B),background=Color(0xFF050B18),surface=Color(0xFF101C31))) {
   Surface(Modifier.fillMaxSize(), color=Color(0xFF050B18)) {
    Box(Modifier.fillMaxSize(), contentAlignment=androidx.compose.ui.Alignment.Center) {
     Card(
      modifier=Modifier.widthIn(max=820.dp).fillMaxWidth().padding(horizontal=20.dp, vertical=16.dp),
      shape=MaterialTheme.shapes.extraLarge,
      colors=CardDefaults.cardColors(containerColor=Color(0xFF101C31)),
      border=androidx.compose.foundation.BorderStroke(1.dp,Color(0xFF29415B))
     ) {
      Column(
       Modifier.fillMaxWidth().padding(24.dp).verticalScroll(rememberScrollState()),
       verticalArrangement=Arrangement.spacedBy(12.dp)
      ) {
       Text("RUDRAJA · PRIVACY & CONSENT", color=Color(0xFFFFC86B), fontSize=22.sp, fontWeight=FontWeight.Bold, letterSpacing=0.5.sp)
       Text("তোমার তথ্যের নিয়ন্ত্রণ তোমার হাতে", color=Color.White, fontSize=18.sp, fontWeight=FontWeight.SemiBold)
       Text("এই সংস্করণে তথ্য ডিভাইসের local SQLite database-এ রাখা হয়। Live database এখনও SQLCipher দিয়ে encrypted নয়। Encrypted backup আলাদা ফাইলে তৈরি হয়; সেটি live database encryption-এর বিকল্প নয়।", color=Color(0xFFB9CBE0), fontSize=14.sp, lineHeight=21.sp)
       Text("বাস্তব medical, mental-health, payment বা অন্য highly sensitive client information এখনই সংরক্ষণ কোরো না। Client-এর অনুমতি ছাড়া ব্যক্তিগত তথ্য, ছবি বা নথি যোগ কোরো না। AI-তে পাঠানো তথ্য backend ও configured AI provider-এর কাছে প্রক্রিয়াকরণের জন্য যেতে পারে।", color=Color(0xFFFFC86B), fontSize=14.sp, lineHeight=21.sp)
       Text("এই acknowledgement কোনো আইনগত consent form বা পূর্ণ production security ব্যবস্থা নয়। Sensitive-data controls, database encryption এবং external service deployment যাচাই না হওয়া পর্যন্ত demo/test data ব্যবহার করো।", color=Color(0xFFB9CBE0), fontSize=13.sp, lineHeight=20.sp)
       var checked by remember { mutableStateOf(false) }
       Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
        Checkbox(checked=checked,onCheckedChange={checked=it})
        Text("আমি এই সীমাবদ্ধতা বুঝেছি এবং আপাতত শুধু test/demo data ব্যবহার করব।", color=Color.White, fontSize=13.sp)
       }
       Button(onClick={
        context.getSharedPreferences("rudraja_privacy", Context.MODE_PRIVATE).edit().putBoolean("privacy_notice_v1",true).apply()
        accepted=true
       }, enabled=checked, modifier=Modifier.fillMaxWidth()) { Text("CONTINUE") }
      }
     }
    }
   }
  }
 }
}

internal class RecordsDb(private val appContext: Context): SQLiteOpenHelper(appContext,"arya_records.db",null,9) {
 fun restoreEncryptedBackup(bytes: ByteArray, passphrase: String) {
  require(passphrase.isNotEmpty()) { "Backup passphrase is required." }
  val magic="RUDRAJA-BACKUP-1".toByteArray(Charsets.US_ASCII)
  require(bytes.size>magic.size+28 && bytes.copyOfRange(0,magic.size).contentEquals(magic)) { "Not a RUDRAJA encrypted backup." }
  val salt=bytes.copyOfRange(magic.size,magic.size+16)
  val iv=bytes.copyOfRange(magic.size+16,magic.size+28)
  val encrypted=bytes.copyOfRange(magic.size+28,bytes.size)
  val spec=PBEKeySpec(passphrase.toCharArray(),salt,210000,256)
  val key=try { SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded } finally { spec.clearPassword() }
  val plain=try {
   val cipher=Cipher.getInstance("AES/GCM/NoPadding")
   cipher.init(Cipher.DECRYPT_MODE,SecretKeySpec(key,"AES"),GCMParameterSpec(128,iv))
   cipher.doFinal(encrypted)
  } finally { key.fill(0) }
  val target=appContext.getDatabasePath("arya_records.db")
  target.parentFile?.mkdirs()
  val staging=java.io.File(target.parentFile,".rudraja-restore-${System.nanoTime()}.db")
  val previous=java.io.File(target.parentFile,".rudraja-previous-${System.nanoTime()}.db")
  try {
   staging.writeBytes(plain)
   plain.fill(0)
   val check=SQLiteDatabase.openDatabase(staging.absolutePath,null,SQLiteDatabase.OPEN_READWRITE)
   try {
    val integrity=check.rawQuery("PRAGMA integrity_check",null).use { if(it.moveToFirst()) it.getString(0) else "failed" }
    require(integrity=="ok") { "Backup database integrity check failed." }
    val version=check.rawQuery("PRAGMA user_version",null).use { it.moveToFirst();it.getInt(0) }
    require(version in 1..9) { "Unsupported backup schema version: $version" }
    val required=listOf("clients","appointments","loans","transactions","journey_sessions","birth_profiles")
    required.forEach { table -> check.rawQuery("SELECT name FROM sqlite_master WHERE type='table' AND name=?",arrayOf(table)).use { require(it.moveToFirst()) { "Backup is missing required table: $table" } } }
    check.execSQL("CREATE INDEX IF NOT EXISTS idx_appointments_date ON appointments(date,time)")
    check.execSQL("CREATE INDEX IF NOT EXISTS idx_transactions_kind_date ON transactions(kind,date)")
    check.execSQL("CREATE INDEX IF NOT EXISTS idx_journey_sessions_client_date ON journey_sessions(client,date)")
    check.execSQL("CREATE INDEX IF NOT EXISTS idx_birth_profiles_name_dob ON birth_profiles(name,dob)")
    check.version=9
    check.execSQL("PRAGMA wal_checkpoint(TRUNCATE)")
   } finally { check.close() }
   java.io.FileOutputStream(staging,true).use { it.fd.sync() }
   close()
   if(target.exists()) require(target.renameTo(previous)) { "Could not preserve the current database before restore." }
   if(!staging.renameTo(target)) {
    if(previous.exists()) previous.renameTo(target)
    throw IllegalStateException("Could not atomically install the validated backup.")
   }
   java.io.File(target.absolutePath+"-wal").delete()
   java.io.File(target.absolutePath+"-shm").delete()
   previous.delete()
  } finally {
   plain.fill(0)
   staging.delete()
   if(previous.exists() && !target.exists()) previous.renameTo(target)
  }
 }
 override fun onConfigure(db:SQLiteDatabase) {
  super.onConfigure(db)
  db.setForeignKeyConstraintsEnabled(true)
 }

 override fun onCreate(db:SQLiteDatabase) {
  db.execSQL("CREATE TABLE clients(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,phone TEXT,birth_date TEXT,birth_time TEXT,birth_place TEXT,first_seen TEXT,notes TEXT)")
  db.execSQL("CREATE TABLE appointments(id INTEGER PRIMARY KEY AUTOINCREMENT,client TEXT,date TEXT,time TEXT,fee REAL,remedies TEXT,next_date TEXT,next_time TEXT,notes TEXT)")
  db.execSQL("CREATE TABLE loans(id INTEGER PRIMARY KEY AUTOINCREMENT,person TEXT,principal REAL,profit REAL,due_date TEXT,paid REAL,notes TEXT)")
  db.execSQL("CREATE TABLE transactions(id INTEGER PRIMARY KEY AUTOINCREMENT,kind TEXT,category TEXT,amount REAL,date TEXT,notes TEXT)")
  db.execSQL("CREATE TABLE journey_sessions(id INTEGER PRIMARY KEY AUTOINCREMENT,client TEXT NOT NULL,journey_id TEXT,category TEXT NOT NULL,service TEXT NOT NULL,practitioner TEXT,date TEXT,time TEXT,timezone TEXT,duration_minutes INTEGER,mode TEXT,fee REAL,status TEXT,booking_ack INTEGER,objective TEXT,created_at TEXT DEFAULT CURRENT_TIMESTAMP)")
  db.execSQL("CREATE TABLE birth_profiles(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,dob TEXT NOT NULL,birth_time TEXT NOT NULL,place TEXT NOT NULL,country TEXT NOT NULL,timezone TEXT NOT NULL,latitude TEXT,longitude TEXT,time_accuracy TEXT NOT NULL,created_at TEXT DEFAULT CURRENT_TIMESTAMP)")
  db.execSQL("CREATE TABLE healing_notes(id INTEGER PRIMARY KEY AUTOINCREMENT,client TEXT NOT NULL,session_date TEXT,focus TEXT NOT NULL,goal TEXT,consent INTEGER NOT NULL DEFAULT 0,notes TEXT,created_at TEXT DEFAULT CURRENT_TIMESTAMP)")
  db.execSQL("CREATE TABLE future_scenarios(id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT NOT NULL,monthly_revenue REAL NOT NULL,monthly_expenses REAL NOT NULL,monthly_growth REAL NOT NULL,months INTEGER NOT NULL,created_at TEXT DEFAULT CURRENT_TIMESTAMP)")
  db.execSQL("CREATE TABLE knowledge_entries(id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT NOT NULL,category TEXT NOT NULL,body TEXT NOT NULL,source TEXT,reviewed INTEGER NOT NULL DEFAULT 0,created_at TEXT DEFAULT CURRENT_TIMESTAMP)")
  db.execSQL("CREATE TABLE leads(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,phone TEXT,source TEXT,status TEXT NOT NULL DEFAULT 'New',notes TEXT,created_at TEXT DEFAULT CURRENT_TIMESTAMP)")
  db.execSQL("CREATE TABLE reports(id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT NOT NULL,client TEXT,language TEXT NOT NULL,report_type TEXT NOT NULL,body TEXT NOT NULL,created_at TEXT DEFAULT CURRENT_TIMESTAMP)")
 }
 override fun onUpgrade(db:SQLiteDatabase,o:Int,n:Int) {
  if(o<2) db.execSQL("CREATE TABLE IF NOT EXISTS journey_sessions(id INTEGER PRIMARY KEY AUTOINCREMENT,client TEXT NOT NULL,journey_id TEXT,category TEXT NOT NULL,service TEXT NOT NULL,practitioner TEXT,date TEXT,time TEXT,timezone TEXT,duration_minutes INTEGER,mode TEXT,fee REAL,status TEXT,booking_ack INTEGER,objective TEXT,created_at TEXT DEFAULT CURRENT_TIMESTAMP)")
  if(o<3) db.execSQL("CREATE TABLE IF NOT EXISTS birth_profiles(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,dob TEXT NOT NULL,birth_time TEXT NOT NULL,place TEXT NOT NULL,country TEXT NOT NULL,timezone TEXT NOT NULL,latitude TEXT,longitude TEXT,time_accuracy TEXT NOT NULL,created_at TEXT DEFAULT CURRENT_TIMESTAMP)")
  if(o<4) db.execSQL("CREATE TABLE IF NOT EXISTS healing_notes(id INTEGER PRIMARY KEY AUTOINCREMENT,client TEXT NOT NULL,session_date TEXT,focus TEXT NOT NULL,goal TEXT,consent INTEGER NOT NULL DEFAULT 0,notes TEXT,created_at TEXT DEFAULT CURRENT_TIMESTAMP)")
  if(o<5) db.execSQL("CREATE TABLE IF NOT EXISTS future_scenarios(id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT NOT NULL,monthly_revenue REAL NOT NULL,monthly_expenses REAL NOT NULL,monthly_growth REAL NOT NULL,months INTEGER NOT NULL,created_at TEXT DEFAULT CURRENT_TIMESTAMP)")
  if(o<6) db.execSQL("CREATE TABLE IF NOT EXISTS knowledge_entries(id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT NOT NULL,category TEXT NOT NULL,body TEXT NOT NULL,source TEXT,reviewed INTEGER NOT NULL DEFAULT 0,created_at TEXT DEFAULT CURRENT_TIMESTAMP)")
  if(o<7) db.execSQL("CREATE TABLE IF NOT EXISTS leads(id INTEGER PRIMARY KEY AUTOINCREMENT,name TEXT NOT NULL,phone TEXT,source TEXT,status TEXT NOT NULL DEFAULT 'New',notes TEXT,created_at TEXT DEFAULT CURRENT_TIMESTAMP)")
  if(o<8) db.execSQL("CREATE TABLE IF NOT EXISTS reports(id INTEGER PRIMARY KEY AUTOINCREMENT,title TEXT NOT NULL,client TEXT,language TEXT NOT NULL,report_type TEXT NOT NULL,body TEXT NOT NULL,created_at TEXT DEFAULT CURRENT_TIMESTAMP)")
  if(o<9) {
   db.execSQL("CREATE INDEX IF NOT EXISTS idx_appointments_date ON appointments(date,time)")
   db.execSQL("CREATE INDEX IF NOT EXISTS idx_transactions_kind_date ON transactions(kind,date)")
   db.execSQL("CREATE INDEX IF NOT EXISTS idx_journey_sessions_client_date ON journey_sessions(client,date)")
   db.execSQL("CREATE INDEX IF NOT EXISTS idx_birth_profiles_name_dob ON birth_profiles(name,dob)")
  }
 }
 fun add(table:String,v:ContentValues)=writableDatabase.insert(table,null,v)
 fun savedReports():List<List<String>> { val c=readableDatabase.rawQuery("SELECT id,title,client,language,report_type,body,created_at FROM reports ORDER BY id DESC",null);val out=mutableListOf<List<String>>();c.use{while(it.moveToNext())out.add((0 until it.columnCount).map{n->it.getString(n)?: ""})};return out }
 fun deleteReport(id:Long)=writableDatabase.delete("reports","id=?",arrayOf(id.toString()))
 fun rows(table:String):List<List<String>> { val c=readableDatabase.rawQuery("SELECT * FROM $table ORDER BY id DESC",null);val a=mutableListOf<List<String>>();c.use { while(it.moveToNext()) a.add((1 until it.columnCount).map { i->it.getString(i)?:"" }) };return a }
 fun leadRowsWithIds():List<Pair<Long,List<String>>> { val c=readableDatabase.rawQuery("SELECT id,name,phone,source,status,notes FROM leads ORDER BY id DESC",null);val out=mutableListOf<Pair<Long,List<String>>>();c.use { while(it.moveToNext()) out.add(it.getLong(0) to (1 until it.columnCount).map { i->it.getString(i)?:"" }) };return out }
 fun updateLeadStatus(id:Long,status:String)=writableDatabase.update("leads",ContentValues().apply{put("status",status)},"id=?",arrayOf(id.toString()))
 fun birthProfilesWithIds():List<Pair<Long,List<String>>> { val c=readableDatabase.rawQuery("SELECT id,name,dob,birth_time,place,country,timezone,latitude,longitude,time_accuracy FROM birth_profiles ORDER BY id DESC",null);val out=mutableListOf<Pair<Long,List<String>>>();c.use { while(it.moveToNext()) out.add(it.getLong(0) to (1 until it.columnCount).map { i->it.getString(i)?:"" }) };return out }
 fun sum(kind:String):Double {val c=readableDatabase.rawQuery("SELECT COALESCE(SUM(amount),0) FROM transactions WHERE kind=?",arrayOf(kind));c.use{it.moveToFirst();return it.getDouble(0)}}
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable private fun AryaRecordsApp() {
 val ctx=androidx.compose.ui.platform.LocalContext.current
 val db=remember{RecordsDb(ctx)}
 var tab by remember{mutableStateOf("Command Centre")}
 var refresh by remember{mutableIntStateOf(0)}
 var reportChartJson by remember{mutableStateOf("")}
 val nav=listOf("Command Centre","AI Provider Setup","AI Workforce","AI Command Core","Multi-Agent Council","Practice Desk","Client Intelligence","Leads","Astrology","Reports","Journey Nexus","Appointments","Session Studio","Finance","Simulation","Analytics","Automation Centre","Vault","Security Centre")
 val isWide=androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp>=840
 val drawerState=rememberDrawerState(initialValue=DrawerValue.Closed)
 val scope=rememberCoroutineScope()
 MaterialTheme(colorScheme=darkColorScheme(primary=Color(0xFFE9C47A),secondary=Color(0xFF55D6D0),background=Color(0xFF0B1220),surface=Color(0xFF111D30))) {
  ModalNavigationDrawer(
   drawerState=drawerState,
   gesturesEnabled=!isWide,
   drawerContent={
    if(!isWide) ModalDrawerSheet(drawerContainerColor=Color(0xFF0B1220),drawerContentColor=Color.White) {
     Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
      Text("✧ RUDRAJA",color=Color(0xFFE9C47A),fontSize=22.sp,fontWeight=FontWeight.ExtraBold)
      Text("SPIRITUAL HEALING MIRACLES",color=Color(0xFF8EA9C8),fontSize=9.sp,letterSpacing=1.6.sp)
      Divider(color=Color(0xFF29415B))
      nav.forEach { item ->
       NavigationDrawerItem(
        label={Text(item,fontSize=13.sp)},
        selected=tab==item,
        onClick={tab=item;scope.launch{drawerState.close()}},
        colors=NavigationDrawerItemDefaults.colors(
         selectedContainerColor=Color(0xFF19334A),
         selectedTextColor=Color(0xFFE9C47A),
         unselectedTextColor=Color(0xFFB4C4D8)
        )
       )
      }
     }
    }
   }
  ) {
   Scaffold(containerColor=Color(0xFF0B1220),topBar={
    TopAppBar(
     navigationIcon={
      if(!isWide) TextButton(onClick={scope.launch{drawerState.open()}}) { Text("☰",color=Color(0xFFE9C47A),fontSize=22.sp) }
     },
     title={Row(verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){
      Image(painter=painterResource(id=R.drawable.rudraja_logo),contentDescription="RUDRAJA brand mark; exact saved original asset pending integration",modifier=Modifier.width(32.dp).height(48.dp),contentScale=ContentScale.Fit)
      Column {
       Text("RUDRAJA",color=Color(0xFFE9C47A),fontWeight=FontWeight.ExtraBold,fontSize=22.sp)
       Text("SPIRITUAL HEALING MIRACLES",color=Color(0xFF8EA9C8),fontSize=9.sp,letterSpacing=1.8.sp)
      }
     }},
     colors=TopAppBarDefaults.topAppBarColors(containerColor=Color(0xFF0D192A))
    )
   }) { p ->
    BoxWithConstraints(Modifier.fillMaxSize().padding(p)) {
     val wide=maxWidth>=840.dp
     Row(Modifier.fillMaxSize()) {
      if(wide) Column(Modifier.width(224.dp).fillMaxHeight().padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
       Text("WORKSPACE",Modifier.padding(start=10.dp,bottom=5.dp),color=Color(0xFF55D6D0),fontSize=9.sp,letterSpacing=1.8.sp,fontWeight=FontWeight.Bold)
       nav.forEachIndexed { i,n -> NavigationRailItemLike(n,i,tab==n){tab=n} }
      }
      Column(Modifier.weight(1f).fillMaxHeight().padding(horizontal=if(wide) 16.dp else 12.dp, vertical=10.dp)) {
       when(tab) {
        "Command Centre" -> CosmicCommandCentre(db,refresh,{tab="AI Command Core"},{tab="Client Intelligence"},{tab="Multi-Agent Council"},{tab="Astrology"},{tab="Simulation"},{tab="Session Studio"})
        "AI" , "AI Command Core" -> ChatPage()
        "Multi-Agent Council" -> MultiAgentCouncilPage({tab="Astrology"},{tab="Session Studio"},{tab="Finance"},{tab="Security Centre"})
        "AI Workforce" -> AIWorkforcePage()
        "AI Provider Setup" -> AgentProviderSetupPage()
        "Practice Desk" -> PracticeDesk()
        "Client Intelligence" -> ClientPage(db){refresh++}
        "Leads" -> LeadsWorkspace(db){refresh++}
        "Astrology" -> AstrologyBirthProfiles(db,{refresh++}){reportChartJson=it;tab="Reports"}
        "Reports" -> ReportExportPage(reportChartJson,db,{refresh++})
        "Journey Nexus" -> LifeJourneyDesk(db){refresh++}
        "Appointments" -> AppointmentPage(db){refresh++}
        "Session Studio" -> HealingMatrixPage(db){refresh++}
        "Finance" -> FinancePage(db){refresh++}
        "Simulation" -> FutureSimulatorPage(db){refresh++}
        "Analytics" -> AnalyticsWorkspace(db)
        "Automation Centre" -> AutomationWorkspace()
        "Vault" -> SecurityBackupCentre(db)
        else -> SecurityBackupCentre(db)
       }
      }
     }
    }
   }
  }
 }
}
@Composable private fun NavigationRailItemLike(name:String,index:Int,selected:Boolean,onClick:()->Unit) {
 val glyph=listOf("◈","◎","✧","◇","↗","∞","⌘","⬡").getOrElse(index){"•"}
 Surface(onClick=onClick,shape=MaterialTheme.shapes.large,color=if(selected)Color(0xFF19334A) else Color.Transparent,border=if(selected)androidx.compose.foundation.BorderStroke(1.dp,Color(0xFFFFC86B)) else null) {
  Row(Modifier.fillMaxWidth().padding(horizontal=12.dp,vertical=13.dp),horizontalArrangement=Arrangement.spacedBy(10.dp),verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
   Text(glyph,color=if(selected)Color(0xFFFFC86B) else Color(0xFF63DDF4),fontSize=20.sp)
   Text(name,color=if(selected)Color.White else Color(0xFFB4C4D8),fontSize=12.sp,fontWeight=if(selected)FontWeight.Bold else FontWeight.Normal)
  }
 }
}
@Composable internal fun CosmicPanel(title:String,subtitle:String="",content:@Composable ColumnScope.()->Unit) {
 Card(Modifier.fillMaxWidth(),shape=MaterialTheme.shapes.extraLarge,colors=CardDefaults.cardColors(containerColor=Color(0xFF101D32)),border=androidx.compose.foundation.BorderStroke(1.dp,Color(0xFF244A68))) {
  Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
   Text(title,color=Color(0xFFFFC86B),fontSize=15.sp,fontWeight=FontWeight.Bold)
   if(subtitle.isNotBlank()) Text(subtitle,color=Color(0xFF9CB1C9),fontSize=11.sp)
   content()
  }
 }
}
@Composable private fun CosmicCommandCentre(db:RecordsDb,r:Int,onAI:()->Unit,onClients:()->Unit,onCouncil:()->Unit,onAstrology:()->Unit,onSimulation:()->Unit,onSessions:()->Unit) {
 val clients=remember(r){db.rows("clients")}
 val sessions=remember(r){db.rows("appointments")}
 val leads=remember(r){db.rows("leads")}
 val income=remember(r){db.sum("INCOME")}
 val expense=remember(r){db.sum("EXPENSE")}
 val outstanding=remember(r){db.rows("loans").sumOf{row->((row.getOrNull(1)?.toDoubleOrNull()?:0.0)+(row.getOrNull(2)?.toDoubleOrNull()?:0.0)-(row.getOrNull(4)?.toDoubleOrNull()?:0.0)).coerceAtLeast(0.0)}}
 val wide=androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp>=760
 val pulse=rememberInfiniteTransition(label="cosmic-core")
 val glow by pulse.animateFloat(initialValue=.72f,targetValue=1f,animationSpec=infiniteRepeatable(tween(1800,easing=androidx.compose.animation.core.FastOutSlowInEasing),RepeatMode.Reverse),label="core-glow")
 Column(Modifier.fillMaxSize().background(Color(0xFF030814)).verticalScroll(rememberScrollState()).padding(bottom=20.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
  Row(Modifier.fillMaxWidth().padding(top=4.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
   Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
    Text("R U D R A J A  /  INTELLIGENCE ECOSYSTEM",color=Color(0xFF70E7F5),fontSize=9.sp,letterSpacing=1.7.sp,fontWeight=FontWeight.Bold)
    Text("COSMIC COMMAND CENTRE",color=Color.White,fontSize=if(wide)24.sp else 19.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=1.sp)
   }
   Surface(shape=androidx.compose.foundation.shape.RoundedCornerShape(30.dp),color=Color(0xFF0A2436),border=androidx.compose.foundation.BorderStroke(1.dp,Color(0xFF287D91))) {
    Text("LOCAL SYSTEM",Modifier.padding(horizontal=10.dp,vertical=7.dp),color=Color(0xFF70E7D5),fontSize=8.sp,fontWeight=FontWeight.Bold)
   }
  }
  BoxWithConstraints(Modifier.fillMaxWidth().height(if(wide)390.dp else 330.dp)) {
   val w=maxWidth
   Canvas(Modifier.fillMaxSize()) {
    val cx=size.width*.5f
    val cy=size.height*.46f
    drawRect(androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color(0xFF102C4B),Color(0xFF07152A),Color(0xFF030814))))
    for(i in 0..12){
     val x=size.width*i/12f
     drawLine(Color(0x2237BDEB),Offset(cx+(x-cx)*.12f,cy+size.height*.02f),Offset(x,size.height),strokeWidth=1.dp.toPx())
    }
    for(i in 0..7){
     val t=i/7f
     val y=cy+size.height*.05f+t*t*size.height*.48f
     drawLine(Color(0x2237BDEB),Offset(0f,y),Offset(size.width,y),strokeWidth=1.dp.toPx())
    }
    drawOval(Color(0x5542D8F4),topLeft=Offset(cx-size.width*.39f,cy+size.height*.16f),size=androidx.compose.ui.geometry.Size(size.width*.78f,size.height*.14f),style=androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
    drawOval(Color(0x6689CFFF),topLeft=Offset(cx-size.width*.29f,cy+size.height*.18f),size=androidx.compose.ui.geometry.Size(size.width*.58f,size.height*.09f),style=androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
    val radius=size.minDimension*.19f
    drawCircle(Color(0x2247DFFF),radius*1.75f,Offset(cx,cy),style=androidx.compose.ui.graphics.drawscope.Fill)
    drawCircle(Color(0x6634D9FF),radius*1.2f,Offset(cx,cy),style=androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
    drawCircle(Color(0xAAE5C47B),radius*.94f,Offset(cx,cy),style=androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
    drawCircle(androidx.compose.ui.graphics.Brush.radialGradient(listOf(Color(0xFFB5F8FF),Color(0xFF2489D6),Color(0xFF241B70)),Offset(cx-radius*.25f,cy-radius*.3f),radius*1.1f),radius*.82f,Offset(cx,cy))
    drawCircle(Color(0xFFB9F6FF),radius*.16f,Offset(cx-radius*.2f,cy-radius*.2f))
    for(i in 0..5){
     val angle=Math.toRadians((i*60.0)-90.0)
     val orbit=radius*1.48f
     val px=cx+ kotlin.math.cos(angle).toFloat()*orbit
     val py=cy+ kotlin.math.sin(angle).toFloat()*orbit
     drawLine(Color(0x775DEBFF),Offset(cx,cy),Offset(px,py),strokeWidth=1.dp.toPx())
     drawCircle(Color(0xFF6FE8FF),if(i%2==0)4.dp.toPx() else 3.dp.toPx(),Offset(px,py))
    }
    drawOval(Color(0x99E9C47A),topLeft=Offset(cx-radius*1.65f,cy-radius*.58f),size=androidx.compose.ui.geometry.Size(radius*3.3f,radius*1.16f),style=androidx.compose.ui.graphics.drawscope.Stroke(1.2.dp.toPx()))
   }
   Column(Modifier.align(Alignment.TopCenter).padding(top=14.dp),horizontalAlignment=Alignment.CenterHorizontally) {
    Text("THE RUDRAJA CORE",color=Color(0xFFE9C47A),fontSize=9.sp,letterSpacing=2.sp,fontWeight=FontWeight.Bold)
    Text("Intelligence · Healing · Evolution",color=Color(0xFFA7C7E3),fontSize=9.sp)
   }
   Column(Modifier.align(Alignment.BottomCenter).padding(bottom=12.dp),horizontalAlignment=Alignment.CenterHorizontally) {
    Text("ONE ECOSYSTEM  /  MANY DOMAINS",color=Color(0xFF7EEBFF),fontSize=8.sp,letterSpacing=1.4.sp,fontWeight=FontWeight.Bold)
    Text("Your command space",color=Color.White,fontSize=12.sp,fontWeight=FontWeight.SemiBold)
   }
   Image(painter=painterResource(id=R.drawable.rudraja_logo),contentDescription="RUDRAJA brand mark; exact saved original asset pending integration",modifier=Modifier.align(Alignment.TopEnd).padding(top=10.dp,end=4.dp).width(if(wide)72.dp else 64.dp).height(if(wide)108.dp else 96.dp),contentScale=ContentScale.Fit)
  }
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
   listOf(Triple("CLIENTS",clients.size.toString(),Color(0xFF67E4F5)),Triple("LEADS",leads.size.toString(),Color(0xFFB99BFF)),Triple("SESSIONS",sessions.size.toString(),Color(0xFFE9C47A))).forEach { m ->
    Surface(Modifier.weight(1f),shape=androidx.compose.foundation.shape.RoundedCornerShape(13.dp),color=Color(0xFF0A1B30),border=androidx.compose.foundation.BorderStroke(1.dp,m.third.copy(alpha=.45f))) {
     Column(Modifier.padding(vertical=10.dp,horizontal=7.dp),verticalArrangement=Arrangement.spacedBy(3.dp)) { Text(m.first,color=Color(0xFF91AFCB),fontSize=8.sp,letterSpacing=.7.sp);Text(m.second,color=m.third,fontSize=20.sp,fontWeight=FontWeight.Bold) }
    }
   }
  }
  Column(verticalArrangement=Arrangement.spacedBy(8.dp)) {
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
    Text("INTELLIGENCE DOMAINS",color=Color(0xFFE9C47A),fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.5.sp)
    Text("SELECT A PORTAL  ↗",color=Color(0xFF6DDDF0),fontSize=8.sp,letterSpacing=1.sp)
   }
   val modules=listOf(
    Triple("01","AI COMMAND CORE","AI Command Core"),
    Triple("02","HUMAN JOURNEY MAP","Client Intelligence"),
    Triple("03","MULTI-AGENT COUNCIL","Multi-Agent Council"),
    Triple("04","ASTRO INTELLIGENCE","Astrology"),
    Triple("05","FUTURE SIMULATOR","Simulation"),
    Triple("06","HEALING MATRIX","Session Studio")
   )
   modules.chunked(if(wide)3 else 2).forEach { group ->
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
     group.forEach { item ->
      val accent=when(item.first){"01"->Color(0xFF54D8F5);"02"->Color(0xFFB98CFF);"03"->Color(0xFFE9C47A);"04"->Color(0xFF67E4C1);"05"->Color(0xFF76A8FF);else->Color(0xFFFFA66E)}
      Surface(onClick={when(item.third){"AI Command Core"->onAI();"Client Intelligence"->onClients();"Multi-Agent Council"->onCouncil();"Astrology"->onAstrology();"Simulation"->onSimulation();"Session Studio"->onSessions()}},modifier=Modifier.weight(1f).height(if(wide)112.dp else 100.dp),shape=androidx.compose.foundation.shape.RoundedCornerShape(topStart=22.dp,bottomEnd=22.dp,topEnd=7.dp,bottomStart=7.dp),color=Color(0xFF09192D),border=androidx.compose.foundation.BorderStroke(1.dp,accent.copy(alpha=.72f))) {
       Box(Modifier.fillMaxSize().background(androidx.compose.ui.graphics.Brush.linearGradient(listOf(accent.copy(alpha=.18f),Color(0xFF0A1428),Color(0xFF102A42))))) {
        Canvas(Modifier.fillMaxSize()) { val p=Path().apply{moveTo(size.width*.58f,0f);lineTo(size.width,0f);lineTo(size.width,size.height*.55f)};drawPath(p,accent.copy(alpha=.4f),style=androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx())) }
        Column(Modifier.fillMaxSize().padding(11.dp),verticalArrangement=Arrangement.SpaceBetween) {
         Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) { Text(item.first,color=accent,fontSize=9.sp,fontWeight=FontWeight.Bold);Text("◈",color=accent,fontSize=18.sp) }
         Column(verticalArrangement=Arrangement.spacedBy(3.dp)) { Text(item.second,color=Color.White,fontSize=if(wide)10.sp else 9.sp,fontWeight=FontWeight.Bold,letterSpacing=.5.sp);Text("ENTER PORTAL  ↗",color=accent,fontSize=7.sp,letterSpacing=.8.sp) }
        }
       }
      }
     }
     repeat((if(wide)3 else 2)-group.size){Spacer(Modifier.weight(1f))}
    }
   }
  }
  Surface(Modifier.fillMaxWidth(),shape=androidx.compose.foundation.shape.RoundedCornerShape(18.dp),color=Color(0xFF08182B),border=androidx.compose.foundation.BorderStroke(1.dp,Color(0xFF35506B))) {
   Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
    Text("WEALTH & OPERATIONS SIGNAL",color=Color(0xFFE9C47A),fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.2.sp)
    Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
     Column { Text("INCOME",color=Color(0xFF8CAAC4),fontSize=8.sp);Text("₹%.0f".format(income),color=Color(0xFF6BE3C0),fontSize=14.sp,fontWeight=FontWeight.Bold) }
     Column { Text("EXPENSE",color=Color(0xFF8CAAC4),fontSize=8.sp);Text("₹%.0f".format(expense),color=Color(0xFFFF9A9E),fontSize=14.sp,fontWeight=FontWeight.Bold) }
     Column { Text("LOAN BALANCE",color=Color(0xFF8CAAC4),fontSize=8.sp);Text("₹%.0f".format(outstanding),color=Color(0xFFE9C47A),fontSize=14.sp,fontWeight=FontWeight.Bold) }
    }
    Text("Figures are calculated from records saved locally on this device.",color=Color(0xFF819BB5),fontSize=9.sp)
   }
  }
  Surface(Modifier.fillMaxWidth(),shape=androidx.compose.foundation.shape.RoundedCornerShape(14.dp),color=Color(0xFF10182A),border=androidx.compose.foundation.BorderStroke(1.dp,Color(0xFF493D63))) {
   Text("SECURITY SHIELD  ·  Development build. Live database encryption and independent security verification are pending. Use test data only.",Modifier.padding(12.dp),color=Color(0xFFE9C47A),fontSize=9.sp,lineHeight=14.sp)
  }
 }
}
@Composable private fun SecurityBackupCentre(db: RecordsDb) {
 val ctx=androidx.compose.ui.platform.LocalContext.current
 var passphrase by remember { mutableStateOf("") }
 var status by remember { mutableStateOf("No backup created yet.") }
 var busy by remember { mutableStateOf(false) }
 var showSecurityDetails by remember { mutableStateOf(false) }
 val scope=rememberCoroutineScope()
 val restorePicker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
  if(uri==null){status="Restore cancelled.";busy=false}
  else {
   scope.launch {
    try {
     val result=withContext(Dispatchers.IO) {
      require(passphrase.length>=12) { "Enter the backup passphrase first." }
      val bytes=ctx.contentResolver.openInputStream(uri)?.use{it.readBytes()} ?: error("Cannot read selected backup.")
      db.restoreEncryptedBackup(bytes,passphrase)
      "Backup decrypted, integrity-checked and restored. Reopen the app to refresh all screens."
     }
     status=result;passphrase=""
    } catch(e:Exception){status="Restore failed: "+(e.message?: "Wrong passphrase or invalid backup.")}
    finally{busy=false}
   }
  }
 }
 val picker=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
  if(uri==null){status="Backup cancelled.";busy=false}
  else {
   scope.launch {
    try {
     val message=withContext(Dispatchers.IO) {
      db.writableDatabase.rawQuery("PRAGMA wal_checkpoint(FULL)",null).use { }
      val dbFile=ctx.getDatabasePath("arya_records.db")
      require(dbFile.exists()) { "Local database file not found." }
      val salt=ByteArray(16).also{SecureRandom().nextBytes(it)}
      val iv=ByteArray(12).also{SecureRandom().nextBytes(it)}
      val spec=PBEKeySpec(passphrase.toCharArray(),salt,210000,256)
      val key=SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
      spec.clearPassword()
      val cipher=Cipher.getInstance("AES/GCM/NoPadding")
      cipher.init(Cipher.ENCRYPT_MODE,SecretKeySpec(key,"AES"),GCMParameterSpec(128,iv))
      val encrypted=cipher.doFinal(dbFile.readBytes())
      val output=ByteArrayOutputStream()
      output.write("RUDRAJA-BACKUP-1".toByteArray(Charsets.US_ASCII))
      output.write(salt);output.write(iv);output.write(encrypted)
      ctx.contentResolver.openOutputStream(uri)?.use{it.write(output.toByteArray())} ?: error("Cannot open selected destination.")
      "Encrypted backup created. Keep the passphrase safe; it cannot be recovered."
     }
     status=message;passphrase=""
    } catch(e:Exception){status="Backup failed: "+(e.message?: "Unknown error")}
    finally{busy=false}
   }
  }
 }
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)) {
  if(showSecurityDetails) {
   OutlinedButton(onClick={showSecurityDetails=false}){Text("← BACK TO SECURITY CENTRE")}
   Heading("SECURITY SETTINGS","Development build · PIN deferred until final release")
   CosmicPanel("DEVICE DATA PROTECTION") {
    Text("App login PIN: Temporarily disabled for design approval. Six-digit PIN and foreground re-lock are scheduled for final release.",color=Color(0xFFFFC86B),fontSize=12.sp)
    Text("Live database encryption: PENDING (SQLCipher migration and verification required).",color=Color.White,fontSize=12.sp)
    Text("Encrypted export: AES-256-GCM backup available.",color=Color(0xFF65DDF1),fontSize=12.sp)
   }
   CosmicPanel("RESTORE & RECOVERY POLICY") {
    Text("Restore replaces the current local database. Always create a backup before restore. Keep the passphrase offline and safe.",color=Color.White,fontSize=12.sp)
    Text("Production security review, backup/restore device matrix and data migration tests remain PENDING.",color=Color(0xFFFFC86B),fontSize=11.sp)
   }
   CosmicPanel("PRIVACY GUIDANCE") { Text("Do not store real medical, psychology or highly sensitive client data in this development build. No cloud provisioning is required for this local-first stage.",color=Color.White,fontSize=12.sp) }
   return@Column
  }
  Heading("SECURITY COMMAND CENTRE","Local privacy · Encrypted export")
  OutlinedButton(onClick={showSecurityDetails=true},modifier=Modifier.fillMaxWidth()){Text("OPEN SECURITY SETTINGS & POLICY  ↗")}
  CosmicPanel("ENCRYPTED DATABASE BACKUP","AES-256-GCM · PBKDF2-HMAC-SHA256 · 210,000 iterations") {
   Text("এটি বর্তমান SQLite database-এর encrypted export তৈরি করবে। Backup খুলতে একই passphrase লাগবে। Passphrase হারালে backup উদ্ধার করা যাবে না।",color=Color(0xFFB9CBE0),fontSize=11.sp)
   OutlinedTextField(passphrase,{passphrase=it},modifier=Modifier.fillMaxWidth(),label={Text("Backup passphrase (minimum 12 characters)")},singleLine=true)
   Button(enabled=passphrase.length>=12&&!busy,onClick={busy=true;picker.launch("RUDRAJA-encrypted-backup.rjb")},modifier=Modifier.fillMaxWidth()){Text(if(busy)"PREPARING…" else "CREATE ENCRYPTED BACKUP")}
   Text(status,color=if(status.startsWith("Backup failed"))MaterialTheme.colorScheme.error else Color(0xFF65DDF1),fontSize=11.sp)
  }
  CosmicPanel("RESTORE ENCRYPTED BACKUP","Choose a .rjb file created by RUDRAJA") {
   Text("Restore replaces the current local database. Create a fresh backup first. A wrong passphrase or invalid database will be rejected before replacement.",color=Color(0xFFFFC86B),fontSize=11.sp)
   Button(enabled=passphrase.length>=12&&!busy,onClick={busy=true;restorePicker.launch(arrayOf("application/octet-stream"))},modifier=Modifier.fillMaxWidth()){Text(if(busy)"RESTORING…" else "SELECT & RESTORE ENCRYPTED BACKUP")}
  }
  CosmicPanel("SECURITY STATUS","Important limitations") {
   Text("• Export and restore files use AES-256-GCM with a passphrase-derived key; restore validates SQLite integrity and required tables before replacement.",color=Color(0xFF65DDF1),fontSize=11.sp)
   Text("• The live SQLite database on this device is not yet SQLCipher-encrypted.",color=Color(0xFFFFC86B),fontSize=11.sp)
   Text("• Do not store real medical, psychology or highly sensitive client data until database encryption, restore testing and consent controls are complete.",color=Color(0xFFB9CBE0),fontSize=11.sp)
  }
 }
}

@Composable private fun MetricTile(label:String,value:String,tint:Color,modifier:Modifier=Modifier) {
 Card(modifier,shape=MaterialTheme.shapes.large,colors=CardDefaults.cardColors(containerColor=Color(0xFF14243A)),border=androidx.compose.foundation.BorderStroke(1.dp,Color(0xFF29415B))) {
  Column(Modifier.padding(12.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
   Text(label.uppercase(),color=Color(0xFF9BAFC7),fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
   Text(value,color=tint,fontSize=20.sp,fontWeight=FontWeight.Bold)
  }
 }
}
@Composable private fun QuickModule(glyph:String,title:String,caption:String,onClick:()->Unit,modifier:Modifier=Modifier) {
 Surface(onClick=onClick,modifier=modifier,shape=MaterialTheme.shapes.large,color=Color(0xFF172B43),border=androidx.compose.foundation.BorderStroke(1.dp,Color(0xFF315773))) {
  Column(Modifier.padding(9.dp),horizontalAlignment=androidx.compose.ui.Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(4.dp)) { Text(glyph,color=Color(0xFF65DDF1),fontSize=23.sp);Text(title,color=Color.White,fontSize=10.sp,fontWeight=FontWeight.Bold);Text(caption,color=Color(0xFF9DB4CC),fontSize=9.sp) }
 }
}
@Composable private fun CosmicModulePage(title:String,subtitle:String,description:String,items:List<String>) {
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)) {
  Text(title,color=Color(0xFFFFC86B),fontSize=25.sp,fontWeight=FontWeight.Bold)
  Text(subtitle,color=Color.White,fontSize=15.sp)
  CosmicPanel("MODULE OVERVIEW",description) { items.forEach{Text("✧  $it",color=Color(0xFFB9CBE0),fontSize=13.sp)} }
  CosmicPanel("CONTROL PRINCIPLE","No autonomous external action") { Text("এই মডিউলটি এখন UI ও workflow foundation পর্যায়ে; connected service, production data এবং অনুমোদিত automation পরে ধাপে ধাপে যোগ হবে।",color=Color(0xFFB9CBE0),fontSize=12.sp) }
 }
}
@Composable private fun Heading(t:String,s:String=""){
 Column(verticalArrangement=Arrangement.spacedBy(5.dp)) {
  Text(t,color=Color(0xFFE9C47A),fontSize=23.sp,fontWeight=FontWeight.Bold)
  if(s.isNotBlank()) Text(s,color=Color(0xFF9BAFC7),fontSize=12.sp,lineHeight=18.sp)
 }
}
@Composable private fun F(label:String,v:String,change:(String)->Unit){
 OutlinedTextField(v,change,Modifier.fillMaxWidth(),label={Text(label)},singleLine=true,shape=MaterialTheme.shapes.large)
}
@Composable private fun BoxCard(content:@Composable ColumnScope.()->Unit){
 Card(Modifier.fillMaxWidth(),shape=MaterialTheme.shapes.extraLarge,colors=CardDefaults.cardColors(containerColor=Color(0xFF111D30)),border=androidx.compose.foundation.BorderStroke(1.dp,Color(0xFF29415B))){
  Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(9.dp),content=content)
 }
}
@Composable private fun Overview(db:RecordsDb,r:Int,onClients:()->Unit,onAppointments:()->Unit,onFinance:()->Unit){
 val clients=remember(r){db.rows("clients")}
 val ap=remember(r){db.rows("appointments")}
 val loans=remember(r){db.rows("loans")}
 val inc=remember(r){db.sum("INCOME")}
 val exp=remember(r){db.sum("EXPENSE")}
 val outstanding=remember(r){loans.sumOf { row -> ((row.getOrNull(1)?.toDoubleOrNull()?:0.0)+(row.getOrNull(2)?.toDoubleOrNull()?:0.0)-(row.getOrNull(4)?.toDoubleOrNull()?:0.0)).coerceAtLeast(0.0) }}
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)){
  Heading("নমস্কার! RUDRAJA প্রস্তুত","তোমার কাজ ও Rudraja business এক জায়গায়")
  Text("আজকের সংক্ষিপ্ত চিত্র",color=Color.LightGray,fontSize=13.sp)
  BoxCard{Text("Clients",color=Color.LightGray,fontSize=12.sp);Text("${clients.size}",color=Color(0xFFE5C98E),fontSize=25.sp,fontWeight=FontWeight.Bold)}
  BoxCard{Text("Appointments",color=Color.LightGray,fontSize=12.sp);Text("${ap.size}",color=Color(0xFFE5C98E),fontSize=25.sp,fontWeight=FontWeight.Bold)}
  BoxCard{
   Text("Cash flow",color=Color(0xFFE5C98E),fontWeight=FontWeight.Bold)
   Text("Income  ₹%.2f".format(inc),color=Color(0xFF83CFC0))
   Text("Expense ₹%.2f".format(exp),color=Color(0xFFFFB4A9))
   HorizontalDivider(color=Color(0xFF40516A))
   Text("Net balance  ₹%.2f".format(inc-exp),fontSize=20.sp,fontWeight=FontWeight.Bold,color=Color.White)
  }
  BoxCard{
   Text("Loan overview",color=Color(0xFFE5C98E),fontWeight=FontWeight.Bold)
   Text("Registered loans: ${loans.size}")
   Text("Outstanding entered balance: ₹%.2f".format(outstanding),fontSize=18.sp,color=Color(0xFFFFD18B))
   Text("এটি তোমার দেওয়া principal, profit ও paid amount থেকে হিসাব করা আনুমানিক বকেয়া।",fontSize=11.sp,color=Color.LightGray)
  }
  BoxCard{
   Text("Quick actions",color=Color(0xFFE5C98E),fontWeight=FontWeight.Bold)
   Button(onClick=onClients,modifier=Modifier.fillMaxWidth()){Text("＋ Add / view client")}
   OutlinedButton(onClick=onAppointments,modifier=Modifier.fillMaxWidth()){Text("＋ Add / view appointment")}
   OutlinedButton(onClick=onFinance,modifier=Modifier.fillMaxWidth()){Text("Open finance manager")}
  }
  BoxCard{
   Text("Privacy & data",color=Color(0xFFE5C98E),fontWeight=FontWeight.Bold)
   Text("এই সংস্করণে তথ্য app-এর private SQLite storage-এ থাকে। Database encryption ও encrypted backup এখনও যোগ করা হয়নি। বাস্তব ক্লায়েন্টের সংবেদনশীল তথ্য আপাতত সংরক্ষণ কোরো না।",fontSize=12.sp,color=Color.LightGray)
  }
 }
}
@Composable private fun ClientPage(db:RecordsDb,changed:()->Unit){
 var name by remember{mutableStateOf("")}
 var phone by remember{mutableStateOf("")}
 var dob by remember{mutableStateOf("")}
 var birthTime by remember{mutableStateOf("")}
 var place by remember{mutableStateOf("")}
 var seen by remember{mutableStateOf("")}
 var notes by remember{mutableStateOf("")}
 var expandedClient by remember{mutableStateOf("")}
 var searchClient by remember{mutableStateOf("")}
 var selectedClient by remember{mutableStateOf<List<String>?>(null)}
 var openedReport by remember{mutableStateOf<List<String>?>(null)}
 val rows=remember{mutableStateListOf<List<String>>().apply{addAll(db.rows("clients"))}}
 val reports=remember{mutableStateListOf<List<String>>().apply{addAll(db.savedReports())}}
 Column{
  if(selectedClient!=null){ ClientProfileDetail(selectedClient!!,db){selectedClient=null}; return@Column }
  Heading("Client Database","জন্মতথ্য, ক্লায়েন্টের ইতিহাস ও সংরক্ষিত রিপোর্ট")
  OutlinedTextField(searchClient,{searchClient=it},modifier=Modifier.fillMaxWidth(),singleLine=true,label={Text("Search client name, phone or birth place")})
  Text("${rows.count { row -> row.joinToString(" ").contains(searchClient,true) }} / ${rows.size} clients",color=Color(0xFF55D6D0),fontSize=11.sp)
  LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)){
   item{
    BoxCard{
     F("Client name *",name){name=it}
     F("Phone",phone){phone=it}
     F("Birth date (YYYY-MM-DD)",dob){dob=it}
     F("Birth time (HH:MM)",birthTime){birthTime=it}
     F("Birth place",place){place=it}
     F("First seen date",seen){seen=it}
     F("Notes",notes){notes=it}
     Button(onClick={
      if(name.isNotBlank()){
       db.add("clients",ContentValues().apply{put("name",name);put("phone",phone);put("birth_date",dob);put("birth_time",birthTime);put("birth_place",place);put("first_seen",seen);put("notes",notes)})
       name="";phone="";dob="";birthTime="";place="";seen="";notes=""
       rows.clear();rows.addAll(db.rows("clients"));changed()
      }
     },Modifier.fillMaxWidth()){Text("Save client")}
    }
   }
   items(rows.filter { it.joinToString(" ").contains(searchClient,true) }){x->
    val clientName=x.getOrElse(0){""}
    val clientReports=reports.filter{it.getOrElse(2){""}.trim().equals(clientName.trim(),ignoreCase=true)}
    BoxCard{
     Text(clientName,fontWeight=FontWeight.Bold,color=Color(0xFFE9C47A))
     Button(onClick={selectedClient=x},modifier=Modifier.fillMaxWidth()){Text("OPEN CLIENT PROFILE  ↗")}
     Text("Phone: ${x.getOrElse(1){""}} · DOB: ${x.getOrElse(2){""}} ${x.getOrElse(3){""}}")
     Text("Birth place: ${x.getOrElse(4){""}} · First seen: ${x.getOrElse(5){""}}")
     Text(x.getOrElse(6){""})
     OutlinedButton(onClick={expandedClient=if(expandedClient==clientName) "" else clientName},modifier=Modifier.fillMaxWidth()){
      Text(if(expandedClient==clientName) "Hide saved reports" else "Saved reports (${clientReports.size})")
     }
     if(expandedClient==clientName){
      if(clientReports.isEmpty()) Text("এই ক্লায়েন্টের নামে এখনও কোনো রিপোর্ট সংরক্ষিত নেই। Reports পেজে রিপোর্ট সংরক্ষণের সময় একই client name ব্যবহার করো।",color=Color(0xFF9CB1C9),fontSize=11.sp)
      clientReports.forEach{report->
       Surface(color=Color(0xFF172B43),shape=MaterialTheme.shapes.large,modifier=Modifier.fillMaxWidth()){
        Column(Modifier.padding(10.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
         Text(report.getOrElse(1){""},color=Color.White,fontWeight=FontWeight.SemiBold)
         Text("${report.getOrElse(4){""}} · ${report.getOrElse(3){""}} · ${report.getOrElse(6){""}}",color=Color(0xFF9CB1C9),fontSize=10.sp)
         TextButton(onClick={openedReport=report}){Text("Open report")}
        }
       }
      }
     }
    }
   }
  }
 }
 openedReport?.let{report->
  AlertDialog(
   onDismissRequest={openedReport=null},
   title={Text(report.getOrElse(1){""})},
   text={Column(Modifier.heightIn(max=420.dp).verticalScroll(rememberScrollState())){Text(report.getOrElse(5){""},color=Color.White,fontSize=12.sp)}},
   confirmButton={TextButton(onClick={openedReport=null}){Text("Close")}}
  )
 }
}
@Composable private fun ClientProfileDetail(row:List<String>,db:RecordsDb,onBack:()->Unit) {
 val name=row.getOrElse(0){""}
 val appointments=db.rows("appointments").filter{it.getOrElse(1){""}.equals(name,true)}
 val journey=db.rows("journey_sessions").filter{it.getOrElse(0){""}.equals(name,true)}
 val notes=db.rows("healing_notes").filter{it.getOrElse(0){""}.equals(name,true)}
 val reports=db.savedReports().filter{it.getOrElse(2){""}.equals(name,true)}
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)) {
  OutlinedButton(onClick=onBack){Text("← BACK TO CLIENT DATABASE")}
  Text("CLIENT DOSSIER",color=Color(0xFF55D6D0),fontSize=10.sp,letterSpacing=2.sp,fontWeight=FontWeight.Bold)
  Text(name,color=Color.White,fontSize=27.sp,fontWeight=FontWeight.ExtraBold)
  Text("Unified client record · Local device",color=Color(0xFF9CB1C9),fontSize=11.sp)
  CosmicPanel("IDENTITY & BIRTH DETAILS") {
   Text("Phone: "+row.getOrElse(1){""},color=Color.White)
   Text("Birth: "+row.getOrElse(2){""}+" "+row.getOrElse(3){""},color=Color.White)
   Text("Place: "+row.getOrElse(4){""},color=Color.White)
   Text("First seen: "+row.getOrElse(5){""},color=Color(0xFF9CB1C9))
   Text(row.getOrElse(6){""},color=Color(0xFF9CB1C9))
  }
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(7.dp)) {
   MetricTile("Appointments",appointments.size.toString(),Color(0xFF55D6D0),Modifier.weight(1f))
   MetricTile("Reports",reports.size.toString(),Color(0xFFE9C47A),Modifier.weight(1f))
  }
  CosmicPanel("APPOINTMENT HISTORY") {
   if(appointments.isEmpty()) Text("No appointment records.",color=Color(0xFF9CB1C9))
   appointments.forEach { Text("• "+it.getOrElse(2){""}+" "+it.getOrElse(3){""}+" · ₹"+it.getOrElse(4){""},color=Color.White) }
  }
  CosmicPanel("JOURNEY & SESSION RECORDS") {
   if(journey.isEmpty()&&notes.isEmpty()) Text("No journey or session records linked by client name.",color=Color(0xFF9CB1C9))
   journey.forEach { Text("Journey · "+it.joinToString(" · "),color=Color.White,fontSize=11.sp) }
   notes.forEach { Text("Session · "+it.joinToString(" · "),color=Color.White,fontSize=11.sp) }
  }
  CosmicPanel("SAVED REPORTS") {
   if(reports.isEmpty()) Text("No saved reports for this client.",color=Color(0xFF9CB1C9))
   reports.forEach { Text(it.getOrElse(1){""}+" · "+it.getOrElse(4){""},color=Color.White) }
  }
  Text("Records are matched by client name in this build. A stable client-ID migration is still required for production-grade linking.",color=Color(0xFFFFC86B),fontSize=10.sp)
 }
}
@Composable private fun AppointmentPage(db:RecordsDb,changed:()->Unit){var client by remember{mutableStateOf("")};var date by remember{mutableStateOf("")};var time by remember{mutableStateOf("")};var fee by remember{mutableStateOf("")};var remedy by remember{mutableStateOf("")};var nextDate by remember{mutableStateOf("")};var nextTime by remember{mutableStateOf("")};var notes by remember{mutableStateOf("")};val rows=remember{mutableStateListOf<List<String>>().apply{addAll(db.rows("appointments"))}};Column{Heading("Appointments","Visit · Fee · Remedies · Follow-up");LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)){item{BoxCard{F("Client name",client){client=it};F("Appointment date",date){date=it};F("Appointment time",time){time=it};F("Fee ₹",fee){fee=it};F("Remedies / advice given",remedy){remedy=it};F("Next appointment date",nextDate){nextDate=it};F("Next appointment time",nextTime){nextTime=it};F("Notes",notes){notes=it};Button(onClick={if(client.isNotBlank()){db.add("appointments",ContentValues().apply{put("client",client);put("date",date);put("time",time);put("fee",fee.toDoubleOrNull()?:0.0);put("remedies",remedy);put("next_date",nextDate);put("next_time",nextTime);put("notes",notes)});client="";date="";time="";fee="";remedy="";nextDate="";nextTime="";notes="";rows.clear();rows.addAll(db.rows("appointments"));changed()}},Modifier.fillMaxWidth()){Text("Save appointment")}}};items(rows){x->BoxCard{Text(x.getOrElse(1){""},fontWeight=FontWeight.Bold);Text("${x.getOrElse(2){""}} ${x.getOrElse(3){""}} · Fee ₹${x.getOrElse(4){""}}");Text("Remedies: ${x.getOrElse(5){""}}");Text("Next: ${x.getOrElse(6){""}} ${x.getOrElse(7){""}}")}}}}}
@Composable private fun FinancePage(db:RecordsDb,changed:()->Unit){var kind by remember{mutableStateOf("INCOME")};var category by remember{mutableStateOf("")};var amount by remember{mutableStateOf("")};var date by remember{mutableStateOf("")};var person by remember{mutableStateOf("")};var principal by remember{mutableStateOf("")};var profit by remember{mutableStateOf("")};var due by remember{mutableStateOf("")};var paid by remember{mutableStateOf("0")};val tx=remember{mutableStateListOf<List<String>>().apply{addAll(db.rows("transactions"))}};val loans=remember{mutableStateListOf<List<String>>().apply{addAll(db.rows("loans"))}};Column{Heading("Finance Manager","Income · Expense · Loan repayment");LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp)){item{BoxCard{Text("Income ₹%.2f  |  Expense ₹%.2f".format(db.sum("INCOME"),db.sum("EXPENSE")),color=Color(0xFF83CFC0));Row{FilterChip(kind=="INCOME",{kind="INCOME"},label={Text("Income")});Spacer(Modifier.width(8.dp));FilterChip(kind=="EXPENSE",{kind="EXPENSE"},label={Text("Expense")})};F("Category",category){category=it};F("Amount ₹",amount){amount=it};F("Date",date){date=it};Button(onClick={val n=amount.toDoubleOrNull();if(n!=null){db.add("transactions",ContentValues().apply{put("kind",kind);put("category",category);put("amount",n);put("date",date)});category="";amount="";date="";tx.clear();tx.addAll(db.rows("transactions"));changed()}},Modifier.fillMaxWidth()){Text("Save income / expense")}}};item{BoxCard{Text("Loan register",fontWeight=FontWeight.Bold);F("Lender / person",person){person=it};F("Principal ₹",principal){principal=it};F("Agreed profit / interest ₹",profit){profit=it};F("Repayment due date",due){due=it};F("Already paid ₹",paid){paid=it};Button(onClick={val n=principal.toDoubleOrNull();if(n!=null&&person.isNotBlank()){db.add("loans",ContentValues().apply{put("person",person);put("principal",n);put("profit",profit.toDoubleOrNull()?:0.0);put("due_date",due);put("paid",paid.toDoubleOrNull()?:0.0)});person="";principal="";profit="";due="";paid="0";loans.clear();loans.addAll(db.rows("loans"));changed()}},Modifier.fillMaxWidth()){Text("Save loan")}}};item{Heading("Loans (${loans.size})")};items(loans){x->BoxCard{val total=(x.getOrNull(1)?.toDoubleOrNull()?:0.0)+(x.getOrNull(2)?.toDoubleOrNull()?:0.0)-(x.getOrNull(4)?.toDoubleOrNull()?:0.0);Text(x.getOrElse(0){""},fontWeight=FontWeight.Bold);Text("Principal ₹${x.getOrElse(1){""}} · Profit ₹${x.getOrElse(2){""}}");Text("Due ${x.getOrElse(3){""}} · Outstanding ₹%.2f".format(total))}};item{Heading("Transactions (${tx.size})")};items(tx){x->BoxCard{Text("${x.getOrElse(0){""}} · ${x.getOrElse(1){""}}",fontWeight=FontWeight.Bold);Text("₹${x.getOrElse(2){""}} · ${x.getOrElse(3){""}}")}}}}}



/** Professional workspace for healer / astrologer consultations. */

private fun postAryaJson(path: String, payload: JSONObject): JSONObject {
 val c = URL("https://arya-3xjh.onrender.com" + path).openConnection() as HttpURLConnection
 try {
  c.requestMethod = "POST"; c.connectTimeout = 20000; c.readTimeout = 90000; c.doOutput = true
  c.setRequestProperty("Content-Type", "application/json; charset=utf-8")
  c.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
  val code = c.responseCode
  val stream = if (code in 200..299) c.inputStream else c.errorStream
  val body = stream.bufferedReader().use { it.readText() }
  if (code !in 200..299) throw IllegalStateException(JSONObject(body).optString("error", "Backend error"))
  return JSONObject(body)
 } finally { c.disconnect() }
}

@Composable
private fun PracticeDesk() {
    var mode by remember { mutableStateOf("KP Astrology") }
    var client by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }
    var birthTime by remember { mutableStateOf("") }
    var birthPlace by remember { mutableStateOf("") }
    var question by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("") }
    var latitude by remember { mutableStateOf("") }
    var longitude by remember { mutableStateOf("") }
    var tzOffset by remember { mutableStateOf("330") }
    var chartResult by remember { mutableStateOf("") }
    var chartBusy by remember { mutableStateOf(false) }
    var chartError by remember { mutableStateOf("") }
    var dashaResult by remember { mutableStateOf("") }
    var analysisResult by remember { mutableStateOf("") }
    var analysisBusy by remember { mutableStateOf(false) }
    var analysisError by remember { mutableStateOf("") }
    var topic by remember { mutableStateOf("career") }
    var transitDate by remember { mutableStateOf("") }
    var transitTime by remember { mutableStateOf("12:00") }
    var referenceMoon by remember { mutableStateOf("") }
    var referenceAsc by remember { mutableStateOf("") }
    var crossCheckResult by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Heading("Professional Practice Desk", "KP Astrology · Vedic Astrology · Pranic Healing")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(mode == "KP Astrology", { mode = "KP Astrology" }, label = { Text("KP Astrology") })
            FilterChip(mode == "Vedic Astrology", { mode = "Vedic Astrology" }, label = { Text("Vedic") })
            FilterChip(mode == "Pranic Healing", { mode = "Pranic Healing" }, label = { Text("Pranic Healing") })
        }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                BoxCard {
                    Text("Consultation intake", color = Color(0xFFE5C98E), fontWeight = FontWeight.Bold)
                    F("Client name / code (optional)", client) { client = it }
                    if (mode != "Pranic Healing") {
                        F("Date of birth (YYYY-MM-DD)", dob) { dob = it }
                        F("Birth time (HH:MM, exact/approx)", birthTime) { birthTime = it }
                        F("Birth place (city, country)", birthPlace) { birthPlace = it }
                        F("Latitude (decimal; Kolkata 22.5726)", latitude) { latitude = it }
                        F("Longitude (decimal; Kolkata 88.3639)", longitude) { longitude = it }
                        F("Timezone offset minutes east of UTC (India 330)", tzOffset) { tzOffset = it }
                        Button(
                            enabled = dob.isNotBlank() && birthTime.isNotBlank() && latitude.toDoubleOrNull() != null && longitude.toDoubleOrNull() != null && !chartBusy,
                            modifier = Modifier.fillMaxWidth(),
                            onClick = {
                                chartBusy = true; chartError = ""; chartResult = ""
                                scope.launch {
                                    try {
                                        chartResult = withContext(Dispatchers.IO) {
                                            val payload = JSONObject()
                                                .put("system", if (mode == "KP Astrology") "KP" else "VEDIC")
                                                .put("date", dob.trim())
                                                .put("time", birthTime.trim())
                                                .put("timezoneOffsetMinutes", tzOffset.toIntOrNull() ?: 330)
                                                .put("latitude", latitude.toDouble())
                                                .put("longitude", longitude.toDouble())
                                                .put("placeLabel", birthPlace)
                                                .put("ayanamsha", if (mode == "KP Astrology") "krishnamurti" else "lahiri")
                                                .put("nodeMode", "mean")
                                                .put("houseSystem", if (mode == "KP Astrology") "placidus" else "whole_sign")
                                            val connection = URL("https://arya-3xjh.onrender.com/astro/birth-chart").openConnection() as HttpURLConnection
                                            try {
                                                connection.requestMethod = "POST"
                                                connection.connectTimeout = 20000
                                                connection.readTimeout = 90000
                                                connection.doOutput = true
                                                connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                                                connection.outputStream.use { it.write(payload.toString().toByteArray(Charsets.UTF_8)) }
                                                val code = connection.responseCode
                                                val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                                                val body = stream.bufferedReader().use { it.readText() }
                                                if (code !in 200..299) throw IllegalStateException(JSONObject(body).optString("error", "Calculation failed ($code)"))
                                                JSONObject(body).toString(2)
                                            } finally { connection.disconnect() }
                                        }
                                    } catch (e: Exception) {
                                        chartError = "Chart calculation failed: ${e.message ?: "Please check birth data."}"
                                    } finally { chartBusy = false }
                                }
                            }
                        ) { Text(if (chartBusy) "Calculating birth chart…" else "Calculate full birth chart") }
                    }

                    if (mode != "Pranic Healing") {
                        Text("Prediction topic", color = Color(0xFFE5C98E), fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            listOf("career", "business", "finance", "marriage", "property").forEach { item ->
                                FilterChip(topic == item, { topic = item }, label = { Text(item, fontSize = 10.sp) })
                            }
                        }
                        F("Transit date (YYYY-MM-DD, optional)", transitDate) { transitDate = it }
                        F("Transit local time (HH:MM)", transitTime) { transitTime = it }
                        F("Reference Moon sidereal longitude", referenceMoon) { referenceMoon = it }
                        F("Reference Ascendant longitude", referenceAsc) { referenceAsc = it }
                        if (mode == "KP Astrology") {
                        Button(enabled = mode == "KP Astrology" && dob.isNotBlank() && birthTime.isNotBlank() && latitude.toDoubleOrNull() != null && longitude.toDoubleOrNull() != null && !analysisBusy,
                            modifier = Modifier.fillMaxWidth(), onClick = {
                                analysisBusy = true; analysisError = ""; analysisResult = ""
                                scope.launch {
                                    try {
                                        val payload = JSONObject()
                                            .put("date", dob.trim()).put("time", birthTime.trim())
                                            .put("timezoneOffsetMinutes", tzOffset.toIntOrNull() ?: 330)
                                            .put("latitude", latitude.toDouble()).put("longitude", longitude.toDouble())
                                            .put("placeLabel", birthPlace).put("topic", topic)
                                            .put("cuspNumber", when(topic) { "marriage" -> 7; "finance" -> 2; "property" -> 4; else -> 10 })
                                            .put("atDateTime", java.time.Instant.now().toString())
                                        if (transitDate.isNotBlank()) payload.put("transitDate", transitDate.trim()).put("transitTime", transitTime.trim())
                                        analysisResult = withContext(Dispatchers.IO) { postAryaJson("/astro/kp/analyze-chart", payload).toString(2) }
                                    } catch (e: Exception) { analysisError = e.message ?: "KP analysis failed." }
                                    finally { analysisBusy = false }
                                }
                            }) { Text(if (analysisBusy) "Preparing Life Promise + timing…" else "Calculate KP Life Promise & timing") }
                        }
                        Button(enabled = chartResult.isNotBlank(), modifier = Modifier.fillMaxWidth(), onClick = {
                            try {
                                val dasha = JSONObject(chartResult).optJSONObject("dasha")
                                if (dasha == null) dashaResult = "Full Vimshottari data is not available in this chart response."
                                else {
                                    val active = dasha.optJSONArray("activeAtBirth") ?: org.json.JSONArray()
                                    val lines = (0 until active.length()).map { i ->
                                        val item = active.getJSONObject(i)
                                        "L" + item.optInt("level") + " " + item.optString("lord") + " " + item.optString("startUtc") + " → " + item.optString("endUtc")
                                    }
                                    val md = dasha.optJSONArray("mahadashas") ?: org.json.JSONArray()
                                    val mdLines = (0 until md.length()).map { i ->
                                        val item = md.getJSONObject(i)
                                        item.optString("lord") + ": " + item.optString("startUtc") + " → " + item.optString("endUtc")
                                    }
                                    dashaResult = "BIRTH MAHADASHA: " + dasha.optString("birthMahadasha") + "\nBalance: " + dasha.optDouble("balanceAtBirthYears") + " years\n\nACTIVE FIVE LEVELS AT BIRTH\n" + lines.joinToString("\n") + "\n\nMAHADASHA TIMELINE\n" + mdLines.joinToString("\n")
                                }
                            } catch (e: Exception) { dashaResult = "Could not read Dasha data: " + (e.message ?: "") }
                        }) { Text("Show full Vimshottari Dasha table") }
                        Button(enabled = chartResult.isNotBlank() && (referenceMoon.toDoubleOrNull() != null || referenceAsc.toDoubleOrNull() != null),
                            modifier = Modifier.fillMaxWidth(), onClick = {
                                try {
                                    val chart = JSONObject(chartResult)
                                    val moon = chart.getJSONObject("planets").getJSONObject("Moon").getDouble("longitude")
                                    val asc = chart.getJSONObject("ascendant").getDouble("longitude")
                                    val moonDelta = referenceMoon.toDoubleOrNull()?.let { kotlin.math.abs(moon - it).let { d -> minOf(d, 360.0 - d) } }
                                    val ascDelta = referenceAsc.toDoubleOrNull()?.let { kotlin.math.abs(asc - it).let { d -> minOf(d, 360.0 - d) } }
                                    crossCheckResult = "RUDRAJA vs reference software\nMoon difference: " + (moonDelta?.let { "%.6f°".format(it) } ?: "not supplied") + "\nAscendant difference: " + (ascDelta?.let { "%.6f°".format(it) } ?: "not supplied") + "\n\nManual comparison only. Match ayanamsha, node mode, time zone and house settings first."
                                } catch (e: Exception) { crossCheckResult = "Cross-check unavailable: " + (e.message ?: "") }
                            }) { Text("Compare with reference chart") }
                    }
                    F("Client's main question", question) { question = it }
                    F("Practitioner notes (avoid sensitive identifiers)", notes) { notes = it }
                    Button(
                        enabled = question.isNotBlank() && !busy,
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val prompt = when (mode) {
                                "KP Astrology" -> "Act as RUDRAJA, a specialist KP (Krishnamurti Paddhati) astrology research assistant. Work with Placidus house cusps, cusp sub-lords, star-lords, significators, ruling planets and Vimshottari dasha/bhukti/antara only when reliable chart data is supplied or calculated. Do not invent cusp degrees, sub-lords, planetary positions, significators or event timings. Clearly list required missing inputs such as accurate birth data, KP ayanamsa, house cusp table, planetary positions with star/sub-lords, and dasha balance. Explain reasoning step by step and separate chart facts from traditional interpretation and uncertainty. Never guarantee predictions.\nClient: $client\nDOB: $dob\nBirth time: $birthTime\nBirth place: $birthPlace\nQuestion: $question\nPractitioner notes: $notes\nPrepare a structured KP consultation and identify missing chart data."
                                "Vedic Astrology" -> "Act as RUDRAJA, a careful Vedic astrology research assistant. Analyse D1, D9, D10, nakshatra, pada, graha placements, yogas, Vimshottari dasha and transits only when reliable chart data is supplied or calculated. Never invent planetary positions, dashas, transits or chart placements. State missing data and uncertainty. Separate chart facts from traditional interpretation; do not guarantee outcomes.\nClient: $client\nDOB: $dob\nBirth time: $birthTime\nBirth place: $birthPlace\nQuestion: $question\nPractitioner notes: $notes\nPrepare a structured Vedic consultation and list missing chart data."
                                else -> "Act as RUDRAJA, an ethical Pranic Healing practice assistant. Support a trained practitioner with consent-led session preparation, client comfort, energetic hygiene as taught within the practitioner's training, grounding, boundaries and aftercare. Do not diagnose or claim to cure illness, promise outcomes, discourage medical care, or recommend stopping treatment. Do not invent protocols or replace the practitioner's certified training.\nClient: $client\nQuestion: $question\nPractitioner notes: $notes\nCreate a safe session outline, consent check, practitioner checklist and gentle aftercare."
                            }
                            busy = true
                            error = ""
                            answer = ""
                            scope.launch {
                                try {
                                    answer = withContext(Dispatchers.IO) {
                                        val connection = URL("https://arya-3xjh.onrender.com/chat").openConnection() as HttpURLConnection
                                        try {
                                            connection.requestMethod = "POST"
                                            connection.connectTimeout = 20000
                                            connection.readTimeout = 90000
                                            connection.doOutput = true
                                            connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                                            connection.outputStream.use { it.write(JSONObject().put("message", prompt).toString().toByteArray(Charsets.UTF_8)) }
                                            val code = connection.responseCode
                                            val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                                            val body = stream.bufferedReader().use { it.readText() }
                                            val json = JSONObject(body)
                                            if (code !in 200..299) throw IllegalStateException(json.optString("error", "Backend error ($code)"))
                                            json.optString("reply", "No answer returned.")
                                        } finally { connection.disconnect() }
                                    }
                                } catch (e: Exception) {
                                    error = "AI connection issue: ${e.message ?: "Please retry."}"
                                } finally { busy = false }
                            }
                        }
                    ) { Text(if (busy) "RUDRAJA is preparing…" else "Generate consultation support") }
                }
            }
            if (chartError.isNotBlank()) item { Text(chartError, color = MaterialTheme.colorScheme.error) }
            if (chartResult.isNotBlank()) item {
                BoxCard {
                    Text("Calculated birth chart", color = Color(0xFFE5C98E), fontWeight = FontWeight.Bold)
                    Text(chartResult, color = Color.White, fontSize = 10.sp)
                    Text("Calculation uses Swiss Ephemeris. Confirm birthplace coordinates, historical time-zone offset and ayanamsha before relying on the chart.", color = Color.LightGray, fontSize = 11.sp)
                }
            }

            if (dashaResult.isNotBlank()) item { BoxCard { Text("Vimshottari Dasha", color = Color(0xFFE5C98E), fontWeight = FontWeight.Bold); Text(dashaResult, color = Color.White, fontSize = 11.sp) } }
            if (analysisError.isNotBlank()) item { Text(analysisError, color = MaterialTheme.colorScheme.error) }
            if (analysisResult.isNotBlank()) item { BoxCard { Text("KP Life Promise · Dasha · Transit report", color = Color(0xFFE5C98E), fontWeight = FontWeight.Bold); Text(analysisResult, color = Color.White, fontSize = 10.sp) } }
            if (crossCheckResult.isNotBlank()) item { BoxCard { Text("Independent reference comparison", color = Color(0xFFE5C98E), fontWeight = FontWeight.Bold); Text(crossCheckResult, color = Color.White, fontSize = 11.sp) } }
            if (error.isNotBlank()) item { Text(error, color = MaterialTheme.colorScheme.error) }
            if (answer.isNotBlank()) item {
                BoxCard {
                    Text("RUDRAJA consultation support", color = Color(0xFFE5C98E), fontWeight = FontWeight.Bold)
                    Text(answer, color = Color.White)
                    Text("Review and verify before sharing with a client. This is decision support, not a substitute for practitioner judgement or professional care.", color = Color.LightGray, fontSize = 11.sp)
                }
            }
        }
    }
}


/**
 * Cloud AI chat. The OpenAI key remains on the Render backend; the Android app
 * sends only the user's message to the backend /chat endpoint.
 */
private data class AryaChatMessage(val text: String, val fromUser: Boolean)

@Composable
private fun ChatPage() {
    val messages = remember { mutableStateListOf<AryaChatMessage>() }
    var draft by remember { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var language by remember { mutableStateOf("auto") }
    val scope = rememberCoroutineScope()

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Heading("RUDRAJA AI Chat", "Multi-turn AI · বাংলা ও English")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = language == "auto", onClick = { language = "auto" }, label = { Text("Auto") })
            FilterChip(selected = language == "bn", onClick = { language = "bn" }, label = { Text("বাংলা") })
            FilterChip(selected = language == "en", onClick = { language = "en" }, label = { Text("English") })
        }
        if (messages.isEmpty()) {
            BoxCard {
                Text("নমস্কার! আমি RUDRAJA।", color = Color(0xFFE5C98E), fontWeight = FontWeight.Bold)
                Text("তোমার আগের কথোপকথনের ধারাবাহিকতা ধরে বাংলা ও English-এ সাহায্য করতে পারি।")
                Text("এই chat screen-এর conversation আপাতত app memory-তে থাকে; app বন্ধ করলে history মুছে যেতে পারে। সংবেদনশীল client তথ্য পাঠিও না।")
            }
        }
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(messages) { item ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (item.fromUser) Color(0xFF263B59) else Color(0xFF17243A)
                    )
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(if (item.fromUser) "You" else "RUDRAJA", color = Color(0xFFE5C98E), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Text(item.text, color = Color.White)
                    }
                }
            }
            if (sending) item { Text("RUDRAJA is thinking…", color = Color(0xFF83CFC0)) }
        }
        if (error.isNotBlank()) Text(error, color = MaterialTheme.colorScheme.error, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it; error = "" },
                modifier = Modifier.weight(1f),
                placeholder = { Text("এখানে লিখো…") },
                maxLines = 4
            )
            Button(
                enabled = draft.isNotBlank() && !sending,
                onClick = {
                    val question = draft.trim()
                    draft = ""
                    messages.add(AryaChatMessage(question, true))
                    while (messages.size > 20) messages.removeAt(0)
                    sending = true
                    error = ""
                    scope.launch {
                        try {
                            val answer = withContext(Dispatchers.IO) {
                                val connection = (URL("https://arya-3xjh.onrender.com/v1/brain/chat").openConnection() as HttpURLConnection)
                                try {
                                    connection.requestMethod = "POST"
                                    connection.connectTimeout = 20000
                                    connection.readTimeout = 90000
                                    connection.doOutput = true
                                    connection.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                                    val history = org.json.JSONArray().apply {
                                        messages.takeLast(20).forEach { item ->
                                            put(JSONObject()
                                                .put("role", if (item.fromUser) "user" else "assistant")
                                                .put("content", item.text))
                                        }
                                    }
                                    val payload = JSONObject()
                                        .put("language", language)
                                        .put("messages", history)
                                        .toString()
                                    connection.outputStream.use { it.write(payload.toByteArray(Charsets.UTF_8)) }
                                    val code = connection.responseCode
                                    val stream = if (code in 200..299) connection.inputStream else connection.errorStream
                                    val body = stream.bufferedReader().use { it.readText() }
                                    val json = JSONObject(body)
                                    if (code !in 200..299) throw IllegalStateException(json.optString("error", "Backend error ($code)"))
                                    json.optString("reply", "উত্তর পাওয়া যায়নি।")
                                } finally {
                                    connection.disconnect()
                                }
                            }
                            messages.add(AryaChatMessage(answer, false))
                            while (messages.size > 20) messages.removeAt(0)
                        } catch (e: Exception) {
                            error = "সংযোগে সমস্যা: ${e.message ?: "আবার চেষ্টা করো"}"
                            messages.add(AryaChatMessage("দুঃখিত, এই মুহূর্তে উত্তর আনতে পারলাম না। Backend status পরীক্ষা করে আবার চেষ্টা করো।", false))
                            while (messages.size > 20) messages.removeAt(0)
                        } finally {
                            sending = false
                        }
                    }
                }
            ) { Text("Send") }
        }
    }
}

/**
 * RUDRAJA AI 2.0 security foundation.
 * A salted PBKDF2 hash is stored in private app preferences; the PIN itself is never stored.
 * This is an app-entry lock, not database encryption or a substitute for device security.
 */
@Composable
private fun PinGate(content: @Composable () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val prefs = remember { context.getSharedPreferences("arya_security", Context.MODE_PRIVATE) }
    var configured by remember { mutableStateOf(prefs.contains("pin_hash") && prefs.contains("pin_salt")) }
    var unlocked by remember { mutableStateOf(false) }
    var pin by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var message by remember { mutableStateOf(if (configured) "Enter your 6-digit PIN to continue." else "Create a 6-digit PIN to protect RUDRAJA AI.") }
    var attempts by remember { mutableIntStateOf(prefs.getInt("pin_failed_attempts", 0)) }
    var lockedUntilEpoch by remember { mutableLongStateOf(prefs.getLong("pin_locked_until_epoch", 0L)) }
    var tick by remember { mutableIntStateOf(0) }

    // Re-lock the local workspace when the app leaves the foreground.
    // Ignore configuration changes so rotating a tablet does not force a PIN.
    val hostActivity = context as? ComponentActivity
    val hostLifecycle = hostActivity?.lifecycle
    DisposableEffect(hostLifecycle) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_STOP &&
                configured && hostActivity?.isChangingConfigurations != true
            ) {
                unlocked = false
                pin = ""
                confirm = ""
                message = "Welcome back. Enter your 6-digit PIN to continue."
            }
        }
        hostLifecycle?.addObserver(observer)
        onDispose { hostLifecycle?.removeObserver(observer) }
    }

    if (unlocked) {
        content()
        return
    }

    val isSetup = !configured
    val remaining = ((lockedUntilEpoch - System.currentTimeMillis()).coerceAtLeast(0L) / 1000L).toInt()
    MaterialTheme(colorScheme = darkColorScheme(
        primary = Color(0xFFE5C98E),
        secondary = Color(0xFF83CFC0),
        background = Color(0xFF0C1423),
        surface = Color(0xFF17243A)
    )) {
        Column(
            Modifier.fillMaxSize().background(Color(0xFF0C1423)).padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text("RUDRAJA AI", color = Color(0xFFE5C98E), fontSize = 30.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Text(if (isSetup) "Secure your personal assistant" else "Welcome back", color = Color.White, fontSize = 19.sp)
            Spacer(Modifier.height(8.dp))
            Text(message, color = Color.LightGray, fontSize = 13.sp)
            Spacer(Modifier.height(18.dp))
            OutlinedTextField(
                value = pin,
                onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) pin = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(if (isSetup) "Create 6-digit PIN" else "Enter 6-digit PIN") },
                singleLine = true,
                visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword)
            )
            if (isSetup) {
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = confirm,
                    onValueChange = { if (it.length <= 6 && it.all(Char::isDigit)) confirm = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Confirm PIN") },
                    singleLine = true,
                    visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.NumberPassword)
                )
            }
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    if (isSetup) {
                        if (pin.length != 6) {
                            message = "PIN must contain exactly 6 digits."
                        } else if (pin != confirm) {
                            message = "PINs do not match. Try again."
                        } else {
                            val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
                            val hash = pinHash(pin, salt)
                            prefs.edit()
                                .putString("pin_salt", Base64.encodeToString(salt, Base64.NO_WRAP))
                                .putString("pin_hash", Base64.encodeToString(hash, Base64.NO_WRAP))
                                .putInt("pin_hash_iterations", 210_000)
                                .apply()
                            configured = true
                            unlocked = true
                            pin = ""
                            confirm = ""
                        }
                    } else {
                        val now = System.currentTimeMillis()
                        if (now < lockedUntilEpoch) {
                            message = "Too many attempts. Wait ${remaining.coerceAtLeast(1)} seconds."
                        } else {
                            val salt = Base64.decode(prefs.getString("pin_salt", ""), Base64.NO_WRAP)
                            val expected = Base64.decode(prefs.getString("pin_hash", ""), Base64.NO_WRAP)
                            val storedIterations = prefs.getInt("pin_hash_iterations", 120_000)
                            val actual = pinHash(pin, salt, storedIterations)
                            if (java.security.MessageDigest.isEqual(expected, actual)) {
                                // Upgrade legacy PIN hashes only after a successful verification.
                                if (storedIterations < 210_000) {
                                    val upgraded = pinHash(pin, salt, 210_000)
                                    prefs.edit().putString("pin_hash", Base64.encodeToString(upgraded, Base64.NO_WRAP))
                                        .putInt("pin_hash_iterations", 210_000).apply()
                                    upgraded.fill(0)
                                }
                                unlocked = true
                                attempts = 0
                                lockedUntilEpoch = 0L
                                prefs.edit().remove("pin_failed_attempts").remove("pin_locked_until_epoch").apply()
                                pin = ""
                                actual.fill(0)
                            } else {
                                attempts++
                                pin = ""
                                if (attempts >= 5) {
                                    val lockSeconds = when {
                                        attempts >= 25 -> 3600L
                                        attempts >= 20 -> 900L
                                        attempts >= 15 -> 300L
                                        attempts >= 10 -> 60L
                                        else -> 30L
                                    }
                                    lockedUntilEpoch = now + lockSeconds * 1000L
                                    prefs.edit().putInt("pin_failed_attempts", attempts)
                                        .putLong("pin_locked_until_epoch", lockedUntilEpoch).apply()
                                    message = "Too many incorrect attempts. Access paused for ${lockSeconds} seconds."
                                } else {
                                    prefs.edit().putInt("pin_failed_attempts", attempts).apply()
                                    message = "Incorrect PIN. ${5 - attempts} attempts before a short lock."
                                }
                                actual.fill(0)
                            }
                        }
                    }
                },
                enabled = pin.length == 6 && (isSetup.not() || confirm.length == 6) && remaining == 0,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (isSetup) "Set PIN & Continue" else "Unlock RUDRAJA") }
            if (remaining > 0) {
                Spacer(Modifier.height(8.dp))
                Text("Try again in $remaining seconds", color = Color(0xFFE5C98E))
                LaunchedEffect(lockedUntilEpoch) {
                    while (System.currentTimeMillis() < lockedUntilEpoch) {
                        kotlinx.coroutines.delay(500)
                        tick++
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "Security foundation: salted PIN hash. Client and finance records are not encrypted yet; use test data only until encrypted storage is added.",
                color = Color(0xFFB8C2D1),
                fontSize = 11.sp
            )
        }
    }
}

private fun pinHash(pin: String, salt: ByteArray, iterations: Int = 210_000): ByteArray {
    require(iterations in 120_000..500_000) { "Unsupported PIN hash iteration count." }
    val spec = PBEKeySpec(pin.toCharArray(), salt, iterations, 256)
    return try {
        SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    } finally {
        spec.clearPassword()
    }
}


@Composable private fun LifeJourneyDesk(db:RecordsDb,changed:()->Unit) {
 val categories=listOf("Astrology","Energy Healing","Psychology & Wellbeing","Physical Wellness","Karmic Exploration","Akashic Records","Past Life Regression","Meditation","Tarot & Oracle","Numerology","Vastu","Crystal & Gemstone","Spiritual Mentorship","Integrated Consultation","Other")
 val serviceMap=mapOf(
 "Astrology" to listOf("Vedic Astrology","KP Astrology","Jaimini Astrology","Western Astrology","Birth Chart Consultation","Dasha & Transit","Muhurta","Relationship Compatibility"),
 "Energy Healing" to listOf("Chakra-oriented Session","Pranic Healing","Aura-oriented Practice","Spiritual Cleansing"),
 "Psychology & Wellbeing" to listOf("Mindfulness","Emotional Reflection","Stress-management Education","Qualified Psychology Consultation"),
 "Physical Wellness" to listOf("Guided Relaxation","Movement & Mobility","Breathwork","Physical Wellness Consultation"),
 "Karmic Exploration" to listOf("Karmic Pattern Reflection","Relationship Pattern Exploration"),
 "Akashic Records" to listOf("Akashic-style Reading","Spiritual Reflection Session"),
 "Past Life Regression" to listOf("Regression-style Guided Exploration","Preparation & Integration"),
 "Meditation" to listOf("Guided Meditation","Silent Meditation","Concentration Practice","Retreat Session"),
 "Tarot & Oracle" to listOf("Tarot Reading","Oracle Reading"),
 "Numerology" to listOf("Name Analysis","Numerology Consultation"),
 "Vastu" to listOf("Space Consultation","Vastu Review"),
 "Crystal & Gemstone" to listOf("Crystal Consultation","Gemstone Guidance"),
 "Spiritual Mentorship" to listOf("Sadhana Mentorship","Spiritual Guidance"),
 "Integrated Consultation" to listOf("Multi-service Consultation"),
 "Other" to listOf("Custom Service")
 )
 var category by remember{mutableStateOf(categories.first())}
 var service by remember{mutableStateOf("Vedic Astrology")}
 var client by remember{mutableStateOf("")}
 var journeyId by remember{mutableStateOf("")}
 var practitioner by remember{mutableStateOf("")}
 var date by remember{mutableStateOf("")}
 var time by remember{mutableStateOf("")}
 var timezone by remember{mutableStateOf("Asia/Kolkata")}
 var duration by remember{mutableStateOf("60")}
 var mode by remember{mutableStateOf("Online")}
 var fee by remember{mutableStateOf("")}
 var objective by remember{mutableStateOf("")}
 var acknowledged by remember{mutableStateOf(false)}
 var showServices by remember{mutableStateOf(false)}
 var refresh by remember{mutableIntStateOf(0)}
 val sessions=remember(refresh){db.rows("journey_sessions")}
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)) {
  Text("LIFE JOURNEY NEXUS",color=Color(0xFFFFC86B),fontSize=23.sp,fontWeight=FontWeight.ExtraBold)
  Text("One client identity · Multiple disciplines · One consent-governed journey",color=Color(0xFF9CB1C9),fontSize=11.sp)
  CosmicPanel("01 · CLIENT & JOURNEY","একজন client-এর একাধিক service journey-কে যুক্ত করো") {
   F("Client name / ID *",client){client=it}
   F("Journey reference (optional)",journeyId){journeyId=it}
   F("Client-stated intention / session objective",objective){objective=it}
  }
  CosmicPanel("02 · MULTI-DISCIPLINARY SERVICE","প্রতিটি service-এর আলাদা practitioner, consent ও session record থাকবে") {
   Text("SERVICE DOMAIN",color=Color(0xFF8FA8C2),fontSize=10.sp,fontWeight=FontWeight.Bold)
   Column(verticalArrangement=Arrangement.spacedBy(6.dp)) {
    categories.chunked(2).forEach { pair -> Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
     pair.forEach { c -> FilterChip(selected=category==c,onClick={category=c;service=serviceMap[c]?.firstOrNull()?: "Custom Service"},label={Text(c,fontSize=10.sp)}) }
    } }
   }
   OutlinedButton(onClick={showServices=!showServices},modifier=Modifier.fillMaxWidth()) { Text("Selected: $service  ▾") }
   DropdownMenu(expanded=showServices,onDismissRequest={showServices=false}) {
    (serviceMap[category]?:listOf("Custom Service")).forEach { item -> DropdownMenuItem(text={Text(item)},onClick={service=item;showServices=false}) }
   }
   F("Practitioner / specialist",practitioner){practitioner=it}
   Text("Practitioner scope and credentials must be verified before production booking.",color=Color(0xFFFFC86B),fontSize=10.sp)
  }
  CosmicPanel("03 · TEMPORAL & DELIVERY MATRIX","Timezone-aware booking with preparation and recovery planning") {
   F("Date (YYYY-MM-DD)",date){date=it}
   F("Local time (HH:MM)",time){time=it}
   F("Timezone (e.g. Asia/Kolkata)",timezone){timezone=it}
   F("Duration in minutes",duration){duration=it}
   Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
    FilterChip(selected=mode=="Online",onClick={mode="Online"},label={Text("Online")})
    FilterChip(selected=mode=="In-person",onClick={mode="In-person"},label={Text("In-person")})
   }
   F("Fee (₹)",fee){fee=it}
  }
  CosmicPanel("04 · CONSENT & BOUNDARIES","প্রতিটি service-এর জন্য পৃথক পূর্ণাঙ্গ consent form production-এ বাধ্যতামূলক হবে") {
   Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
    Checkbox(checked=acknowledged,onCheckedChange={acknowledged=it})
    Text("Client has acknowledged this booking request and the service-specific consent process.",color=Color.White,fontSize=11.sp)
   }
   Text("এটি শুধু booking acknowledgement। এটি psychology, physical wellness, recording বা অন্য কোনো service-এর informed consent-এর বিকল্প নয়।",color=Color(0xFFFFC86B),fontSize=10.sp)
   Button(enabled=client.isNotBlank()&&date.isNotBlank()&&time.isNotBlank()&&duration.toIntOrNull()!=null&&duration.toInt()>0&&acknowledged,onClick={
    db.add("journey_sessions",ContentValues().apply{
     put("client",client.trim());put("journey_id",journeyId.trim());put("category",category);put("service",service);put("practitioner",practitioner.trim());put("date",date.trim());put("time",time.trim());put("timezone",timezone.trim());put("duration_minutes",duration.toInt());put("mode",mode);put("fee",fee.toDoubleOrNull()?:0.0);put("status","REQUESTED");put("booking_ack",1);put("objective",objective.trim())
    })
    client="";journeyId="";practitioner="";date="";time="";fee="";objective="";acknowledged=false;refresh++;changed()
   },modifier=Modifier.fillMaxWidth()){Text("＋ CREATE JOURNEY SESSION REQUEST")}
  }
  CosmicPanel("05 · JOURNEY ACTIVITY","Local prototype records · not yet synced to a secure server") {
   Text("Saved session requests: ${sessions.size}",color=Color(0xFF65DDF1),fontWeight=FontWeight.Bold)
   sessions.forEach { row ->
    Column(Modifier.fillMaxWidth().padding(vertical=5.dp),verticalArrangement=Arrangement.spacedBy(3.dp)) {
     Text(row.getOrElse(0){""}+" · "+row.getOrElse(3){""},color=Color.White,fontWeight=FontWeight.Bold)
     Text(row.getOrElse(4){""}+" · "+row.getOrElse(7){""}+" "+row.getOrElse(8){""}+" · "+row.getOrElse(9){""}+" min",color=Color(0xFF9CB1C9),fontSize=10.sp)
     Text("Status: "+row.getOrElse(12){"REQUESTED"}+" · "+row.getOrElse(10){""},color=Color(0xFFFFC86B),fontSize=10.sp)
     HorizontalDivider(color=Color(0xFF28425D))
    }
   }
  }
  CosmicPanel("NEXT INTELLIGENCE LAYERS","Planned — not active in this local increment") {
   listOf("Multi-service package and linked appointment orchestration","Practitioner availability and double-booking resolver","Waitlist and timezone-aware reminders","Consent Vault and private/shared note separation","Client Universe portal and secure report sharing","AI journey suggestions with approval queue").forEach{Text("✧  "+it,color=Color(0xFFB9CBE0),fontSize=11.sp)}
  }
 }
}

@Composable private fun ClientHealthWorkspace() {
 var section by remember { mutableStateOf("Medical") }
 var reportType by remember { mutableStateOf("Medical report") }
 var reportDate by remember { mutableStateOf("") }
 var provider by remember { mutableStateOf("") }
 var bp by remember { mutableStateOf("") }
 var sugar by remember { mutableStateOf("") }
 var pulse by remember { mutableStateOf("") }
 var weight by remember { mutableStateOf("") }
 var medicalNotes by remember { mutableStateOf("") }
 var psychMood by remember { mutableStateOf("") }
 var psychStress by remember { mutableStateOf("") }
 var psychSleep by remember { mutableStateOf("") }
 var psychEnergy by remember { mutableStateOf("") }
 var psychFocus by remember { mutableStateOf("") }
 var psychSupport by remember { mutableStateOf("") }
 var psychGoals by remember { mutableStateOf("") }
 var psychPractitioner by remember { mutableStateOf("") }
 var astroDob by remember { mutableStateOf("") }
 var astroTime by remember { mutableStateOf("") }
 var astroPlace by remember { mutableStateOf("") }
 var astroAccuracy by remember { mutableStateOf("Exact / documented") }
 var astroSystem by remember { mutableStateOf("Vedic") }
 var astroAyanamsha by remember { mutableStateOf("Lahiri") }
 var astroFocus by remember { mutableStateOf("General traditional wellness reflection") }
 var astroNotes by remember { mutableStateOf("") }
 var selectedFile by remember { mutableStateOf("") }
 var status by remember { mutableStateOf("No report selected") }
 val entries = remember { mutableStateListOf<String>() }
 val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
  if(uri!=null) { selectedFile=uri.toString(); status="File selected for this preview only" }
 }
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)) {
  Text("HEALTH & WELLNESS VAULT",color=Color(0xFFFFC86B),fontSize=23.sp,fontWeight=FontWeight.ExtraBold)
  Text("Medical · Psychology · Medical Astrology",color=Color(0xFF9CB1C9),fontSize=11.sp)
  Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
   listOf("Medical","Psychology","Medical Astrology").forEach { item ->
    FilterChip(selected=section==item,onClick={section=item},label={Text(item,fontSize=10.sp)})
   }
  }
  if(section=="Medical") {
   CosmicPanel("PRIVATE MEDICAL REPORT ENTRY","Upload a report or add selected measurements") {
    Button(onClick={picker.launch(arrayOf("application/pdf","image/*"))},modifier=Modifier.fillMaxWidth()) { Text("＋ SELECT REPORT FILE (PDF / IMAGE)") }
    Text(status,color=Color(0xFF65DDF1),fontSize=10.sp)
    Text("File selection is a preview only; this prototype does not upload or retain the file.",color=Color(0xFFFFC86B),fontSize=10.sp)
   }
   CosmicPanel("MANUAL MEDICAL ENTRY","Client-entered information; retain units and source") {
    listOf("Medical report","Blood pressure","Blood glucose","Pulse","Weight","Other").forEach { item -> FilterChip(selected=reportType==item,onClick={reportType=item},label={Text(item)}) }
    F("Record date (YYYY-MM-DD)",reportDate){reportDate=it}
    F("Hospital / laboratory / source",provider){provider=it}
    if(reportType=="Blood pressure" || reportType=="Medical report" || reportType=="Other") F("Blood pressure (e.g. 120/80 mmHg)",bp){bp=it}
    if(reportType=="Blood glucose" || reportType=="Medical report" || reportType=="Other") F("Blood glucose + unit",sugar){sugar=it}
    if(reportType=="Pulse" || reportType=="Medical report" || reportType=="Other") F("Pulse (bpm)",pulse){pulse=it}
    if(reportType=="Weight" || reportType=="Medical report" || reportType=="Other") F("Weight + unit",weight){weight=it}
    F("Notes (optional)",medicalNotes){medicalNotes=it}
    Button(enabled=reportDate.isNotBlank()&&(bp.isNotBlank()||sugar.isNotBlank()||pulse.isNotBlank()||weight.isNotBlank()||selectedFile.isNotBlank()||medicalNotes.isNotBlank()),onClick={
     entries.add("Medical · $reportDate · $reportType · BP $bp · Glucose $sugar · Pulse $pulse · Weight $weight · Source $provider")
     reportDate="";provider="";bp="";sugar="";pulse="";weight="";medicalNotes="";selectedFile="";status="Entry added to temporary preview"
    },modifier=Modifier.fillMaxWidth()){Text("ADD MEDICAL ENTRY TO PREVIEW")}
   }
  } else if(section=="Psychology") {
   CosmicPanel("PSYCHOLOGY & MENTAL WELLBEING REPORT","Client self-report / qualified professional's report") {
    Text("This is a wellbeing record, not a diagnostic questionnaire. Sensitive answers are optional.",color=Color(0xFFFFC86B),fontSize=11.sp)
    Button(onClick={picker.launch(arrayOf("application/pdf","image/*"))},modifier=Modifier.fillMaxWidth()){Text("＋ UPLOAD PSYCHOLOGY REPORT (PDF / IMAGE)")}
    Text(status,color=Color(0xFF65DDF1),fontSize=10.sp)
    F("Report / session date",reportDate){reportDate=it}
    F("Psychologist / counsellor / source",psychPractitioner){psychPractitioner=it}
    F("Mood (client's own words)",psychMood){psychMood=it}
    F("Stress level (self-rated, 0–10)",psychStress){psychStress=it}
    F("Sleep pattern / hours",psychSleep){psychSleep=it}
    F("Energy level (self-rated)",psychEnergy){psychEnergy=it}
    F("Concentration / daily functioning",psychFocus){psychFocus=it}
    F("Support system / coping strategies (optional)",psychSupport){psychSupport=it}
    F("Goals or concerns to discuss",psychGoals){psychGoals=it}
    Button(enabled=reportDate.isNotBlank()&&(psychMood.isNotBlank()||psychStress.isNotBlank()||psychSleep.isNotBlank()||psychEnergy.isNotBlank()||psychFocus.isNotBlank()||psychSupport.isNotBlank()||psychGoals.isNotBlank()||selectedFile.isNotBlank()),onClick={
     entries.add("Psychology · $reportDate · Practitioner/source: $psychPractitioner · Mood: $psychMood · Stress: $psychStress · Sleep: $psychSleep · Energy: $psychEnergy · Focus: $psychFocus · Goals: $psychGoals")
     reportDate="";psychPractitioner="";psychMood="";psychStress="";psychSleep="";psychEnergy="";psychFocus="";psychSupport="";psychGoals="";selectedFile="";status="Entry added to temporary preview"
    },modifier=Modifier.fillMaxWidth()){Text("ADD WELLBEING REPORT TO PREVIEW")}
   }
   CosmicPanel("PROFESSIONAL BOUNDARY") {
    Text("Only appropriately qualified mental-health professionals may make clinical assessments or diagnoses. RUDRAJA does not diagnose, provide psychotherapy, or replace professional care. If someone may be in immediate danger, seek local emergency support.",color=Color(0xFFFFC86B),fontSize=11.sp)
   }
  } else {
   CosmicPanel("MEDICAL ASTROLOGY · TRADITIONAL STUDY","A separate astrology consultation workspace") {
    Text("This module records traditional astrological correspondences for reflective or educational consultation only. It cannot identify, diagnose, predict or rule out a disease.",color=Color(0xFFFFC86B),fontSize=11.sp)
    F("Birth date (YYYY-MM-DD)",astroDob){astroDob=it}
    F("Birth time (HH:MM)",astroTime){astroTime=it}
    F("Birth place",astroPlace){astroPlace=it}
    Text("Birth-time accuracy",color=Color(0xFF9CB1C9),fontSize=10.sp)
    listOf("Exact / documented","Approximate","Unknown / not supplied").forEach { FilterChip(selected=astroAccuracy==it,onClick={astroAccuracy=it},label={Text(it,fontSize=10.sp)}) }
    Text("Astrology profile",color=Color(0xFF9CB1C9),fontSize=10.sp)
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
     FilterChip(selected=astroSystem=="Vedic",onClick={astroSystem="Vedic"},label={Text("Vedic")})
     FilterChip(selected=astroSystem=="KP",onClick={astroSystem="KP"},label={Text("KP")})
    }
    F("Ayanamsha / profile",astroAyanamsha){astroAyanamsha=it}
    F("Consultation focus (non-medical)",astroFocus){astroFocus=it}
    F("Practitioner notes / traditional references",astroNotes){astroNotes=it}
    Button(enabled=astroDob.isNotBlank()&&astroPlace.isNotBlank(),onClick={
     entries.add("Medical Astrology · Birth $astroDob $astroTime · Place $astroPlace · Accuracy $astroAccuracy · Profile $astroSystem / $astroAyanamsha · Focus $astroFocus · Notes $astroNotes")
     astroDob="";astroTime="";astroPlace="";astroNotes=""
    },modifier=Modifier.fillMaxWidth()){Text("ADD ASTROLOGY CONSULTATION TO PREVIEW")}
   }
   CosmicPanel("MEDICAL ASTROLOGY KNOWLEDGE & AI AGENTS") {
    Text("Planned agent workflow: Chart Calculation Agent (existing Swiss Ephemeris / Vedic and KP engines), Traditional Correspondence Research Agent, Source & Provenance Agent, Interpretation Draft Agent, and Practitioner Review Agent.",color=Color(0xFFB9CBE0),fontSize=11.sp)
    Text("AI must keep KP and Vedic methods separate, show birth-data quality, calculation settings, source references, uncertainty and practitioner edits. AI-generated text is not evidence; no body-part or planetary correspondence may be treated as a clinical finding.",color=Color(0xFFFFC86B),fontSize=11.sp)
   }
  }
  CosmicPanel("RECENT HEALTH & WELLBEING ENTRIES","Temporary preview only — not saved to database") {
   if(entries.isEmpty()) Text("No entries in this preview.",color=Color(0xFF9CB1C9),fontSize=11.sp)
   entries.forEach { Text("✧  $it",color=Color.White,fontSize=11.sp) }
  }
  CosmicPanel("PRIVACY & SAFETY") {
   Text("This screen is a UI prototype: entries are temporary and files are not uploaded or retained. Do not enter real medical or psychological information until secure storage, encryption, authentication, consent, role-based access and encrypted backup are implemented and tested.",color=Color(0xFFFFC86B),fontSize=11.sp)
   Text("Medical astrology is a cultural/astrological reflection only, not medical advice. Never delay or replace evidence-based healthcare.",color=Color(0xFFB9CBE0),fontSize=11.sp)
  }
 }
}


@Composable private fun BirthDateField(value:String,onValueChange:(String)->Unit) {
 OutlinedTextField(
  value=value,onValueChange={ if(it.length<=10 && it.all { c -> c.isDigit() || c=='-' }) onValueChange(it) },
  modifier=Modifier.fillMaxWidth(),label={Text("Date of birth *")},placeholder={Text("YYYY-MM-DD")},
  supportingText={Text("উদাহরণ: 1982-06-22")},singleLine=true,shape=MaterialTheme.shapes.large,
  keyboardOptions=androidx.compose.foundation.text.KeyboardOptions(keyboardType=androidx.compose.ui.text.input.KeyboardType.Ascii)
 )
}
@Composable private fun BirthTimeField(value:String,onValueChange:(String)->Unit) {
 OutlinedTextField(
  value=value,onValueChange={ if(it.length<=5 && it.all { c -> c.isDigit() || c==':' }) onValueChange(it) },
  modifier=Modifier.fillMaxWidth(),label={Text("Birth time · 24-hour *")},placeholder={Text("HH:MM")},
  supportingText={Text("উদাহরণ: 03:05 বা 12:33")},singleLine=true,shape=MaterialTheme.shapes.large,
  keyboardOptions=androidx.compose.foundation.text.KeyboardOptions(keyboardType=androidx.compose.ui.text.input.KeyboardType.Ascii)
 )
}
@Composable private fun HoroscopeChartGrid(planets:JSONObject,ascendant:JSONObject?=null) {
 val signs=listOf("Aries","Taurus","Gemini","Cancer","Leo","Virgo","Libra","Scorpio","Sagittarius","Capricorn","Aquarius","Pisces")
 val ascSign=ascendant?.optString("sign","") ?: ""
 val ascIndex=signs.indexOf(ascSign)
 val bySign=remember(planets) {
  val result=signs.associateWith { mutableListOf<String>() }.toMutableMap()
  listOf("Sun","Moon","Mars","Mercury","Jupiter","Venus","Saturn","Rahu","Ketu").forEach { key ->
   val p=planets.optJSONObject(key); val sign=p?.optString("sign","") ?: ""
   if(result.containsKey(sign)) result[sign]?.add(key.take(2))
  }; result
 }
 CosmicPanel("SOUTH INDIAN · D1 / RASHI","Fixed-sign chart · calculated sign placements") {
  val cells=listOf(11,0,1,2,10,-1,-1,3,9,-1,-1,4,8,7,6,5)
  Column(Modifier.fillMaxWidth().aspectRatio(1f).border(1.dp,Color(0xFFE9C47A))) {
   cells.chunked(4).forEach { line -> Row(Modifier.weight(1f)) { line.forEach { index ->
    Box(Modifier.weight(1f).fillMaxHeight().border(0.5.dp,Color(0xFF8E754A)).padding(3.dp),contentAlignment=Alignment.Center) {
     if(index>=0) Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
      Text(signs[index],fontSize=8.sp,color=Color(0xFFFFD27C),fontWeight=FontWeight.Bold)
      if(ascIndex>=0) {
       val house=((index-ascIndex+12)%12)+1
       Text("H$house",fontSize=7.sp,color=Color(0xFF65DDF1),fontWeight=FontWeight.Bold)
      }
      if(signs[index]==ascSign) Text("ASC",fontSize=8.sp,color=Color(0xFF65DDF1),fontWeight=FontWeight.ExtraBold)
      Text(bySign[signs[index]]?.joinToString(" ") ?: "—",fontSize=10.sp,color=Color.White,fontWeight=FontWeight.Bold)
     } else Text("RUDRAJA",fontSize=8.sp,color=Color(0xFF52708D),fontWeight=FontWeight.Bold)
    }
   } } }
  }
  Text("Fixed zodiac-sign positions · H1–H12 derived from the Ascendant sign; planets stay in their calculated sidereal signs.",fontSize=9.sp,color=Color(0xFFFFC86B))
 }
 if(ascIndex>=0) {
  val houseCenters=listOf(
   .50f to .17f, .25f to .10f, .12f to .25f, .17f to .50f,
   .12f to .75f, .25f to .90f, .50f to .83f, .75f to .90f,
   .88f to .75f, .83f to .50f, .88f to .25f, .75f to .10f
  )
  CosmicPanel("NORTH INDIAN · D1 / RASHI","Traditional diamond geometry · whole-sign house mapping") {
   BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(1f)) {
    val gold=Color(0xFFE9C47A)
    androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
     val w=size.width; val h=size.height; val midX=w/2f; val midY=h/2f
     val stroke=androidx.compose.ui.graphics.drawscope.Stroke(width=2.dp.toPx())
     drawRect(color=gold,style=stroke)
     val diamond=androidx.compose.ui.graphics.Path().apply {
      moveTo(midX,0f); lineTo(w,midY); lineTo(midX,h); lineTo(0f,midY); close()
     }
     drawPath(diamond,color=gold,style=stroke)
     drawLine(gold,Offset(0f,0f),Offset(midX,midY),2.dp.toPx())
     drawLine(gold,Offset(w,0f),Offset(midX,midY),2.dp.toPx())
     drawLine(gold,Offset(w,h),Offset(midX,midY),2.dp.toPx())
     drawLine(gold,Offset(0f,h),Offset(midX,midY),2.dp.toPx())
    }
    houseCenters.forEachIndexed { index, point ->
     val house=index+1
     val sign=signs[(ascIndex+index)%12]
     Column(
      Modifier.offset(x=maxWidth*point.first-34.dp,y=maxHeight*point.second-24.dp).width(68.dp),
      horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(1.dp)
     ) {
      Text("H$house",fontSize=8.sp,color=Color(0xFF65DDF1),fontWeight=FontWeight.Bold)
      Text(sign.take(3).uppercase(),fontSize=8.sp,color=gold,fontWeight=FontWeight.Bold)
      Text(bySign[sign]?.joinToString(" ") ?: "—",fontSize=9.sp,color=Color.White,fontWeight=FontWeight.Bold,maxLines=2)
     }
    }
   }
   Text("House 1 is the top-centre diamond. Houses advance anti-clockwise; sign = Ascendant sign + (house − 1). Planet labels follow their calculated sign and therefore their whole-sign house.",fontSize=9.sp,color=Color(0xFFFFC86B))
  }
 }
}
@Composable private fun NavamsaChartGrid(vedic:JSONObject,ascendantVarga:JSONObject?) {
 val signs=listOf("Aries","Taurus","Gemini","Cancer","Leo","Virgo","Libra","Scorpio","Sagittarius","Capricorn","Aquarius","Pisces")
 val placements=remember(vedic,ascendantVarga) {
  val result=signs.associateWith { mutableListOf<String>() }.toMutableMap()
  val planets=vedic.optJSONObject("planets")
  listOf("Sun","Moon","Mars","Mercury","Jupiter","Venus","Saturn","Rahu","Ketu").forEach { name ->
   val sign=planets?.optJSONObject(name)?.optJSONObject("d9")?.optString("sign","") ?: ""
   if(result.containsKey(sign)) result[sign]?.add(name.take(2))
  }
  result
 }
 val ascD9=ascendantVarga?.optJSONObject("d9")?.optString("sign","") ?: ""
 val ascIndex=signs.indexOf(ascD9)
 val cells=listOf(11,0,1,2,10,-1,-1,3,9,-1,-1,4,8,7,6,5)
 val houseCenters=listOf(.50f to .17f,.25f to .10f,.12f to .25f,.17f to .50f,.12f to .75f,.25f to .90f,.50f to .83f,.75f to .90f,.88f to .75f,.83f to .50f,.88f to .25f,.75f to .10f)
 CosmicPanel("NAVAMSA · D9","Calculated divisional placements · South and North Indian layouts") {
  Column(Modifier.fillMaxWidth().aspectRatio(1f).border(1.dp,Color(0xFFE9C47A))) {
   cells.chunked(4).forEach { line -> Row(Modifier.weight(1f)) { line.forEach { index ->
    Box(Modifier.weight(1f).fillMaxHeight().border(0.5.dp,Color(0xFF8E754A)).padding(3.dp),contentAlignment=Alignment.Center) {
     if(index>=0) Column(horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.Center) {
      Text(signs[index],fontSize=8.sp,color=Color(0xFFFFD27C),fontWeight=FontWeight.Bold)
      if(signs[index]==ascD9) Text("D9 ASC",fontSize=8.sp,color=Color(0xFF65DDF1),fontWeight=FontWeight.ExtraBold)
      Text(placements[signs[index]]?.joinToString(" ") ?: "—",fontSize=10.sp,color=Color.White,fontWeight=FontWeight.Bold)
     } else Text("RUDRAJA",fontSize=8.sp,color=Color(0xFF52708D),fontWeight=FontWeight.Bold)
    }
   } } }
  }
  if(ascIndex>=0) {
   BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(1f)) {
    val gold=Color(0xFFE9C47A)
    androidx.compose.foundation.Canvas(Modifier.fillMaxSize()) {
     val w=size.width; val h=size.height; val x=w/2f; val y=h/2f
     val stroke=androidx.compose.ui.graphics.drawscope.Stroke(width=2.dp.toPx())
     drawRect(color=gold,style=stroke)
     val diamond=androidx.compose.ui.graphics.Path().apply { moveTo(x,0f);lineTo(w,y);lineTo(x,h);lineTo(0f,y);close() }
     drawPath(diamond,color=gold,style=stroke)
     drawLine(gold,Offset(0f,0f),Offset(x,y),2.dp.toPx())
     drawLine(gold,Offset(w,0f),Offset(x,y),2.dp.toPx())
     drawLine(gold,Offset(w,h),Offset(x,y),2.dp.toPx())
     drawLine(gold,Offset(0f,h),Offset(x,y),2.dp.toPx())
    }
    houseCenters.forEachIndexed { index,point ->
     val house=index+1
     val sign=signs[(ascIndex+index)%12]
     Column(Modifier.offset(x=maxWidth*point.first-34.dp,y=maxHeight*point.second-24.dp).width(68.dp),horizontalAlignment=Alignment.CenterHorizontally,verticalArrangement=Arrangement.spacedBy(1.dp)) {
      Text("H$house",fontSize=8.sp,color=Color(0xFF65DDF1),fontWeight=FontWeight.Bold)
      Text(sign.take(3).uppercase(),fontSize=8.sp,color=gold,fontWeight=FontWeight.Bold)
      Text(placements[sign]?.joinToString(" ") ?: "—",fontSize=9.sp,color=Color.White,fontWeight=FontWeight.Bold,maxLines=2)
     }
    }
   }
   Text("D9 Ascendant: $ascD9 · House 1 top-centre; houses advance anti-clockwise.",fontSize=9.sp,color=Color(0xFFFFC86B))
  } else Text("D9 Ascendant unavailable; North Indian house mapping is not displayed.",fontSize=9.sp,color=Color(0xFFFFC86B))
 }
}
@Composable private fun BirthChartResultPanel(raw:String) {
 val parsed=remember(raw){runCatching{JSONObject(raw)}.getOrNull()}
 var selectedPlanet by remember(raw){mutableStateOf<String?>(null)}
 CosmicPanel("CALCULATED BIRTH CHART","Swiss Ephemeris · calculation output") {
  if(parsed==null) {
   Text(raw,color=Color(0xFFFFA6A6),fontSize=11.sp)
  } else {
   val asc=parsed.optJSONObject("ascendant")
   Text("SYSTEM  ${parsed.optString("system")}  ·  ${parsed.optString("ayanamsha")}  ·  ${parsed.optString("houseSystem")}",color=Color(0xFF55D6D0),fontSize=11.sp,fontWeight=FontWeight.Bold)
   Text("জন্ম: ${parsed.optString("birthLocal")}  |  UTC: ${parsed.optString("birthUtc")}",color=Color(0xFFB9CBE0),fontSize=10.sp)
   if(asc!=null) Text("লগ্ন: ${asc.optString("sign")} ${asc.optInt("degree")}° ${asc.optInt("minute")}' · ${asc.optDouble("longitude")}",color=Color(0xFFFFC86B),fontSize=14.sp,fontWeight=FontWeight.Bold)
   val planets=parsed.optJSONObject("planets")
   if(planets!=null) {
    HoroscopeChartGrid(planets,asc)
    val vedic=parsed.optJSONObject("vedic")
    if(vedic!=null) NavamsaChartGrid(vedic,vedic.optJSONObject("ascendantVarga"))
    Text("PLANETARY POSITIONS",color=Color(0xFFFFC86B),fontWeight=FontWeight.Bold,fontSize=12.sp)
    listOf("Sun","Moon","Mars","Mercury","Jupiter","Venus","Saturn","Rahu","Ketu").forEach { name ->
     val p=planets.optJSONObject(name)
     if(p!=null) Surface(onClick={selectedPlanet=if(selectedPlanet==name)null else name},modifier=Modifier.fillMaxWidth(),color=if(selectedPlanet==name)Color(0xFF203B55) else Color.Transparent,shape=MaterialTheme.shapes.medium) {
      Row(Modifier.fillMaxWidth().padding(8.dp),horizontalArrangement=Arrangement.SpaceBetween) {
       Text(name,color=Color.White,fontSize=11.sp)
       Text("${p.optString("sign")} · ${p.optDouble("longitude")}°  ↗",color=Color(0xFFB9CBE0),fontSize=11.sp)
      }
     }
     if(selectedPlanet==name) CosmicPanel("$name · CALCULATION DETAIL") {
      Text("Sign: ${p.optString("sign")}",color=Color.White)
      Text("Longitude: ${p.optDouble("longitude")}°",color=Color(0xFF55D6D0))
      Text("Retrograde: ${p.optBoolean("retrograde",false)}",color=Color.White)
      Text("Raw engine output is shown as returned. KP star/sub-lord interpretation is not inferred unless supplied by a verified engine.",color=Color(0xFFFFC86B),fontSize=10.sp)
     }
    }
   }
   Text("Calculation status: ${parsed.optString("calculationStatus")}",color=Color(0xFF68E0B5),fontSize=10.sp)
   Text("এই ফলাফলটি নির্বাচিত আয়নাংশ ও house system অনুযায়ী গণনা করা হয়েছে। Practitioner cross-check প্রয়োজন।",color=Color(0xFFFFC86B),fontSize=10.sp)
  }
 }
}

@Composable private fun AstrologyBirthProfiles(db:RecordsDb,changed:()->Unit,onChartReady:(String)->Unit) {
 var name by remember { mutableStateOf("") }
 var dob by remember { mutableStateOf("") }
 var birthTime by remember { mutableStateOf("") }
 var place by remember { mutableStateOf("") }
 var country by remember { mutableStateOf("India") }
 var timezone by remember { mutableStateOf("Asia/Kolkata") }
 var latitude by remember { mutableStateOf("") }
 var longitude by remember { mutableStateOf("") }
 var accuracy by remember { mutableStateOf("Exact / documented") }
 var refresh by remember { mutableIntStateOf(0) }
 var chartText by remember { mutableStateOf("") }
 var chartError by remember { mutableStateOf("") }
 var chartBusy by remember { mutableStateOf(false) }
 var selectedProfileId by remember { mutableStateOf<Long?>(null) }
 val scope = rememberCoroutineScope()
 val profiles=remember(refresh){db.birthProfilesWithIds()}
 val selectedProfile=profiles.firstOrNull { it.first==selectedProfileId } ?: profiles.firstOrNull()
 val selectedProfileData=selectedProfile?.second
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding(),verticalArrangement=Arrangement.spacedBy(12.dp)) {
  Heading("ASTROLOGY INTELLIGENCE","Birth Profile Centre · জন্মতথ্য সংরক্ষণ")
  CosmicPanel("CREATE BIRTH PROFILE","প্রতিটি ব্যক্তির জন্য আলাদা জন্মতথ্য") {
   F("Full name *",name){name=it}
   BirthDateField(dob){dob=it}
   BirthTimeField(birthTime){birthTime=it}
   F("Birth place / city *",place){place=it}
   F("Country *",country){country=it}
   F("Time zone *",timezone){timezone=it}
   F("Latitude (optional)",latitude){latitude=it}
   F("Longitude (optional)",longitude){longitude=it}
   Text("Birth-time accuracy",color=Color(0xFF9CB1C9),fontSize=10.sp)
   Row(horizontalArrangement=Arrangement.spacedBy(6.dp)) {
    listOf("Exact / documented","Approximate","Unknown").forEach { v ->
     FilterChip(selected=accuracy==v,onClick={accuracy=v},label={Text(v,fontSize=10.sp)})
    }
   }
   Button(enabled=name.isNotBlank()&&runCatching { java.time.LocalDate.parse(dob) }.isSuccess&&runCatching { java.time.LocalTime.parse(birthTime) }.isSuccess&&place.isNotBlank()&&country.isNotBlank()&&timezone.isNotBlank(),onClick={
    db.add("birth_profiles",ContentValues().apply {
     put("name",name.trim());put("dob",dob.trim());put("birth_time",birthTime.trim());put("place",place.trim());put("country",country.trim());put("timezone",timezone.trim());put("latitude",latitude.trim().ifBlank { if(place.trim().equals("Kolkata",true)) "22.5726" else "" });put("longitude",longitude.trim().ifBlank { if(place.trim().equals("Kolkata",true)) "88.3639" else "" });put("time_accuracy",accuracy)
    })
    name="";dob="";birthTime="";place="";latitude="";longitude="";accuracy="Exact / documented";refresh++;changed()
   },modifier=Modifier.fillMaxWidth()){Text("SAVE BIRTH PROFILE")}
  }
  CosmicPanel("SAVED BIRTH PROFILES","Local device storage · test data only until database encryption is implemented") {
   Text("Profiles saved: ${profiles.size}",color=Color(0xFF65DDF1),fontWeight=FontWeight.Bold)
   if(profiles.isEmpty()) Text("No birth profiles saved yet.",color=Color(0xFF9CB1C9),fontSize=11.sp)
   profiles.forEach { (_,row) ->
    Column(Modifier.fillMaxWidth().padding(vertical=5.dp),verticalArrangement=Arrangement.spacedBy(3.dp)) {
     Text(row.getOrElse(0){""},color=Color.White,fontWeight=FontWeight.Bold)
     Text("${row.getOrElse(1){""}} · ${row.getOrElse(2){""}} · ${row.getOrElse(3){""}}, ${row.getOrElse(4){""}}",color=Color(0xFFB9CBE0),fontSize=11.sp)
     Text("Timezone: ${row.getOrElse(5){""}} · Accuracy: ${row.getOrElse(8){""}}",color=Color(0xFFFFC86B),fontSize=10.sp)
     HorizontalDivider(color=Color(0xFF28425D))
    }
   }
  }
  CosmicPanel("BIRTH CHART CALCULATOR","Swiss Ephemeris · Vedic") {
   Text("যে profile-এর chart তৈরি করতে চাও সেটি নির্বাচন করো। নির্বাচিত profile-এ valid Latitude ও Longitude থাকতে হবে।",color=Color(0xFFB9CBE0),fontSize=11.sp)
   profiles.forEach { (profileId,profile) ->
    FilterChip(selected=selectedProfile?.first==profileId,onClick={selectedProfileId=profileId;chartText="";chartError=""},label={Text("${profile.getOrElse(0){""}} · #$profileId",fontSize=10.sp)})
   }
   Button(enabled=selectedProfileData!=null && !chartBusy && selectedProfileData.getOrNull(6)?.toDoubleOrNull()!=null && selectedProfileData.getOrNull(7)?.toDoubleOrNull()!=null,onClick={
    val p=selectedProfileData ?: return@Button
    val date=p.getOrElse(1){""}; val time=p.getOrElse(2){""}; val tz=p.getOrElse(5){"Asia/Kolkata"}
    val lat=p.getOrElse(6){""}.toDoubleOrNull(); val lon=p.getOrElse(7){""}.toDoubleOrNull()
    if(lat==null || lon==null){chartError="এই profile-এ valid latitude/longitude নেই।";return@Button}
    chartBusy=true;chartError="";chartText=""
    scope.launch {
     try {
      chartText=withContext(Dispatchers.IO) {
       val local=java.time.LocalDateTime.parse(date+"T"+time)
       val offset=java.time.ZoneId.of(tz).rules.getOffset(local).totalSeconds/60
       val payload=JSONObject().put("system","VEDIC").put("date",date).put("time",time).put("timezoneOffsetMinutes",offset).put("latitude",lat).put("longitude",lon).put("placeLabel",p.getOrElse(3){""}+", "+p.getOrElse(4){""}).put("ayanamsha","lahiri").put("nodeMode","mean").put("houseSystem","whole_sign")
       postAryaJson("/astro/birth-chart",payload).toString(2)
      }
      onChartReady(chartText)
     } catch(e:Exception){chartError=e.message?:"Chart calculation failed."}
     finally{chartBusy=false}
    }
   },modifier=Modifier.fillMaxWidth()){Text(if(chartBusy)"CALCULATING…" else "CALCULATE VEDIC BIRTH CHART")}
   if(chartError.isNotBlank()) Text(chartError,color=MaterialTheme.colorScheme.error,fontSize=11.sp)
   if(chartText.isNotBlank()) BirthChartResultPanel(chartText)
   Text("এই বাটন নির্বাচিত profile-এর Vedic chart হিসাব করে। KP calculation-এর জন্য আলাদা KP engine প্রয়োজন। জন্মসময়, স্থান ও timezone যাচাই করে ফলাফল ব্যবহার করবে।",color=Color(0xFFFFC86B),fontSize=10.sp)
  }
 }
}


@Composable private fun HealingMatrixPage(db:RecordsDb,changed:()->Unit) {
 var client by remember { mutableStateOf("") }
 var date by remember { mutableStateOf("") }
 var focus by remember { mutableStateOf("Relaxation & grounding") }
 var goal by remember { mutableStateOf("") }
 var notes by remember { mutableStateOf("") }
 var consent by remember { mutableStateOf(false) }
 var refresh by remember { mutableIntStateOf(0) }
 var selectedEntry by remember { mutableStateOf<List<String>?>(null) }
 val entries=remember(refresh){db.rows("healing_notes")}
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)) {
  if(selectedEntry!=null){
   val entry=selectedEntry!!
   OutlinedButton(onClick={selectedEntry=null}){Text("← BACK TO SESSION JOURNAL")}
   Text("SESSION DETAIL",color=Color(0xFF55D6D0),fontSize=10.sp,letterSpacing=2.sp,fontWeight=FontWeight.Bold)
   Text(entry.getOrElse(0){""},color=Color.White,fontSize=25.sp,fontWeight=FontWeight.Bold)
   CosmicPanel("SESSION OVERVIEW") {
    Text("Date: "+entry.getOrElse(1){""},color=Color.White)
    Text("Focus: "+entry.getOrElse(2){""},color=Color(0xFFE9C47A))
    Text("Participant goal: "+entry.getOrElse(3){""},color=Color.White)
    Text("Consent recorded: "+entry.getOrElse(4){""},color=Color(0xFF70D6A8))
   }
   CosmicPanel("PRACTITIONER JOURNAL") { Text(entry.getOrElse(5){""}.ifBlank{"No practitioner notes."},color=Color.White) }
   Text("Local non-clinical session record. Avoid storing sensitive medical or trauma information.",color=Color(0xFFFFC86B),fontSize=10.sp)
   return@Column
  }
  Heading("HEALING MATRIX","Consent-led session journal · Local device only")
  CosmicPanel("NEW WELLBEING SESSION","শুধু non-clinical session notes; medical diagnosis নয়") {
   F("Client / participant name *",client){client=it}
   F("Session date (YYYY-MM-DD)",date){date=it}
   Text("Session focus",color=Color(0xFF9CB1C9),fontSize=11.sp)
   listOf("Relaxation & grounding","Meditation","Pranic Healing","Chakra-oriented reflection","Spiritual mentorship","Other").forEach { item ->
    FilterChip(selected=focus==item,onClick={focus=item},label={Text(item,fontSize=10.sp)})
   }
   F("Participant-stated goal (optional)",goal){goal=it}
   F("Practitioner notes (avoid sensitive medical details)",notes){notes=it}
   Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
    Checkbox(checked=consent,onCheckedChange={consent=it})
    Text("Participant has explicitly agreed to this session note being stored on this device.",color=Color.White,fontSize=11.sp)
   }
   Button(enabled=client.isNotBlank()&&focus.isNotBlank()&&consent,onClick={
    db.add("healing_notes",ContentValues().apply {
     put("client",client.trim());put("session_date",date.trim());put("focus",focus);put("goal",goal.trim());put("consent",1);put("notes",notes.trim())
    })
    client="";date="";goal="";notes="";consent=false;refresh++;changed()
   },modifier=Modifier.fillMaxWidth()){Text("SAVE CONSENTED SESSION NOTE")}
   Text("Do not store diagnoses, medical records, trauma narratives, passwords or highly sensitive personal details here. This database is not yet encrypted with SQLCipher.",color=Color(0xFFFFC86B),fontSize=10.sp)
  }
  CosmicPanel("SESSION JOURNAL","Saved locally · Consent checkbox required") {
   if(entries.isEmpty()) Text("No session notes saved.",color=Color(0xFF9CB1C9),fontSize=11.sp)
   entries.forEach { row ->
    Column(verticalArrangement=Arrangement.spacedBy(4.dp)) {
     Text(row.getOrElse(0){""},color=Color.White,fontWeight=FontWeight.Bold)
     Text("${row.getOrElse(1){""}} · ${row.getOrElse(2){""}}",color=Color(0xFF65DDF1),fontSize=11.sp)
     TextButton(onClick={selectedEntry=row}){Text("OPEN SESSION DETAIL  ↗")}
     if(row.getOrElse(3){""}.isNotBlank()) Text("Goal: ${row[3]}",color=Color(0xFFB9CBE0),fontSize=11.sp)
     if(row.getOrElse(5){""}.isNotBlank()) Text("Notes: ${row[5]}",color=Color(0xFFB9CBE0),fontSize=11.sp)
     HorizontalDivider(color=Color(0xFF28425D))
    }
   }
  }
  CosmicPanel("SAFETY & BOUNDARIES") {
   Text("RUDRAJA records practitioner-led wellbeing sessions only. It does not diagnose, treat or cure medical or mental-health conditions. Participants may decline note storage. Never delay professional care.",color=Color(0xFFFFC86B),fontSize=11.sp)
  }
 }
}


@Composable private fun FutureSimulatorPage(db:RecordsDb,changed:()->Unit) {
 var title by remember { mutableStateOf("Base case") }
 var revenue by remember { mutableStateOf("25000") }
 var expenses by remember { mutableStateOf("15000") }
 var growth by remember { mutableStateOf("3") }
 var months by remember { mutableStateOf("12") }
 var refresh by remember { mutableIntStateOf(0) }
 val saved=remember(refresh){db.rows("future_scenarios")}
 val r=revenue.toDoubleOrNull()?:0.0
 val e=expenses.toDoubleOrNull()?:0.0
 val g=(growth.toDoubleOrNull()?:0.0).coerceIn(-50.0,100.0)/100.0
 val n=(months.toIntOrNull()?:12).coerceIn(1,60)
 val projected=(1..n).fold(0.0){sum,m->sum+(r-e)*Math.pow(1.0+g,m.toDouble()-1.0)}
 val endingRevenue=r*Math.pow(1.0+g,n.toDouble())
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)) {
  Heading("FUTURE SIMULATOR","Business scenario planner · Not a prediction or guarantee")
  CosmicPanel("CREATE A SCENARIO","নিজের অনুমান দিয়ে আয়-ব্যয়ের সম্ভাব্য হিসাব") {
   F("Scenario name",title){title=it}
   F("Starting monthly revenue ₹",revenue){revenue=it}
   F("Monthly expenses ₹",expenses){expenses=it}
   F("Assumed monthly revenue growth %",growth){growth=it}
   F("Projection months (1–60)",months){months=it}
   Text("Projection uses monthly revenue growth, fixed monthly expenses and assumes no taxes, debt, seasonality or one-off costs.",color=Color(0xFFFFC86B),fontSize=10.sp)
   Button(enabled=title.isNotBlank()&&revenue.toDoubleOrNull()!=null&&expenses.toDoubleOrNull()!=null&&growth.toDoubleOrNull()!=null&&months.toIntOrNull()!=null,onClick={
    db.add("future_scenarios",ContentValues().apply {
     put("title",title.trim());put("monthly_revenue",r);put("monthly_expenses",e);put("monthly_growth",growth.toDoubleOrNull()?:0.0);put("months",n)
    })
    refresh++;changed()
   },modifier=Modifier.fillMaxWidth()){Text("SAVE SCENARIO")}
  }
  CosmicPanel("LIVE CALCULATION","Illustrative cash operating surplus before tax and financing") {
   MetricTile("Monthly surplus", "₹%.0f".format(r-e),Color(0xFF83CFC0))
   MetricTile("Revenue in month $n", "₹%.0f".format(endingRevenue),Color(0xFF65DDF1))
   MetricTile("Cumulative projected surplus", "₹%.0f".format(projected),if(projected>=0)Color(0xFF83CFC0) else Color(0xFFFFB4A9))
   Text("This is a mathematical scenario based entirely on entered assumptions. It is not financial advice, a forecast, or a promise of income.",color=Color(0xFFFFC86B),fontSize=10.sp)
  }
  CosmicPanel("SAVED SCENARIOS","Stored on this device") {
   if(saved.isEmpty()) Text("No scenarios saved yet.",color=Color(0xFF9CB1C9),fontSize=11.sp)
   saved.forEach { row ->
    Column(verticalArrangement=Arrangement.spacedBy(3.dp)) {
     Text(row.getOrElse(0){""},color=Color.White,fontWeight=FontWeight.Bold)
     Text("Revenue ₹${row.getOrElse(1){""}} · Expenses ₹${row.getOrElse(2){""}} · Growth ${row.getOrElse(3){""}}% · ${row.getOrElse(4){""}} months",color=Color(0xFFB9CBE0),fontSize=10.sp)
     HorizontalDivider(color=Color(0xFF28425D))
    }
   }
  }
 }
}

@Composable private fun KnowledgeNexusPage(db:RecordsDb,changed:()->Unit) {
 var title by remember { mutableStateOf("") }
 var category by remember { mutableStateOf("Astrology") }
 var body by remember { mutableStateOf("") }
 var source by remember { mutableStateOf("") }
 var reviewed by remember { mutableStateOf(false) }
 var query by remember { mutableStateOf("") }
 var refresh by remember { mutableIntStateOf(0) }
 val entries=remember(refresh){db.rows("knowledge_entries")}
 val filtered=entries.filter { row -> query.isBlank() || row.any { it.contains(query,true) } }
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(12.dp)) {
  Heading("KNOWLEDGE NEXUS","Personal reference vault · Source-aware notes")
  CosmicPanel("ADD KNOWLEDGE","নিজের যাচাইকৃত নোট ও রেফারেন্স সংরক্ষণ করো") {
   F("Title *",title){title=it}
   Text("Category",color=Color(0xFF9CB1C9),fontSize=11.sp)
   listOf("Astrology","KP Astrology","Vedic Astrology","Healing Practice","Numerology","Business","Research","Other").forEach { item ->
    FilterChip(selected=category==item,onClick={category=item},label={Text(item,fontSize=10.sp)})
   }
   OutlinedTextField(value=body,onValueChange={body=it},modifier=Modifier.fillMaxWidth().heightIn(min=110.dp),label={Text("Knowledge note *")},minLines=4,maxLines=8)
   F("Source / book / URL (optional)",source){source=it}
   Row(verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
    Checkbox(checked=reviewed,onCheckedChange={reviewed=it})
    Text("I have checked this note against the cited source.",color=Color.White,fontSize=11.sp)
   }
   Button(enabled=title.isNotBlank()&&body.isNotBlank(),onClick={
    db.add("knowledge_entries",ContentValues().apply {
     put("title",title.trim());put("category",category);put("body",body.trim());put("source",source.trim());put("reviewed",if(reviewed)1 else 0)
    })
    title="";body="";source="";reviewed=false;refresh++;changed()
   },modifier=Modifier.fillMaxWidth()){Text("SAVE TO KNOWLEDGE VAULT")}
   Text("Unreviewed notes are labelled as unverified. This library does not automatically validate sources or generate citations.",color=Color(0xFFFFC86B),fontSize=10.sp)
  }
  CosmicPanel("KNOWLEDGE LIBRARY","Saved entries · stored locally") {
   OutlinedTextField(value=query,onValueChange={query=it},modifier=Modifier.fillMaxWidth(),label={Text("Search title, category, note or source")},singleLine=true)
   Text("${filtered.size} matching entries",color=Color(0xFF65DDF1),fontSize=10.sp)
   if(filtered.isEmpty()) Text("No matching knowledge entries.",color=Color(0xFF9CB1C9),fontSize=11.sp)
   filtered.forEach { row ->
    Column(verticalArrangement=Arrangement.spacedBy(5.dp)) {
     Text(row.getOrElse(0){""},color=Color.White,fontWeight=FontWeight.Bold,fontSize=15.sp)
     Row(horizontalArrangement=Arrangement.spacedBy(8.dp),verticalAlignment=androidx.compose.ui.Alignment.CenterVertically) {
      Text(row.getOrElse(1){""},color=Color(0xFF65DDF1),fontSize=10.sp)
      Text(if(row.getOrElse(4){""}=="1") "SOURCE REVIEWED" else "UNVERIFIED NOTE",color=if(row.getOrElse(4){""}=="1") Color(0xFF83CFC0) else Color(0xFFFFC86B),fontSize=9.sp)
     }
     Text(row.getOrElse(2){""},color=Color(0xFFB9CBE0),fontSize=11.sp)
     if(row.getOrElse(3){""}.isNotBlank()) Text("Source: ${row[3]}",color=Color(0xFF8EA9C8),fontSize=10.sp)
     HorizontalDivider(color=Color(0xFF28425D))
    }
   }
  }
  CosmicPanel("RESEARCH INTEGRITY") {
   Text("Keep source details with every research note. Mark a note reviewed only after checking the original reference. The app does not independently verify astrology, healing or business claims.",color=Color(0xFFFFC86B),fontSize=11.sp)
  }
 }
}

private data class CouncilAgent(val name:String,val subtitle:String,val status:String,val detail:String,val tint:Color,val action:()->Unit)

@Composable private fun MultiAgentCouncilPage(
 onAstrology:()->Unit,
 onHealing:()->Unit,
 onBusiness:()->Unit,
 onSecurity:()->Unit
) {
 var selectedAgent by remember { mutableStateOf<CouncilAgent?>(null) }
 val agents=listOf(
  CouncilAgent("ASTROLOGY INTELLIGENCE","KP · Vedic · Parashari · Jaimini","LIVE WORKSPACE","Verified calculation engines only; unfinished systems remain pending.",Color(0xFFE9C47A),onAstrology),
  CouncilAgent("PRACTICE & HEALING","Pranic practice · Session workflow","LIVE WORKSPACE","Client journey and session records are available locally.",Color(0xFFB98CFF),onHealing),
  CouncilAgent("BUSINESS & FINANCE","Clients · Leads · Revenue · Scenarios","LIVE WORKSPACE","Uses locally stored records and explicit scenario assumptions.",Color(0xFF67E4C1),onBusiness),
  CouncilAgent("PRIVACY & SECURITY","Consent · Backup · Local data","LIMITED / PENDING","Encrypted backup exists; live database encryption and production security review are pending.",Color(0xFF69BCEB),onSecurity)
 )
 Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()),verticalArrangement=Arrangement.spacedBy(14.dp)) {
  if(selectedAgent!=null) {
   val agent=selectedAgent!!
   OutlinedButton(onClick={selectedAgent=null}){Text("← BACK TO COUNCIL")}
   Text("SPECIALIST AGENT WORKSPACE",color=Color(0xFF55D6D0),fontSize=10.sp,letterSpacing=2.sp)
   Text(agent.name,color=agent.tint,fontSize=24.sp,fontWeight=FontWeight.ExtraBold)
   CosmicPanel("CAPABILITY PROFILE",agent.subtitle) {
    Text("Status: ${agent.status}",color=if(agent.status=="LIVE WORKSPACE")Color(0xFF70D6A8) else Color(0xFFFFC86B),fontWeight=FontWeight.Bold)
    Text(agent.detail,color=Color.White,fontSize=12.sp)
   }
   CosmicPanel("AVAILABLE WORKSPACE ACTION") {
    Button(onClick={agent.action();selectedAgent=null},modifier=Modifier.fillMaxWidth()){Text("OPEN CONNECTED MODULE ↗")}
    Text("This opens the existing connected module. No unimplemented agent reasoning or autonomous action is represented as live.",color=Color(0xFFFFC86B),fontSize=10.sp)
   }
   return@Column
  }
  Text("MULTI-AGENT COUNCIL",color=Color(0xFFE9C47A),fontSize=23.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=1.sp)
  Text("Specialist workspaces · Human-approved actions · Transparent capability status",color=Color(0xFF9CB1C9),fontSize=11.sp)
  Box(Modifier.fillMaxWidth().height(155.dp),contentAlignment=Alignment.Center) {
   Canvas(Modifier.fillMaxSize()) {
    val center=Offset(size.width/2,size.height/2)
    drawCircle(Color(0x2239D9F5),52.dp.toPx(),center)
    drawCircle(Color(0x8859DDF5),39.dp.toPx(),center,style=androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx()))
    for(i in 0..3) {
     val angle=Math.toRadians(i*90.0-90.0)
     val p=Offset(center.x+kotlin.math.cos(angle).toFloat()*size.width*.34f,center.y+kotlin.math.sin(angle).toFloat()*size.height*.36f)
     drawLine(Color(0x6659DDF5),center,p,strokeWidth=1.5.dp.toPx())
     drawCircle(Color(0xFFE9C47A),5.dp.toPx(),p)
    }
   }
   Column(horizontalAlignment=Alignment.CenterHorizontally) {
    Text("RUDRAJA",color=Color.White,fontWeight=FontWeight.ExtraBold,fontSize=20.sp)
    Text("COORDINATION CORE",color=Color(0xFF70E7F5),fontSize=8.sp,letterSpacing=1.5.sp)
   }
  }
  agents.forEach { a ->
   Card(Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=Color(0xFF101D32)),border=androidx.compose.foundation.BorderStroke(1.dp,a.tint.copy(alpha=.6f))) {
    Column(Modifier.padding(14.dp),verticalArrangement=Arrangement.spacedBy(7.dp)) {
     Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
      Text(a.name,color=a.tint,fontWeight=FontWeight.Bold,fontSize=13.sp)
      Text(a.status,color=if(a.status=="LIVE WORKSPACE")Color(0xFF75E2C3) else Color(0xFFFFC86B),fontSize=8.sp,fontWeight=FontWeight.Bold)
     }
     Text(a.subtitle,color=Color.White,fontSize=12.sp)
     Text(a.detail,color=Color(0xFF9CB1C9),fontSize=10.sp,lineHeight=15.sp)
     Button(onClick={selectedAgent=a},modifier=Modifier.fillMaxWidth()) { Text("OPEN AGENT WORKSPACE  ↗") }
    }
   }
  }
  Text("Council agents do not act autonomously on client records or external services. Each workspace opens its current app module; pending capabilities are labelled instead of simulated.",color=Color(0xFFFFC86B),fontSize=10.sp,lineHeight=15.sp)
 }
}


@Composable
private fun AgentProviderSetupPage() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val keyboardController = androidx.compose.ui.platform.LocalSoftwareKeyboardController.current
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    val config = remember { AgentProviderConfig(context) }
    var endpoint by remember { mutableStateOf(config.baseUrl() ?: "https://api.openai.com") }
    var model by remember { mutableStateOf(config.modelId() ?: "") }
    var apiKey by remember { mutableStateOf("") }
    var configured by remember { mutableStateOf(config.isConfigured()) }
    var message by remember { mutableStateOf("") }
    var testing by remember { mutableStateOf(false) }
    var githubToken by remember { mutableStateOf("") }
    var githubConfigured by remember { mutableStateOf(config.hasGitHubToken()) }
    var workflowBusy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("RUDRAJA · AI PROVIDER CONNECTION", color = Color(0xFFE9C47A), fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("একটি বাস্তব AI Model Provider সংযোগ করলে Agent Runtime ব্যবহার করা যাবে। API Key এই ডিভাইসের Android Keystore দিয়ে encrypt করে রাখা হবে; GitHub-এ পাঠানো হবে না।", color = Color(0xFFB4C4D8), fontSize = 12.sp)
        Text(if (configured) "Credential saved on this device" else "Provider not configured", color = if (configured) Color(0xFF55D6D0) else Color(0xFFFFC86B), fontWeight = FontWeight.SemiBold)
        OutlinedTextField(endpoint, { endpoint = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Provider base URL (HTTPS)") }, singleLine = true)
        OutlinedTextField(model, { model = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Model ID") }, singleLine = true)
        OutlinedTextField(apiKey, { apiKey = it }, modifier = Modifier.fillMaxWidth(), label = { Text("API Key") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
        Button(
            onClick = {
                try {
                    config.save(endpoint, model, apiKey)
                    apiKey = ""
                    configured = true
                    message = "Credential encrypted and saved on this device. Use TEST REAL MODEL CONNECTION to verify it."
                    focusManager.clearFocus()
                    keyboardController?.hide()
                } catch (error: Exception) {
                    message = error.message ?: "Could not save provider configuration."
                }
            },
            enabled = endpoint.startsWith("https://") && model.isNotBlank() && apiKey.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) { Text("SAVE ENCRYPTED PROVIDER SETTINGS") }
        Button(
            onClick = {
                focusManager.clearFocus()
                keyboardController?.hide()
                testing = true
                message = "Testing real provider connection…"
                scope.launch {
                    try {
                        val profile = AgentRuntimeProfile(
                            agentId = "PROVIDER-CHECK",
                            roleName = "Provider Connectivity Check",
                            department = "AI Platform",
                            systemInstructions = "Reply with a short confirmation that the model connection works.",
                            toolGrants = emptyList(),
                            providerId = "openai-compatible",
                            modelId = config.modelId(),
                            state = AgentRuntimeState.READY
                        )
                        val response = OpenAiCompatibleGateway(config).execute(
                            profile,
                            AgentExecutionRequest("provider-check", "RUDRAJA", "PROVIDER-CHECK",
                                "Reply exactly: RUDRAJA AI provider connection successful."),
                            emptyList()
                        )
                        message = "Provider connection successful. Model response received: " + response.summary.take(300)
                    } catch (error: Exception) {
                        message = "Provider connection failed: " + (error.message ?: error::class.java.simpleName).take(500)
                    } finally {
                        testing = false
                    }
                }
            },
            enabled = configured && !testing,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (testing) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color(0xFF0B1220))
                    Text("TESTING PROVIDER…")
                }
            } else Text("TEST REAL MODEL CONNECTION")
        }
        if (message.isNotBlank()) {
            val isSuccess = message.startsWith("Provider connection successful")
            val isFailure = message.startsWith("Provider connection failed")
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = when {
                    isSuccess -> Color(0xFF10352F)
                    isFailure -> Color(0xFF3A2026)
                    else -> Color(0xFF17283B)
                }),
                border = androidx.compose.foundation.BorderStroke(1.dp, when {
                    isSuccess -> Color(0xFF55D6D0)
                    isFailure -> Color(0xFFFF8A80)
                    else -> Color(0xFF42617D)
                })
            ) {
                Text(
                    message,
                    modifier = Modifier.padding(14.dp),
                    color = when {
                        isSuccess -> Color(0xFF8EF0D8)
                        isFailure -> Color(0xFFFFB4AB)
                        else -> Color(0xFFB4C4D8)
                    },
                    fontSize = 12.sp,
                    lineHeight = 18.sp
                )
            }
        }
        Text("GITHUB ACTIONS · OWNER-APPROVED CONTROLS", color = Color(0xFF55D6D0), fontWeight = FontWeight.Bold)
        Text(if (githubConfigured) "GitHub Actions token encrypted on this device" else "GitHub Actions token not configured",
            color = if (githubConfigured) Color(0xFF55D6D0) else Color(0xFFFFC86B), fontSize = 11.sp)
        OutlinedTextField(githubToken, { githubToken = it }, modifier = Modifier.fillMaxWidth(),
            label = { Text("Fine-grained GitHub token") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
        Button(enabled = githubToken.isNotBlank(), onClick = {
            try {
                config.saveGitHubToken(githubToken)
                githubToken = ""
                githubConfigured = true
                message = "GitHub token encrypted locally. Actions:write permission is required for dispatch."
                focusManager.clearFocus()
                keyboardController?.hide()
            } catch (error: Exception) { message = error.message ?: "Could not save GitHub token." }
        }, modifier = Modifier.fillMaxWidth()) { Text("SAVE ENCRYPTED GITHUB TOKEN") }
        Text("Required token access: repository Actions read/write and Metadata read. The two buttons below dispatch only the allowlisted RUDRAJA Build APK and Emulator Visual Smoke workflows on the development branch. Pressing a button is the Owner's explicit dispatch approval.",
            color = Color(0xFF8EA9C8), fontSize = 10.sp)
        Button(enabled = githubConfigured && !workflowBusy, onClick = {
            focusManager.clearFocus()
            keyboardController?.hide()
            workflowBusy = true
            scope.launch {
                try {
                    GitHubActionsControlAdapter(config).dispatchBuild()
                    message = "Build APK workflow dispatch accepted by GitHub. Refresh status in AI Workforce to verify its result."
                } catch (error: Exception) { message = "Build dispatch failed: " + (error.message ?: error::class.java.simpleName) }
                finally { workflowBusy = false }
            }
        }, modifier = Modifier.fillMaxWidth()) { Text(if (workflowBusy) "DISPATCHING…" else "OWNER APPROVE · DISPATCH ANDROID BUILD") }
        OutlinedButton(enabled = githubConfigured && !workflowBusy, onClick = {
            focusManager.clearFocus()
            keyboardController?.hide()
            workflowBusy = true
            scope.launch {
                try {
                    GitHubActionsControlAdapter(config).dispatchEmulatorSmoke()
                    message = "Emulator Visual Smoke workflow dispatch accepted by GitHub. Refresh status in AI Workforce to verify its result."
                } catch (error: Exception) { message = "Emulator dispatch failed: " + (error.message ?: error::class.java.simpleName) }
                finally { workflowBusy = false }
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("OWNER APPROVE · DISPATCH EMULATOR TEST") }
        OutlinedButton(onClick = {
            config.clearGitHubToken()
            githubToken = ""
            githubConfigured = false
            message = "GitHub token cleared from this device."
        }, modifier = Modifier.fillMaxWidth()) { Text("REMOVE GITHUB TOKEN") }
        OutlinedButton(onClick = {
            config.clear()
            apiKey = ""
            configured = false
            githubConfigured = false
            message = "All provider and GitHub credentials cleared from this device."
        }, modifier = Modifier.fillMaxWidth()) { Text("REMOVE ALL PROVIDER CREDENTIALS") }
        Text("Security note: this screen stores credentials locally using Android Keystore AES-GCM. It does not make agents active by itself. Provider connectivity, tool permissions and execution tests are separate acceptance checks.", color = Color(0xFF8EA9C8), fontSize = 11.sp)
    }
}