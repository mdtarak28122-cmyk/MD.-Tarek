package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.ResultCalculator
import com.example.domain.StudentExamResult
import com.example.pdf.MarksheetPdfGenerator
import com.example.ui.components.DropdownSelector
import com.example.ui.components.GradeBadge
import com.example.ui.theme.StatusFail
import com.example.ui.theme.StatusFailContainer
import com.example.ui.theme.StatusPass
import com.example.ui.theme.StatusPassContainer
import com.example.viewmodel.SchoolDataSnapshot

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarksheetScreen(
  studentId: Long,
  initialExamId: Long?,
  data: SchoolDataSnapshot,
  computeResult: (examId: Long, studentId: Long) -> StudentExamResult?,
  onBack: () -> Unit,
  onMessage: (String) -> Unit,
) {
  BackHandler(onBack = onBack)
  val context = LocalContext.current

  var selectedExamId by rememberSaveable {
    mutableStateOf(initialExamId ?: data.exams.firstOrNull()?.id ?: 0L)
  }
  val activeExam = data.exams.firstOrNull { it.id == selectedExamId } ?: data.exams.firstOrNull()
  val student = data.students.firstOrNull { it.id == studentId }
  val schoolClass = student?.let { s -> data.classes.firstOrNull { it.id == s.classId } }
  val result = remember(activeExam?.id, studentId, data) {
    if (activeExam == null) null else computeResult(activeExam.id, studentId)
  }

  LaunchedEffect(activeExam?.id) {
    if (activeExam != null && selectedExamId != activeExam.id) selectedExamId = activeExam.id
  }

  var pendingBytes by remember { mutableStateOf<ByteArray?>(null) }
  val createPdfLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/pdf"),
  ) { uri ->
    val bytes = pendingBytes
    if (uri != null && bytes != null) {
      MarksheetPdfGenerator.writeBytesToUri(context, uri, bytes).fold(
        onSuccess = { onMessage("মার্কশিট PDF সংরক্ষিত হয়েছে") },
        onFailure = { onMessage(it.message ?: "PDF সংরক্ষণে সমস্যা হয়েছে") },
      )
    }
    pendingBytes = null
  }

  fun generateBytes(): ByteArray? {
    if (activeExam == null || result == null) return null
    return MarksheetPdfGenerator.buildMarksheetPdfBytes(
      context = context,
      settings = data.settings,
      schoolClass = schoolClass,
      exam = activeExam,
      result = result,
    )
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = { Text("মার্কশিট ও ট্রান্সক্রিপ্ট", fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "পেছনে")
          }
        },
        actions = {
          if (activeExam != null && result != null) {
            IconButton(
              onClick = {
                val bytes = generateBytes() ?: return@IconButton
                MarksheetPdfGenerator.printPdf(
                  context = context,
                  jobName = "Marksheet_${result.student.rollNumber}",
                  bytes = bytes,
                )
              },
              modifier = Modifier.testTag("print_marksheet_button"),
            ) {
              Icon(Icons.Rounded.Print, contentDescription = "প্রিন্ট করুন")
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
      )
    },
    bottomBar = {
      if (activeExam != null && result != null) {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shadowElevation = 6.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 10.dp),
          ) {
            Button(
              onClick = {
                val bytes = generateBytes() ?: return@Button
                pendingBytes = bytes
                createPdfLauncher.launch("marksheet_roll_${result.student.rollNumber}_${activeExam.id}.pdf")
              },
              modifier = Modifier
                .weight(1f)
                .height(48.dp)
                .testTag("save_marksheet_pdf_button"),
            ) {
              Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("PDF সংরক্ষণ করুন", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
              onClick = {
                val bytes = generateBytes() ?: return@OutlinedButton
                MarksheetPdfGenerator.sharePdf(
                  context = context,
                  safeFileName = "marksheet_roll_${result.student.rollNumber}_${activeExam.id}.pdf",
                  bytes = bytes,
                ).onFailure { onMessage(it.message ?: "PDF শেয়ার করা যায়নি") }
              },
              modifier = Modifier
                .height(48.dp)
                .testTag("share_marksheet_pdf_button"),
            ) {
              Icon(Icons.Rounded.Share, contentDescription = "PDF শেয়ার")
            }
          }
        }
      }
    },
  ) { innerPadding ->
    if (student == null || activeExam == null || result == null) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize().padding(innerPadding),
      ) {
        Text("মার্কশিট তৈরির জন্য পরীক্ষা ও শিক্ষার্থীর তথ্য প্রয়োজন।")
      }
      return@Scaffold
    }

    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      if (data.exams.size > 1) {
        item {
          DropdownSelector(
            label = "পরীক্ষা পরিবর্তন করুন",
            selectedLabel = "${activeExam.name} (${activeExam.academicYear})",
            items = data.exams,
            itemLabel = { "${it.name} (${it.academicYear})" },
            onItemSelected = { selectedExamId = it.id },
          )
        }
      }

      // Official Academic Transcript Card
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = Color.White),
          shape = RoundedCornerShape(14.dp),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
          modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp)),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(14.dp),
          ) {
            // School Header
            Column(
              horizontalAlignment = Alignment.CenterHorizontally,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Image(
                painter = painterResource(id = R.drawable.img_school_crest),
                contentDescription = "বিদ্যালয়ের লোগো",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(56.dp).clip(CircleShape),
              )
              Spacer(Modifier.height(6.dp))
              Text(
                text = data.settings.schoolName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
              )
              Text(
                text = data.settings.address,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF4F5E57),
                textAlign = TextAlign.Center,
              )
              Text(
                text = "EIIN: ${ResultCalculator.toBengaliDigits(data.settings.eiin)}  •  স্থাপিত: ${data.settings.establishedYear}",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF4F5E57),
              )
              Spacer(Modifier.height(8.dp))
              Surface(
                color = MaterialTheme.colorScheme.primary,
                shape = RoundedCornerShape(50),
              ) {
                Text(
                  text = "একাডেমিক ট্রান্সক্রিপ্ট / মার্কশিট",
                  color = Color.White,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.padding(horizontal = 16.dp, vertical = 5.dp),
                )
              }
              Spacer(Modifier.height(4.dp))
              Text(
                text = "${activeExam.name} — শিক্ষাবর্ষ ${activeExam.academicYear}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.secondary,
              )
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.tertiary, thickness = 1.2.dp)
            Spacer(Modifier.height(10.dp))

            // Student Info Grid
            Column(
              verticalArrangement = Arrangement.spacedBy(4.dp),
              modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFF4F8F6), RoundedCornerShape(10.dp))
                .padding(12.dp),
            ) {
              TranscriptInfoPair("শিক্ষার্থীর নাম", student.fullName)
              TranscriptInfoPair("পিতার নাম", student.fatherName.ifEmpty { "-" })
              TranscriptInfoPair("মাতার নাম", student.motherName.ifEmpty { "-" })
              TranscriptInfoPair("শ্রেণি ও শাখা", "${schoolClass?.name ?: "-"} (${student.section}) • ${student.groupName}")
              TranscriptInfoPair(
                "রোল / রেজি. নং",
                "রোল ${ResultCalculator.toBengaliDigits(student.rollNumber)} | ${student.registrationNo.ifEmpty { "-" }}",
              )
              if (result.meritPosition > 0) {
                TranscriptInfoPair("মেধাক্রম", "${ResultCalculator.toBengaliDigits(result.meritPosition)}ম স্থান")
              }
            }

            Spacer(Modifier.height(12.dp))

            // Marks Table Header
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.secondary, RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                .padding(horizontal = 8.dp, vertical = 8.dp),
            ) {
              Text("বিষয়", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1.9f))
              Text("মোট", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(0.75f))
              Text("গ্রেড", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, modifier = Modifier.weight(0.75f))
              Text("GP", color = Color.White, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.End, modifier = Modifier.weight(0.7f))
            }

            result.rows.forEachIndexed { idx, row ->
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                  .fillMaxWidth()
                  .background(if (idx % 2 == 1) Color(0xFFF5F9F7) else Color.White)
                  .border(0.5.dp, Color(0xFFDDE6E1))
                  .padding(horizontal = 8.dp, vertical = 8.dp),
              ) {
                Column(modifier = Modifier.weight(1.9f)) {
                  Text(
                    text = if (row.subject.isOptional) "${row.subject.name} *" else row.subject.name,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1A2420),
                  )
                  val m = row.mark
                  if (m != null && !m.isAbsent) {
                    val parts = buildList {
                      if (row.subject.cqFull > 0) add("তত্ত্ব:${ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(m.cqMark))}")
                      if (row.subject.mcqFull > 0) add("নৈর্ব্য:${ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(m.mcqMark))}")
                      if (row.subject.practicalFull > 0) add("ব্যব:${ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(m.practicalMark))}")
                    }
                    Text(
                      text = parts.joinToString(" | "),
                      style = MaterialTheme.typography.labelSmall,
                      color = Color(0xFF5D6D66),
                    )
                  } else if (m?.isAbsent == true) {
                    Text("অনুপস্থিত", style = MaterialTheme.typography.labelSmall, color = StatusFail)
                  }
                }
                Text(
                  text = if (row.mark == null) "-" else ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(row.totalMark)),
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF1A2420),
                  textAlign = TextAlign.Center,
                  modifier = Modifier.weight(0.75f),
                )
                Box(contentAlignment = Alignment.Center, modifier = Modifier.weight(0.75f)) {
                  GradeBadge(letter = row.gradeLetter)
                }
                Text(
                  text = if (row.mark == null) "-" else ResultCalculator.toBengaliDigits(ResultCalculator.formatGpa(row.gradePoint)),
                  style = MaterialTheme.typography.bodySmall,
                  fontWeight = FontWeight.Bold,
                  color = if (row.isPassed) StatusPass else StatusFail,
                  textAlign = TextAlign.End,
                  modifier = Modifier.weight(0.7f),
                )
              }
            }

            if (result.rows.any { it.subject.isOptional }) {
              Spacer(Modifier.height(4.dp))
              Text(
                text = "* ঐচ্ছিক (৪র্থ) বিষয় — ২.০০ এর অতিরিক্ত পয়েন্ট মূল GPA-এ যোগ হয়েছে।",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF5D6D66),
              )
            }

            Spacer(Modifier.height(14.dp))

            // Result Summary Box
            Row(
              horizontalArrangement = Arrangement.SpaceEvenly,
              modifier = Modifier
                .fillMaxWidth()
                .background(
                  if (result.isPassed) StatusPassContainer else StatusFailContainer,
                  RoundedCornerShape(12.dp),
                )
                .border(
                  1.dp,
                  if (result.isPassed) StatusPass else StatusFail,
                  RoundedCornerShape(12.dp),
                )
                .padding(12.dp),
            ) {
              val fg = if (result.isPassed) StatusPass else StatusFail
              SummaryCell("মোট নম্বর", ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(result.totalObtainedMarks)), fg)
              SummaryCell("GPA", ResultCalculator.toBengaliDigits(ResultCalculator.formatGpa(result.gpa)), fg)
              SummaryCell("গ্রেড", result.finalGrade, fg)
              SummaryCell(
                "ফলাফল",
                if (result.enteredSubjectCount == 0) "অমূল্যায়িত" else if (result.isPassed) "উত্তীর্ণ" else "অনুত্তীর্ণ",
                fg,
              )
            }

            Spacer(Modifier.height(16.dp))
            Row(
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            ) {
              SignatureLine("শ্রেণি শিক্ষক")
              SignatureLine("প্রধান শিক্ষক")
            }
          }
        }
      }
    }
  }
}

@Composable
private fun TranscriptInfoPair(label: String, value: String) {
  Row(
    horizontalArrangement = Arrangement.SpaceBetween,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Text(label, style = MaterialTheme.typography.bodySmall, color = Color(0xFF55645D))
    Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold, color = Color(0xFF1A2420))
  }
}

@Composable
private fun SummaryCell(label: String, value: String, color: Color) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF3E4C46))
    Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = color)
  }
}

@Composable
private fun SignatureLine(label: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Box(
      modifier = Modifier
        .width(105.dp)
        .height(1.dp)
        .background(Color(0xFF2B3530)),
    )
    Spacer(Modifier.height(4.dp))
    Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFF2B3530), fontWeight = FontWeight.SemiBold)
  }
}
