package com.rudraja.arya

import android.content.ContentValues
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalConfiguration

private val CosmicNavy = Color(0xFF0B1220)
private val CosmicSurface = Color(0xFF111D30)
private val CosmicGold = Color(0xFFE9C47A)
private val CosmicTeal = Color(0xFF55D6D0)
private val CosmicMuted = Color(0xFF9BAFC7)

@Composable
private fun DesignPageHeader(eyebrow: String, title: String, subtitle: String) {
    val compact = LocalConfiguration.current.screenWidthDp < 600
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Text(eyebrow.uppercase(), color = CosmicTeal, fontSize = 10.sp, letterSpacing = 1.8.sp, fontWeight = FontWeight.Bold)
        Text(title, color = Color.White, fontSize = if (compact) 22.sp else 27.sp, fontWeight = FontWeight.Bold)
        Text(subtitle, color = CosmicMuted, fontSize = 12.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun DesignGlassPanel(title: String, subtitle: String = "", content: @Composable ColumnScope.() -> Unit) {
    val compact = LocalConfiguration.current.screenWidthDp < 600
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = CosmicSurface),
        border = BorderStroke(1.dp, Color(0xFF29415B))
    ) {
        Column(Modifier.padding(if (compact) 13.dp else 18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, color = CosmicGold, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            if (subtitle.isNotBlank()) Text(subtitle, color = CosmicMuted, fontSize = 11.sp)
            content()
        }
    }
}

@Composable
private fun DesignMetric(label: String, value: String, accent: Color = CosmicTeal, modifier: Modifier = Modifier) {
    Card(modifier.widthIn(min = 126.dp), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = Color(0xFF14243A)), border = BorderStroke(1.dp, Color(0xFF29415B))) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(label.uppercase(), color = CosmicMuted, fontSize = 9.sp, letterSpacing = 1.sp)
            Text(value, color = accent, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
internal fun LeadsWorkspace(db: RecordsDb, onChanged: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var source by remember { mutableStateOf("Facebook") }
    var status by remember { mutableStateOf("New") }
    var search by remember { mutableStateOf("") }
    var stageFilter by remember { mutableStateOf("All") }
    var note by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("") }
    var refresh by remember { mutableIntStateOf(0) }
    val leads = remember(refresh) { db.leadRowsWithIds() }
    val visibleLeads = leads.filter { lead ->
        val row = lead.second
        val matchesStage = stageFilter == "All" || row.getOrNull(3) == stageFilter
        val haystack = row.take(5).joinToString(" ").lowercase()
        matchesStage && haystack.contains(search.trim().lowercase())
    }

    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        DesignPageHeader("Operator workspace · CRM", "Lead Pipeline", "নতুন enquiry থেকে follow-up—প্রতিটি lead-এর অগ্রগতি এক জায়গায় রাখো।")
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DesignMetric("Total leads", leads.size.toString(), modifier = Modifier.width(142.dp))
            DesignMetric("New", leads.count { it.second.getOrNull(3) == "New" }.toString(), CosmicGold, Modifier.width(142.dp))
            DesignMetric("Qualified", leads.count { it.second.getOrNull(3) == "Qualified" }.toString(), Color(0xFFB98CFF), Modifier.width(142.dp))
            DesignMetric("Converted", leads.count { it.second.getOrNull(3) == "Converted" }.toString(), Color(0xFF70D6A8), Modifier.width(142.dp))
        }
        DesignGlassPanel("ADD NEW LEAD", "শুধু অনুমতি-প্রাপ্ত test/demo contact information ব্যবহার করো।") {
            OutlinedTextField(name, { name = it }, label = { Text("Name") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(phone, { phone = it }, label = { Text("Phone / contact") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Facebook", "Website", "Referral", "Other").forEach { value ->
                    FilterChip(selected = source == value, onClick = { source = value }, label = { Text(value, fontSize = 10.sp) })
                }
            }
            OutlinedTextField(note, { note = it }, label = { Text("Requirement / follow-up note") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
            Button(
                onClick = {
                    if (name.isBlank()) message = "Lead name is required."
                    else {
                        val values = ContentValues().apply {
                            put("name", name.trim()); put("phone", phone.trim()); put("source", source)
                            put("status", status); put("notes", note.trim())
                        }
                        db.add("leads", values)
                        name = ""; phone = ""; note = ""; message = "Lead saved on this device."
                        refresh++; onChanged()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = name.isNotBlank()
            ) { Text("Save lead") }
            if (message.isNotBlank()) Text(message, color = CosmicTeal, fontSize = 11.sp)
        }
        DesignGlassPanel("PIPELINE · LEAD WORKSPACE", "Lead records stored locally on this device. Filter and search the saved records below.") {
            OutlinedTextField(search, { search = it }, label = { Text("Search name, phone, source or note") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("All", "New", "Contacted", "Qualified", "Converted").forEach { stage ->
                    FilterChip(selected = stageFilter == stage, onClick = { stageFilter = stage }, label = { Text(stage, fontSize = 10.sp) })
                }
            }
            Text("${visibleLeads.size} of ${leads.size} leads", color = CosmicTeal, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            if (leads.isEmpty()) Text("No leads yet. Add your first lead above.", color = CosmicMuted, fontSize = 12.sp)
            visibleLeads.forEach { entry ->
                val lead = entry.second
                Column(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(lead.getOrElse(0) { "Unnamed" }, color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text(lead.getOrElse(3) { "New" }, color = CosmicGold, fontSize = 10.sp)
                    }
                    Text("${lead.getOrElse(1) { "" }} · ${lead.getOrElse(2) { "" }}", color = CosmicMuted, fontSize = 11.sp)
                    if (lead.getOrElse(4) { "" }.isNotBlank()) Text(lead[4], color = CosmicMuted, fontSize = 11.sp)
                    var stageMenu by remember(entry.first) { mutableStateOf(false) }
                    Box {
                        OutlinedButton(onClick = { stageMenu = true }) { Text("Update stage: ${lead.getOrElse(3) { "New" }}") }
                        DropdownMenu(expanded = stageMenu, onDismissRequest = { stageMenu = false }) {
                            listOf("New", "Contacted", "Qualified", "Converted").forEach { next ->
                                DropdownMenuItem(text = { Text(next) }, onClick = {
                                    db.updateLeadStatus(entry.first, next)
                                    refresh++
                                    onChanged()
                                    stageMenu = false
                                })
                            }
                        }
                    }
                    Divider(color = Color(0xFF29415B))
                }
            }
            if (visibleLeads.isEmpty() && leads.isNotEmpty()) Text("No leads match this search or stage.", color = CosmicMuted, fontSize = 12.sp)
        }
    }
}

@Composable
internal fun AnalyticsWorkspace(db: RecordsDb) {
    val clients = remember { db.rows("clients") }
    val leads = remember { db.rows("leads") }
    val appointments = remember { db.rows("appointments") }
    val income = remember { db.sum("INCOME") }
    val expense = remember { db.sum("EXPENSE") }
    val loans = remember { db.rows("loans") }
    val outstanding = loans.sumOf { row ->
        ((row.getOrNull(1)?.toDoubleOrNull() ?: 0.0) + (row.getOrNull(2)?.toDoubleOrNull() ?: 0.0) - (row.getOrNull(4)?.toDoubleOrNull() ?: 0.0)).coerceAtLeast(0.0)
    }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        DesignPageHeader("Operator workspace · Insights", "Analytics", "তোমার local records থেকে business overview; external platform বা live market data নয়।")
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DesignMetric("Clients", clients.size.toString(), modifier = Modifier.width(142.dp))
            DesignMetric("Leads", leads.size.toString(), CosmicGold, Modifier.width(142.dp))
            DesignMetric("Sessions", appointments.size.toString(), modifier = Modifier.width(142.dp))
        }
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DesignMetric("Income", "₹%.0f".format(income), Color(0xFF70D6A8), Modifier.width(160.dp))
            DesignMetric("Expenses", "₹%.0f".format(expense), Color(0xFFFFA0A0), Modifier.width(160.dp))
        }
        DesignGlassPanel("CASH FLOW SNAPSHOT", "Based on transactions saved in this app.") {
            val net = income - expense
            Text("Net cash flow", color = CosmicMuted, fontSize = 11.sp)
            Text("₹%.2f".format(net), color = if (net >= 0) CosmicTeal else Color(0xFFFFA0A0), fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("Outstanding loan estimate: ₹%.2f".format(outstanding), color = Color.White, fontSize = 12.sp)
        }
        DesignGlassPanel("DATA QUALITY & COVERAGE") {
            Text("• Metrics include only records entered in this local app.", color = CosmicMuted, fontSize = 12.sp)
            Text("• No Facebook reach, ad spend, online bookings or payment gateway data is connected.", color = CosmicMuted, fontSize = 12.sp)
            Text("• Empty or incomplete records can change the totals; verify before making decisions.", color = CosmicMuted, fontSize = 12.sp)
        }
    }
}

@Composable
fun AutomationWorkspace() {
    var reminderRequested by remember { mutableStateOf(false) }
    var followupRequested by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        DesignPageHeader("Operator workspace · Approval centre", "Automation Centre", "Automation-এর পরিকল্পনা, অনুমতি ও execution status এক জায়গায়।")
        DesignGlassPanel("APPROVAL GATE", "কোনো automation নীরবে চালু হবে না।") {
            Text("এই build-এ নিচের automation-গুলো কেবল approval request হিসেবে দেখানো হচ্ছে। এগুলো এখনো schedule বা external action execute করে না।", color = CosmicMuted, fontSize = 12.sp)
        }
        DesignGlassPanel("DAILY BUSINESS SUMMARY", "নির্ধারিত সময়: সকাল ৯টা") {
            Text("Business, income ও project progress summary", color = Color.White, fontWeight = FontWeight.SemiBold)
            Text(if (reminderRequested) "Approval requested · Not scheduled" else "Not enabled", color = CosmicGold, fontSize = 11.sp)
            OutlinedButton(onClick = { reminderRequested = !reminderRequested }) { Text(if (reminderRequested) "Withdraw request" else "Request activation approval") }
        }
        DesignGlassPanel("LEAD FOLLOW-UP REMINDER") {
            Text("নতুন lead-এর follow-up due হলে reminder", color = Color.White, fontWeight = FontWeight.SemiBold)
            Text(if (followupRequested) "Approval requested · Not scheduled" else "Not enabled", color = CosmicGold, fontSize = 11.sp)
            OutlinedButton(onClick = { followupRequested = !followupRequested }) { Text(if (followupRequested) "Withdraw request" else "Request activation approval") }
        }
        DesignGlassPanel("AUTOMATION SAFETY") {
            Text("• No message, email, booking, payment or client notification is sent from this screen.", color = CosmicMuted, fontSize = 12.sp)
            Text("• Each schedule, connected account and consequential action requires separate approval.", color = CosmicMuted, fontSize = 12.sp)
        }
    }
}


@Composable
fun SecurityCentreWorkspace() {
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        DesignPageHeader("Operator workspace · Protection", "Security Centre", "PIN, local data protection ও অনুমোদন নীতির বর্তমান অবস্থা।")
        DesignGlassPanel("APP ACCESS", "Six-digit PIN gate") {
            Text("PIN login এই development build-এ ইচ্ছাকৃতভাবে বন্ধ রাখা হয়েছে, যাতে design ও workflow approval সহজে করা যায়।", color = Color.White, fontSize = 12.sp)
            Text("Final release-এর আগে six-digit PIN gate, foreground re-lock এবং failed-attempt lockout পুনরায় সক্রিয় করে পরীক্ষা করা হবে।", color = CosmicGold, fontSize = 11.sp)
            Text("Biometric unlock এবং independent penetration testing আলাদা verification প্রয়োজন।", color = CosmicMuted, fontSize = 11.sp)
        }
        DesignGlassPanel("LOCAL DATA PROTECTION", "Important limitation") {
            Text("Live SQLite database এখনও SQLCipher দিয়ে encrypted নয়। Encrypted backup আলাদা ফাইলের জন্য; এটি live database encryption-এর বিকল্প নয়।", color = CosmicGold, fontSize = 12.sp)
            Text("Sensitive client, medical, psychology বা payment records এখনই সংরক্ষণ কোরো না।", color = CosmicMuted, fontSize = 11.sp)
        }
        DesignGlassPanel("PERMISSION & APPROVAL") {
            Text("• External account connections require explicit approval.", color = CosmicMuted, fontSize = 12.sp)
            Text("• Messages, bookings, payments and cloud deployment remain inactive unless separately approved.", color = CosmicMuted, fontSize = 12.sp)
            Text("• Use demo data until encryption, consent, access control and audit logging are independently reviewed.", color = CosmicMuted, fontSize = 12.sp)
        }
    }
}
