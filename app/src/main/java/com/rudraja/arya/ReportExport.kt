package com.rudraja.arya

import android.graphics.Paint
import android.graphics.BitmapFactory
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class ReportLanguage(val code: String, val label: String, val native: String, val script: String)

private val reportLanguages = listOf(
    ReportLanguage("as", "Assamese", "অসমীয়া", "Bengali-Assamese"),
    ReportLanguage("bn", "Bengali", "বাংলা", "Bengali"),
    ReportLanguage("brx", "Bodo", "बड़ो", "Devanagari"),
    ReportLanguage("doi", "Dogri", "डोगरी", "Devanagari"),
    ReportLanguage("gu", "Gujarati", "ગુજરાતી", "Gujarati"),
    ReportLanguage("hi", "Hindi", "हिन्दी", "Devanagari"),
    ReportLanguage("kn", "Kannada", "ಕನ್ನಡ", "Kannada"),
    ReportLanguage("ks", "Kashmiri", "कॉशुर / کٲشُر", "Choose Devanagari or Perso-Arabic in report text"),
    ReportLanguage("kok", "Konkani", "कोंकणी", "Devanagari"),
    ReportLanguage("mai", "Maithili", "मैथिली", "Devanagari"),
    ReportLanguage("ml", "Malayalam", "മലയാളം", "Malayalam"),
    ReportLanguage("mni", "Manipuri", "মেইতেই / মণিপুরী", "Meitei Mayek or Bengali script"),
    ReportLanguage("mr", "Marathi", "मराठी", "Devanagari"),
    ReportLanguage("ne", "Nepali", "नेपाली", "Devanagari"),
    ReportLanguage("or", "Odia", "ଓଡ଼ିଆ", "Odia"),
    ReportLanguage("pa", "Punjabi", "ਪੰਜਾਬੀ", "Gurmukhi"),
    ReportLanguage("sa", "Sanskrit", "संस्कृतम्", "Devanagari"),
    ReportLanguage("sat", "Santali", "ᱥᱟᱱᱛᱟᱲᱤ", "Ol Chiki"),
    ReportLanguage("sd", "Sindhi", "सिन्धी / سنڌي", "Choose Devanagari or Perso-Arabic in report text"),
    ReportLanguage("ta", "Tamil", "தமிழ்", "Tamil"),
    ReportLanguage("te", "Telugu", "తెలుగు", "Telugu"),
    ReportLanguage("ur", "Urdu", "اُردُو", "Perso-Arabic, right-to-left")
)

private data class ReportSection(val key: String, val prompt: String)

private val detailedReportSections = listOf(
    ReportSection("Executive Summary", "মূল সিদ্ধান্ত, প্রধান শক্তি, চ্যালেঞ্জ ও রিপোর্টের সারাংশ লিখুন।"),
    ReportSection("Birth Details & Calculation Settings", "জন্মতারিখ, সঠিক/আনুমানিক সময়, স্থান, অক্ষাংশ-দ্রাঘিমাংশ, টাইমজোন, আয়নাংশ, node mode, house system ও ব্যবহৃত সফটওয়্যার/এফেমেরিস লিখুন।"),
    ReportSection("Planetary Positions & Chart Data", "D1/Rashi-তে প্রতিটি গ্রহের রাশি, ডিগ্রি, ভাব, নক্ষত্র, পদ, বক্রী/অস্ত অবস্থা; লগ্ন, চন্দ্র, সূর্য এবং প্রয়োজনীয় chart table লিখুন।"),
    ReportSection("House & Lord Analysis", "১২টি ভাবের cusp/রাশি, ভাবপতি, অবস্থান, দৃষ্টি, যোগসূত্র, house strength এবং বিশ্লেষণের যুক্তি লিখুন।"),
    ReportSection("Nakshatra & Divisional Charts", "নক্ষত্র-পদ, D9/Navamsa, D10/Dasamsa এবং প্রয়োজনে অন্যান্য divisional chart-এর placement ও ব্যাখ্যা লিখুন।"),
    ReportSection("KP Astrology Analysis", "প্রযোজ্য হলে cusp sub-lord, star lord, significators, ruling planets, 4-fold significator chain এবং event promise-এর যুক্তি লিখুন। Vedic রিপোর্টে অপ্রযোজ্য হলে N/A দিন।"),
    ReportSection("Parashari & Jaimini Analysis", "Parashari graha drishti, yoga, karaka, এবং Jaimini rashi drishti, chara karaka, arudha/upapada (যদি যাচাই করা থাকে) আলাদা করে লিখুন।"),
    ReportSection("Vimshottari Dasha & Timing", "জন্মের সময়ের dasha balance, Mahadasha, Antardasha, Pratyantardasha, তারিখসীমা এবং timing rationale লিখুন।"),
    ReportSection("Transit Analysis", "রিপোর্টের সময়কাল, শনি/বৃহস্পতি/রাহু-কেতু/অন্যান্য গুরুত্বপূর্ণ transit, natal reference, তারিখ ও প্রভাবের যুক্তি লিখুন।"),
    ReportSection("Life-Area Findings", "Career, business, income, finance, education, relationship, family, property, travel এবং wellbeing—প্রতিটি ক্ষেত্রে আলাদা পর্যবেক্ষণ, সহায়ক/চ্যালেঞ্জিং কারণ ও সময়কাল লিখুন।"),
    ReportSection("Recommendations & Practical Guidance", "ঐতিহ্যগত উপায়/আচরণগত পরামর্শ, করণীয়, সতর্কতা এবং বাস্তব পদক্ষেপ লিখুন। কোনো নিশ্চিত ফল বা চিকিৎসা-দাবি করবেন না।"),
    ReportSection("Sources, Cross-Checks & Limitations", "ব্যবহৃত গ্রন্থ/সংস্করণ/অধ্যায়/শ্লোক বা reference software, independent comparison, unresolved differences, assumptions ও missing data লিখুন।")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReportExportPage(initialChartJson: String = "", db: RecordsDb, changed: () -> Unit) {
    val context = LocalContext.current
    var selected by remember { mutableStateOf(reportLanguages.first { it.code == "bn" }) }
    var expanded by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("বিস্তারিত জ্যোতিষ পরামর্শ রিপোর্ট") }
    var clientName by remember { mutableStateOf("") }
    var contactPhone by remember { mutableStateOf("") }
    var birthDate by remember { mutableStateOf("") }
    var birthTime by remember { mutableStateOf("") }
    var birthPlace by remember { mutableStateOf("") }
    var reportType by remember { mutableStateOf("Vedic Astrology") }
    val sectionValues = remember { mutableStateMapOf<String, String>() }
    var status by remember { mutableStateOf("") }
    var archiveRefresh by remember { mutableIntStateOf(0) }
    var openReport by remember { mutableStateOf<List<String>?>(null) }
    var previewOpen by remember { mutableStateOf(false) }
    val archivedReports = remember(archiveRefresh) { db.savedReports() }

    LaunchedEffect(initialChartJson) {
        if (initialChartJson.isNotBlank()) {
            runCatching {
                val chart = org.json.JSONObject(initialChartJson)
                birthDate = chart.optString("birthLocal").substringBefore("T")
                birthTime = chart.optString("birthLocal").substringAfter("T", "")
                birthPlace = chart.optString("placeLabel")
                reportType = chart.optString("system", "VEDIC") + " Astrology"
                sectionValues["Birth Details & Calculation Settings"] =
                    "Birth local: ${chart.optString("birthLocal")}\nUTC: ${chart.optString("birthUtc")}\nLatitude: ${chart.optDouble("latitude")}\nLongitude: ${chart.optDouble("longitude")}\nAyanamsha: ${chart.optString("ayanamsha")}\nHouse system: ${chart.optString("houseSystem")}\nNode mode: ${chart.optString("nodeMode")}\nEngine: ${chart.optString("engine")} ${chart.optString("engineVersion")}"
                val planets = chart.optJSONObject("planets")
                val vedic = chart.optJSONObject("vedic")
                val positions = buildString {
                    appendLine("Ascendant: ${chart.optJSONObject("ascendant")?.toString(2) ?: "Not available"}")
                    if (planets != null) {
                        planets.keys().forEach { key -> appendLine("$key: ${planets.optJSONObject(key)?.toString(2) ?: "Not available"}") }
                    }
                    appendLine("House cusps: ${chart.optJSONObject("houseCusps")?.toString(2) ?: "Not available"}")
                    appendLine("Planet houses: ${chart.optJSONObject("planetHouse")?.toString(2) ?: "Not available"}")
                }
                sectionValues["Planetary Positions & Chart Data"] = positions

                if (vedic != null) {
                    val nakshatraPlanets = vedic.optJSONObject("planets")
                    val d1Nakshatra = buildString {
                        appendLine("D1 NAKSHATRA / PADA DETAILS:")
                        if (nakshatraPlanets != null) nakshatraPlanets.keys().forEach { key ->
                            val item = nakshatraPlanets.optJSONObject(key)
                            appendLine("$key | Rashi: ${item?.optString("rashi", "Not supplied")} | Nakshatra: ${item?.optJSONObject("nakshatra")?.optString("name", "Not supplied")} | Pada: ${item?.optJSONObject("nakshatra")?.optInt("pada", 0)}")
                        }
                    }
                    sectionValues["Planetary Positions & Chart Data"] = positions + "\n" + d1Nakshatra
                }

                if (vedic != null) {
                    val vargaPlanets = vedic.optJSONObject("planets")
                    val vargaText = buildString {
                        appendLine("D9 NAVAMSA ASCENDANT: ${vedic.optJSONObject("ascendantVarga")?.optJSONObject("d9")?.toString(2) ?: "Not supplied"}")
                        appendLine("D10 DASHAMSHA ASCENDANT: ${vedic.optJSONObject("ascendantVarga")?.optJSONObject("d10")?.toString(2) ?: "Not supplied"}")
                        appendLine("PLANETARY D9 / D10 PLACEMENTS:")
                        if (vargaPlanets != null) vargaPlanets.keys().forEach { key ->
                            val item = vargaPlanets.optJSONObject(key)
                            appendLine("$key | D9: ${item?.optJSONObject("d9")?.toString(2) ?: "Not supplied"} | D10: ${item?.optJSONObject("d10")?.toString(2) ?: "Not supplied"}")
                        }
                        val signOrder = listOf("Aries","Taurus","Gemini","Cancer","Leo","Virgo","Libra","Scorpio","Sagittarius","Capricorn","Aquarius","Pisces")
                        listOf("D9" to "d9", "D10" to "d10").forEach { (label, key) ->
                            val ascSign = vedic.optJSONObject("ascendantVarga")?.optJSONObject(key)?.optString("sign", "").orEmpty()
                            val ascIndex = signOrder.indexOf(ascSign)
                            appendLine("$label WHOLE-SIGN HOUSE MAPPING FROM $label ASCENDANT:")
                            if (ascIndex >= 0 && vargaPlanets != null) {
                                val houseMap = mutableMapOf<String, Int>()
                                val iterator = vargaPlanets.keys()
                                while (iterator.hasNext()) {
                                    val planet = iterator.next()
                                    val sign = vargaPlanets.optJSONObject(planet)?.optJSONObject(key)?.optString("sign", "").orEmpty()
                                    val index = signOrder.indexOf(sign)
                                    if (index >= 0) houseMap[planet] = ((index - ascIndex + 12) % 12) + 1
                                }
                                houseMap.toSortedMap().forEach { (planet, house) -> appendLine("$planet: H$house") }
                            } else appendLine("Not calculated: $label Ascendant or placements unavailable.")
                        }
                    }
                    sectionValues["Nakshatra & Divisional Charts"] = vargaText
                }
                val kp = chart.optJSONObject("kp")
                if (kp != null) {
                    val kpPlanets = kp.optJSONObject("planets")
                    val kpCusps = kp.optJSONObject("cusps")
                    val kpText = buildString {
                        appendLine("KP PLANET STAR / SUB / SUB-SUB LORDS:")
                        if (kpPlanets != null) kpPlanets.keys().forEach { key ->
                            val item = kpPlanets.optJSONObject(key)
                            appendLine("$key | Star: ${item?.optString("starLord", "Not supplied")} | Sub: ${item?.optString("subLord", "Not supplied")} | Sub-sub: ${item?.optString("subSubLord", "Not supplied")} | Significator data: ${item?.optString("sign", "Not supplied")}")
                        }
                        appendLine()
                        appendLine("KP CUSP STAR / SUB / SUB-SUB LORDS:")
                        if (kpCusps != null) {
                            val cuspKeys = mutableListOf<String>()
                            val cuspIterator = kpCusps.keys()
                            while (cuspIterator.hasNext()) cuspKeys.add(cuspIterator.next())
                            cuspKeys.sortedBy { it.toIntOrNull() ?: 99 }.forEach { key ->
                                val item = kpCusps.optJSONObject(key)
                                appendLine("Cusp $key | Longitude: ${item?.optDouble("longitude")} | Star: ${item?.optString("starLord", "Not supplied")} | Sub: ${item?.optString("subLord", "Not supplied")} | Sub-sub: ${item?.optString("subSubLord", "Not supplied")}")
                            }
                        }
                        appendLine()
                        appendLine("KP house occupancy is based on Placidus cusp intervals; confirm cusp proximity and practitioner convention before event judgement.")
                        appendLine("BASIC KP OCCUPANCY / OWNERSHIP / STAR-LORD LINKS:")
                        val significators = kp.optJSONObject("significators")
                        if (significators != null) {
                            val keys = mutableListOf<String>()
                            val iterator = significators.keys()
                            while (iterator.hasNext()) keys.add(iterator.next())
                            keys.sorted().forEach { key ->
                                val item = significators.optJSONObject(key)
                                appendLine("$key | Occupies: ${item?.optJSONArray("occupies")} | Owns: ${item?.optJSONArray("owns")} | Star lord: ${item?.optString("starLord")} | Star occupies: ${item?.optJSONArray("starLordOccupies")} | Star owns: ${item?.optJSONArray("starLordOwns")}")
                            }
                        }
                        appendLine("This is a basic transparent linkage table, not the complete four-step KP significator algorithm.")
                        appendLine("Ruling planets, event promise judgement and timing validation remain PENDING; do not infer them from this table.")
                    }
                    sectionValues["KP Astrology Analysis"] = kpText
                }
                sectionValues["Vimshottari Dasha & Timing"] =
                    chart.optJSONObject("dasha")?.toString(2) ?: "Dasha data not supplied by engine."
                sectionValues["Sources, Cross-Checks & Limitations"] =
                    "Engine: ${chart.optString("engine")} ${chart.optString("engineVersion")}\nStatus: ${chart.optString("calculationStatus")}\nAyanamsha: ${chart.optString("ayanamsha")}\nHouse system: ${chart.optString("houseSystem")}\nPractitioner cross-check is required; this is not an independently verified result."
                status = "Birth chart data imported. Complete the interpretation sections before exporting."
            }.onFailure { status = "Could not import chart data: ${it.message}" }
        }
    }

    val completedSections = detailedReportSections.count { sectionValues[it.key]?.isNotBlank() == true }
    val completionRatio = completedSections.toFloat() / detailedReportSections.size.toFloat()

    val completeReport = buildString {
        appendLine("REPORT TYPE: $reportType")
        appendLine("CLIENT: $clientName")
        if (contactPhone.isNotBlank()) appendLine("CONTACT: $contactPhone")
        appendLine("DATE OF BIRTH: $birthDate")
        appendLine("TIME OF BIRTH: $birthTime")
        appendLine("PLACE OF BIRTH: $birthPlace")
        appendLine("REPORT LANGUAGE: ${selected.label} (${selected.native})")
        appendLine()
        detailedReportSections.forEach { section ->
            appendLine(section.key.uppercase())
            appendLine(sectionValues[section.key]?.trim().orEmpty().ifBlank { "Not supplied / not assessed." })
            appendLine()
        }
        appendLine("IMPORTANT NOTE")
        appendLine("Astrological interpretations are traditional and not guaranteed outcomes. Verify birth data, calculation settings, source references and practitioner judgement before sharing.")
    }

    val createPdf = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                exportTextPdf(context, uri, title, completeReport, selected)
                status = "Detailed PDF saved. Review all chart data, references and pages before sharing."
            } catch (error: Exception) {
                status = "PDF export failed: ${error.message ?: "Unknown error"}"
            }
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Detailed Astrology & Numerology Report", color = Color(0xFFE5C98E), fontSize = 21.sp)
        Text("প্রতিটি বিভাগে বিস্তারিত তথ্য লিখে পূর্ণাঙ্গ রিপোর্ট তৈরি করো। ফাঁকা বিভাগ PDF-এ Not supplied / not assessed হিসেবে থাকবে—কোনও তথ্য বানিয়ে যোগ হবে না।", color = Color.LightGray)
        Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF111D30))) {
            Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("REPORT COMPLETENESS", color = Color(0xFFE9C47A), fontSize = 11.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    Text("$completedSections / ${detailedReportSections.size} sections", color = Color(0xFF55D6D0), fontSize = 11.sp)
                }
                LinearProgressIndicator(progress = { completionRatio }, modifier = Modifier.fillMaxWidth(), color = Color(0xFF55D6D0), trackColor = Color(0xFF29415B))
                Text("Only populated sections count as completed. Missing chart values and interpretation are never auto-invented.", color = Color(0xFF9BAFC7), fontSize = 10.sp)
            }
        }
        ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }) {
            OutlinedTextField(
                value = "${selected.label} — ${selected.native}",
                onValueChange = {},
                readOnly = true,
                label = { Text("Report language") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                reportLanguages.forEach { language ->
                    DropdownMenuItem(
                        text = { Text("${language.label} — ${language.native}") },
                        onClick = { selected = language; expanded = false }
                    )
                }
            }
        }
        Text("Script: ${selected.script}", color = Color.LightGray, fontSize = 12.sp)
        OutlinedTextField(title, { title = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Report title") }, singleLine = true)
        OutlinedTextField(reportType, { reportType = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Report type / system") }, singleLine = true)
        OutlinedTextField(clientName, { clientName = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Client name or code") }, singleLine = true)
        OutlinedTextField(contactPhone, { contactPhone = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Contact phone (optional)") }, singleLine = true)
        OutlinedTextField(birthDate, { birthDate = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Date of birth") }, singleLine = true)
        OutlinedTextField(birthTime, { birthTime = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Time of birth (exact / approximate)") }, singleLine = true)
        OutlinedTextField(birthPlace, { birthPlace = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Birth place") }, singleLine = true)

        detailedReportSections.forEach { section ->
            ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF17243A))) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(section.key, color = Color(0xFFE5C98E), fontSize = 15.sp)
                    Text(section.prompt, color = Color.LightGray, fontSize = 11.sp)
                    OutlinedTextField(
                        value = sectionValues[section.key] ?: "",
                        onValueChange = { sectionValues[section.key] = it },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
                        label = { Text("Detailed findings") },
                        minLines = 4
                    )
                }
            }
        }

        Button(
            enabled = title.isNotBlank() && detailedReportSections.any { !sectionValues[it.key].isNullOrBlank() },
            onClick = {
                val id = db.add("reports", android.content.ContentValues().apply {
                    put("title", title.trim())
                    put("client", clientName.trim())
                    put("language", selected.code)
                    put("report_type", reportType.trim())
                    put("body", completeReport)
                })
                if (id > 0L) {
                    archiveRefresh++
                    changed()
                    status = "Report saved in local archive (ID $id)."
                } else status = "Could not save report to local database."
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Save report to Client Archive") }

        CosmicPanel("SAVED REPORT ARCHIVE", "Local device storage · newest first") {
            if (archivedReports.isEmpty()) Text("No saved reports yet.", color = Color.LightGray, fontSize = 11.sp)
            archivedReports.forEach { item ->
                ElevatedCard(colors = CardDefaults.elevatedCardColors(containerColor = Color(0xFF17243A))) {
                    Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(item.getOrElse(1) { "Untitled report" }, color = Color(0xFFE5C98E), fontSize = 14.sp)
                        Text("Client: ${item.getOrElse(2) { "" }} · ${item.getOrElse(3) { "" }} · ${item.getOrElse(6) { "" }}", color = Color.LightGray, fontSize = 10.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { openReport = item }) { Text("Open") }
                            OutlinedButton(onClick = {
                                db.deleteReport(item.getOrElse(0) { "0" }.toLongOrNull() ?: 0L)
                                archiveRefresh++
                                changed()
                            }) { Text("Delete") }
                        }
                    }
                }
            }
        }
        openReport?.let { item ->
            CosmicPanel("ARCHIVED REPORT") {
                Text(item.getOrElse(1) { "" }, color = Color(0xFFE5C98E), fontSize = 14.sp)
                Text("Client: ${item.getOrElse(2) { "" }} · Language: ${item.getOrElse(3) { "" }}", color = Color.LightGray, fontSize = 11.sp)
                Text(item.getOrElse(5) { "" }, color = Color.White, fontSize = 11.sp)
                OutlinedButton(onClick = { openReport = null }) { Text("Close report") }
            }
        }

        OutlinedButton(
            enabled = title.isNotBlank(),
            onClick = { previewOpen = true },
            modifier = Modifier.fillMaxWidth()
        ) { Text("OPEN REPORT PREVIEW  ↗") }

        if (previewOpen) AlertDialog(
            onDismissRequest = { previewOpen = false },
            title = { Text("REPORT PREVIEW · ${selected.label}") },
            text = { Column(Modifier.heightIn(max = 520.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(title, color = Color(0xFFE5C98E))
                Text("Client: $clientName · $reportType", color = Color.LightGray, fontSize = 11.sp)
                detailedReportSections.forEach { section ->
                    Text(section.key, color = Color(0xFFE5C98E), fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                    Text(sectionValues[section.key]?.ifBlank { "Not supplied / not assessed." } ?: "Not supplied / not assessed.", color = Color.White, fontSize = 11.sp)
                }
            } },
            confirmButton = { TextButton(onClick = { previewOpen = false }) { Text("CLOSE PREVIEW") } }
        )

        Button(
            enabled = title.isNotBlank() && detailedReportSections.any { !sectionValues[it.key].isNullOrBlank() },
            onClick = {
                val safeName = selected.code + "-rudraja-detailed-report-" +
                    SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date()) + ".pdf"
                createPdf.launch(safeName)
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Export detailed PDF") }
        if (status.isNotBlank()) Text(status, color = Color(0xFF83CFC0))
        Text(
            "Structured practitioner report. The packaged brand mark is provisional until the exact saved original is integrated. Automatic translation is not provided. Bengali shaping, embedded font coverage and RTL layout require device-rendered PDF QA before client delivery.",
            color = Color(0xFFFFD18B),
            fontSize = 11.sp
        )
    }
}

/**
 * Builds PDF page ranges from complete shaped-text lines. The returned ranges are
 * half-open vertical intervals [startTop, endTop), preserving line boundaries.
 * A single line taller than the available page body fails explicitly rather than
 * silently overflowing into the footer or being clipped.
 */
internal fun paginatePdfLines(
    lineTops: List<Int>,
    lineBottoms: List<Int>,
    maxPageHeight: Float
): List<Pair<Int, Int>> {
    require(maxPageHeight.isFinite() && maxPageHeight > 0f) {
        "maxPageHeight must be a finite positive value."
    }
    require(lineTops.size == lineBottoms.size) {
        "lineTops and lineBottoms must contain the same number of lines."
    }
    if (lineTops.isEmpty()) return listOf(0 to 0)
    lineTops.indices.forEach { index ->
        require(lineBottoms[index] > lineTops[index]) { "Each line must have positive height." }
        if (index > 0) {
            require(lineTops[index] >= lineTops[index - 1] &&
                lineBottoms[index] >= lineBottoms[index - 1]
            ) { "Line bounds must be ordered." }
        }
    }

    val ranges = mutableListOf<Pair<Int, Int>>()
    var firstLine = 0
    while (firstLine < lineTops.size) {
        val startTop = lineTops[firstLine]
        var nextLine = firstLine
        while (nextLine < lineTops.size &&
            lineBottoms[nextLine] - startTop <= maxPageHeight
        ) {
            nextLine++
        }
        require(nextLine > firstLine) {
            "A shaped text line exceeds the available PDF page body height."
        }
        val endTop = if (nextLine == lineTops.size) {
            lineBottoms.last()
        } else {
            lineTops[nextLine]
        }
        ranges += startTop to endTop
        firstLine = nextLine
    }
    return ranges
}

private fun exportTextPdf(
    context: android.content.Context,
    destination: Uri,
    title: String,
    body: String,
    language: ReportLanguage
) {
    val document = PdfDocument()
    val pageWidth = 595
    val pageHeight = 842
    val margin = 44f
    val contentWidth = (pageWidth - margin * 2).toInt()

    val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(48, 58, 75)
        textSize = 19f
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(35, 42, 54)
        textSize = 11.5f
        typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    }
    val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.DKGRAY
        textSize = 8.5f
        typeface = Typeface.create("sans-serif", Typeface.NORMAL)
    }

    val titleLayout = StaticLayout.Builder.obtain(title, 0, title.length, titlePaint, contentWidth)
        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
        .setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_LTR)
        .setIncludePad(true)
        .build()
    val bodyLayout = StaticLayout.Builder.obtain(body, 0, body.length, bodyPaint, contentWidth)
        .setAlignment(Layout.Alignment.ALIGN_NORMAL)
        .setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_LTR)
        .setIncludePad(true)
        .setLineSpacing(3f, 1.12f)
        .build()

    val topOfBody = margin + titleLayout.height + 38f
    val bodyHeightPerPage = pageHeight - topOfBody - margin

    // Split only at StaticLayout line boundaries so Bengali conjuncts and other
    // shaped text runs are never cut by an arbitrary pixel-based page boundary.
    val pageRanges = paginatePdfLines(
        lineTops = (0 until bodyLayout.lineCount).map(bodyLayout::getLineTop),
        lineBottoms = (0 until bodyLayout.lineCount).map(bodyLayout::getLineBottom),
        maxPageHeight = bodyHeightPerPage
    )
    val pageCount = pageRanges.size
    // Keep the logo boundary outside the drawing try block for later cover layout.
    var coverLogoBottom = 0f

    try {
        // Premium white-and-gold cover using the currently packaged RUDRAJA brand-mark resource. Exact saved-original asset replacement remains a release gate.
        val coverInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val cover = document.startPage(coverInfo)
        val coverCanvas = cover.canvas
        val paper = android.graphics.Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.WHITE }
        val gold = android.graphics.Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.rgb(181, 139, 57); style = Paint.Style.STROKE; strokeWidth = 1.4f }
        val goldFill = android.graphics.Paint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.rgb(151, 111, 43); textSize = 10f; letterSpacing = 2f; typeface = Typeface.create("serif", Typeface.BOLD) }
        val coverTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.rgb(35, 45, 61); textSize = 27f; typeface = Typeface.create("serif", Typeface.BOLD) }
        val coverSubPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply { color = android.graphics.Color.rgb(100, 108, 119); textSize = 12f; typeface = Typeface.create("sans-serif", Typeface.NORMAL) }
        coverCanvas.drawRect(0f, 0f, pageWidth.toFloat(), pageHeight.toFloat(), paper)
        coverCanvas.drawRoundRect(RectF(24f, 24f, pageWidth - 24f, pageHeight - 24f), 10f, 10f, gold)
        val originalLogo = BitmapFactory.decodeResource(context.resources, R.drawable.rudraja_logo)
            ?: throw IllegalStateException("RUDRAJA logo resource could not be decoded.")
        val logoWidth = 190f
        val logoHeight = logoWidth * originalLogo.height / originalLogo.width.toFloat()
        val logoLeft = (pageWidth - logoWidth) / 2f
        val logoTop = 88f
        coverLogoBottom = logoTop + logoHeight
        try {
            coverCanvas.drawBitmap(
                originalLogo,
                null,
                RectF(logoLeft, logoTop, logoLeft + logoWidth, coverLogoBottom),
                Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            )
        } finally {
            originalLogo.recycle()
        }
        // Keep the divider and title below the full logo bounds. The previous
        // fixed y=255 divider/title positions crossed the portrait artwork.
        val coverTitleTop = coverLogoBottom + 48f
        coverCanvas.drawLine(margin, coverLogoBottom + 22f, pageWidth - margin, coverLogoBottom + 22f, gold)
        val coverTitle = StaticLayout.Builder.obtain(title, 0, title.length, coverTitlePaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_LTR)
            .setIncludePad(true)
            .build()
        coverCanvas.save()
        coverCanvas.translate(margin, coverTitleTop)
        coverTitle.draw(coverCanvas)
        coverCanvas.restore()
        val subtitle = "${language.label} · ${language.native}"
        val subtitleLayout = StaticLayout.Builder.obtain(subtitle, 0, subtitle.length, coverSubPaint, contentWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setTextDirection(TextDirectionHeuristics.FIRSTSTRONG_LTR)
            .setIncludePad(true)
            .build()
        coverCanvas.save()
        coverCanvas.translate(margin, coverTitleTop + coverTitle.height + 18f)
        subtitleLayout.draw(coverCanvas)
        coverCanvas.restore()
        val coverMeta = "${body.lineSequence().firstOrNull { it.startsWith("CLIENT:") } ?: "CLIENT:"}"
        coverCanvas.drawText(coverMeta.take(72), margin, 690f, metaPaint)
        coverCanvas.drawText("Prepared with RUDRAJA", margin, 770f, metaPaint)
        document.finishPage(cover)

        pageRanges.forEachIndexed { pageNumber, (startTop, endTop) ->
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber + 2).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas
            canvas.drawText("RUDRAJA · ${language.label} (${language.native})", margin, 27f, metaPaint)
            canvas.save()
            canvas.translate(margin, margin)
            titleLayout.draw(canvas)
            canvas.restore()

            canvas.save()
            canvas.translate(margin, topOfBody - startTop)
            canvas.clipRect(0f, 0f, contentWidth.toFloat(), (endTop - startTop).toFloat())
            bodyLayout.draw(canvas)
            canvas.restore()

            canvas.drawText("Page ${pageNumber + 2} of ${pageCount + 1}", margin, pageHeight - 20f, metaPaint)
            document.finishPage(page)
        }
        context.contentResolver.openOutputStream(destination)?.use { output ->
            document.writeTo(output)
        } ?: throw IllegalStateException("Could not open the selected document location.")
    } finally {
        document.close()
    }
}
