package com.rudraja.arya

import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ReportExportPage() {
    val context = LocalContext.current
    var selected by remember { mutableStateOf(reportLanguages.first { it.code == "bn" }) }
    var expanded by remember { mutableStateOf(false) }
    var title by remember { mutableStateOf("পরামর্শ রিপোর্ট") }
    var body by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    val createPdf = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                exportTextPdf(context, uri, title, body, selected)
                status = "PDF saved. Please review every page and script before sharing."
            } catch (error: Exception) {
                status = "PDF export failed: ${error.message ?: "Unknown error"}"
            }
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Multilingual PDF Report", color = Color(0xFFE5C98E), fontSize = 21.sp)
        Text("ভারতের ২২টি নির্ধারিত ভাষার মধ্যে রিপোর্টের ভাষা বেছে নাও। রিপোর্টের লেখা তুমি এখানে পেস্ট বা লিখতে পারবে।", color = Color.LightGray)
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
        OutlinedTextField(
            body,
            { body = it },
            modifier = Modifier.fillMaxWidth().heightIn(min = 220.dp),
            label = { Text("Report content") },
            minLines = 10
        )
        Button(
            enabled = title.isNotBlank() && body.isNotBlank(),
            onClick = {
                val safeName = selected.code + "-arya-report-" +
                    SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date()) + ".pdf"
                createPdf.launch(safeName)
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Export PDF") }
        if (status.isNotBlank()) Text(status, color = Color(0xFF83CFC0))
        Text(
            "Important: this first local export uses Android system font fallback. Dedicated font embedding, complex-script shaping and right-to-left Urdu/Kashmiri/Sindhi QA are still pending. Check the PDF before client delivery.",
            color = Color(0xFFFFD18B),
            fontSize = 11.sp
        )
    }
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

    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.rgb(48, 58, 75)
        textSize = 19f
        typeface = Typeface.create("sans-serif", Typeface.BOLD)
    }
    val bodyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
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
    val pageCount = maxOf(1, kotlin.math.ceil(bodyLayout.height / bodyHeightPerPage).toInt())

    try {
        for (pageNumber in 0 until pageCount) {
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber + 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas
            canvas.drawText("ARYA AI · ${language.label} (${language.native})", margin, 27f, metaPaint)
            canvas.save()
            canvas.translate(margin, margin)
            titleLayout.draw(canvas)
            canvas.restore()

            canvas.save()
            canvas.translate(margin, topOfBody - pageNumber * bodyHeightPerPage)
            canvas.clipRect(0f, pageNumber * bodyHeightPerPage, contentWidth.toFloat(), (pageNumber + 1) * bodyHeightPerPage)
            bodyLayout.draw(canvas)
            canvas.restore()

            canvas.drawText("Page ${pageNumber + 1} of $pageCount", margin, pageHeight - 20f, metaPaint)
            document.finishPage(page)
        }
        context.contentResolver.openOutputStream(destination)?.use { output ->
            document.writeTo(output)
        } ?: throw IllegalStateException("Could not open the selected document location.")
    } finally {
        document.close()
    }
}
