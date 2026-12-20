package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ExamEntity
import com.example.data.UserEntity
import com.example.domain.ClassResultSummary
import com.example.domain.ResultCalculator
import com.example.domain.StudentExamResult
import com.example.pdf.MarksheetPdfGenerator
import com.example.ui.components.DropdownSelector
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GradeBadge
import com.example.ui.components.MeritRankBadge
import com.example.ui.components.gradeColors
import com.example.ui.theme.MedalGold
import com.example.ui.theme.StatusFail
import com.example.ui.theme.StatusFailContainer
import com.example.ui.theme.StatusPass
import com.example.ui.theme.StatusPassContainer
import com.example.viewmodel.SchoolDataSnapshot
import java.util.Locale

@Composable
fun ResultsScreen(
  currentUser: UserEntity,
  data: SchoolDataSnapshot,
  computeSummary: (examId: Long, classId: Long, section: String?) -> ClassResultSummary,
  onTogglePublished: (ExamEntity) -> Unit,
  onOpenMarksheet: (examId: Long, studentId: Long) -> Unit,
  onMessage: (String) -> Unit,
) {
  val context = LocalContext.current
  var selectedExamId by rememberSaveable { mutableStateOf(data.exams.firstOrNull()?.id ?: 0L) }
  var selectedClassId by rememberSaveable { mutableStateOf(data.classes.firstOrNull()?.id ?: 0L) }
  var selectedSection by rememberSaveable { mutableStateOf("সকল") }
  var selectedTab by rememberSaveable { mutableIntStateOf(0) }
  var pendingPdfBytes by remember { mutableStateOf<ByteArray?>(null) }

  val activeExam = data.exams.firstOrNull { it.id == selectedExamId } ?: data.exams.firstOrNull()
  val activeClass = data.classes.firstOrNull { it.id == selectedClassId } ?: data.classes.firstOrNull()

  LaunchedEffect(activeExam?.id) {
    if (activeExam != null && selectedExamId != activeExam.id) selectedExamId = activeExam.id
  }
  LaunchedEffect(activeClass?.id) {
    if (activeClass != null && selectedClassId != activeClass.id) {
      selectedClassId = activeClass.id
      selectedSection = "সকল"
    }
  }

  val savePdfLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/pdf"),
  ) { uri ->
    val bytes = pendingPdfBytes
    if (uri != null && bytes != null) {
      MarksheetPdfGenerator.writeBytesToUri(context, uri, bytes).fold(
        onSuccess = { onMessage("মেধাতালিকা PDF সংরক্ষিত হয়েছে") },
        onFailure = { onMessage(it.message ?: "PDF সংরক্ষণে সমস্যা হয়েছে") },
      )
    }
    pendingPdfBytes = null
  }

  val summary = remember(activeExam?.id, activeClass?.id, selectedSection, data) {
    if (activeExam == null || activeClass == null) null
    else computeSummary(activeExam.id, activeClass.id, selectedSection)
  }

  Column(modifier = Modifier.fillMaxSize()) {
    // Filter Header
    Surface(
      color = MaterialTheme.colorScheme.surface,
      tonalElevation = 1.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          DropdownSelector(
            label = "পরীক্ষা",
            selectedLabel = activeExam?.name ?: "নেই",
            items = data.exams,
            itemLabel = { "${it.name} (${it.academicYear})" },
            onItemSelected = { selectedExamId = it.id },
            modifier = Modifier.weight(1.2f),
            testTag = "results_exam_selector",
          )
          DropdownSelector(
            label = "শ্রেণি",
            selectedLabel = activeClass?.name ?: "নেই",
            items = data.classes,
            itemLabel = { it.name },
            onItemSelected = { selectedClassId = it.id; selectedSection = "সকল" },
            modifier = Modifier.weight(1f),
            testTag = "results_class_selector",
          )
        }
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          val sections = if (activeClass == null) listOf("সকল") else listOf("সকল") + activeClass.sections
          DropdownSelector(
            label = "শাখা",
            selectedLabel = selectedSection,
            items = sections,
            itemLabel = { it },
            onItemSelected = { selectedSection = it },
            modifier = Modifier.weight(0.75f),
          )
          if (currentUser.isAdmin && activeExam != null) {
            OutlinedButton(
              onClick = { onTogglePublished(activeExam) },
              modifier = Modifier
                .weight(1.25f)
                .height(48.dp)
                .testTag("toggle_publish_button"),
            ) {
              Icon(
                if (activeExam.isPublished) Icons.Rounded.CheckCircle else Icons.Rounded.Public,
                contentDescription = null,
                tint = if (activeExam.isPublished) StatusPass else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
              )
              Spacer(Modifier.width(6.dp))
              Text(
                if (activeExam.isPublished) "প্রকাশিত" else "প্রকাশ করুন",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
          }
        }
      }
    }

    if (summary == null || activeExam == null || activeClass == null) {
      EmptyStateCard(
        icon = Icons.Rounded.EmojiEvents,
        title = "ফলাফল দেখার তথ্য নেই",
        message = "পরীক্ষা, শ্রেণি এবং নম্বর এন্ট্রি সম্পন্ন হলে এখানে স্বয়ংক্রিয় GPA ও মেধাতালিকা তৈরি হবে।",
        modifier = Modifier.padding(16.dp),
      )
      return@Column
    }

    PrimaryTabRow(selectedTabIndex = selectedTab) {
      Tab(
        selected = selectedTab == 0,
        onClick = { selectedTab = 0 },
        text = { Text("মেধাতালিকা (${ResultCalculator.toBengaliDigits(summary.evaluatedStudents)})") },
      )
      Tab(
        selected = selectedTab == 1,
        onClick = { selectedTab = 1 },
        text = { Text("গ্রেড পরিসংখ্যান") },
      )
    }

    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.fillMaxSize(),
    ) {
      // Summary Strip
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = MaterialTheme.shapes.large,
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), MaterialTheme.shapes.large),
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.fillMaxWidth(),
            ) {
              MiniSummaryItem(
                label = "উত্তীর্ণ",
                value = ResultCalculator.toBengaliDigits(summary.passedCount),
                color = StatusPass,
                modifier = Modifier.weight(1f),
              )
              MiniSummaryItem(
                label = "অনুত্তীর্ণ",
                value = ResultCalculator.toBengaliDigits(summary.failedCount),
                color = StatusFail,
                modifier = Modifier.weight(1f),
              )
              MiniSummaryItem(
                label = "পাসের হার",
                value = "${ResultCalculator.toBengaliDigits(String.format(Locale.US, "%.1f", summary.passRatePercent))}%",
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
              )
              MiniSummaryItem(
                label = "GPA ৫.০০",
                value = ResultCalculator.toBengaliDigits(summary.gpa5Count),
                color = MedalGold,
                modifier = Modifier.weight(1f),
              )
            }
            if (summary.evaluatedStudents > 0) {
              Spacer(Modifier.height(10.dp))
              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
              ) {
                Button(
                  onClick = {
                    val bytes = MarksheetPdfGenerator.buildMeritListPdfBytes(
                      context = context,
                      settings = data.settings,
                      schoolClass = activeClass,
                      sectionLabel = selectedSection,
                      exam = activeExam,
                      summary = summary,
                    )
                    pendingPdfBytes = bytes
                    savePdfLauncher.launch("merit_list_${activeClass.numericOrder}_${activeExam.id}.pdf")
                  },
                  modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("export_merit_pdf_button"),
                ) {
                  Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                  Spacer(Modifier.width(6.dp))
                  Text("মেধাতালিকা PDF", maxLines = 1)
                }
                OutlinedButton(
                  onClick = {
                    val bytes = MarksheetPdfGenerator.buildMeritListPdfBytes(
                      context = context,
                      settings = data.settings,
                      schoolClass = activeClass,
                      sectionLabel = selectedSection,
                      exam = activeExam,
                      summary = summary,
                    )
                    MarksheetPdfGenerator.sharePdf(
                      context = context,
                      safeFileName = "merit_list_${activeClass.numericOrder}_${activeExam.id}.pdf",
                      bytes = bytes,
                    ).onFailure { onMessage(it.message ?: "শেয়ার করা যায়নি") }
                  },
                  modifier = Modifier.height(48.dp),
                ) {
                  Icon(Icons.Rounded.Share, contentDescription = "শেয়ার")
                }
              }
            }
          }
        }
      }

      if (summary.rankedResults.isEmpty()) {
        item {
          EmptyStateCard(
            icon = Icons.Rounded.EmojiEvents,
            title = "কোনো নম্বর এন্ট্রি হয়নি",
            message = "নম্বর ট্যাব থেকে এই পরীক্ষা ও শ্রেণির নম্বর সংরক্ষণ করলে স্বয়ংক্রিয়ভাবে GPA ও মেধাতালিকা তৈরি হবে।",
          )
        }
      } else if (selectedTab == 0) {
        items(summary.rankedResults, key = { it.student.id }) { res ->
          MeritStudentCard(
            result = res,
            onClick = { onOpenMarksheet(activeExam.id, res.student.id) },
          )
        }
      } else {
        // Grade Distribution & Class Stats
        item {
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), MaterialTheme.shapes.large),
          ) {
            Column(
              verticalArrangement = Arrangement.spacedBy(12.dp),
              modifier = Modifier.padding(16.dp),
            ) {
              Text(
                text = "গ্রেডভিত্তিক ফলাফল বিশ্লেষণ",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              val total = summary.evaluatedStudents.coerceAtLeast(1)
              ResultCalculator.GRADE_ORDER.forEach { grade ->
                val count = summary.gradeDistribution[grade] ?: 0
                val (fg, bg) = gradeColors(grade)
                val targetRatio = count.toFloat() / total.toFloat()
                val animatedRatio by animateFloatAsState(
                  targetValue = targetRatio,
                  animationSpec = tween(450),
                  label = "grade_bar_$grade",
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                  Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      GradeBadge(letter = grade)
                      Spacer(Modifier.width(8.dp))
                      Text(
                        text = ResultCalculator.gradeDescriptionBn(grade),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    Text(
                      text = "${ResultCalculator.toBengaliDigits(count)} জন (${ResultCalculator.toBengaliDigits((targetRatio * 100).toInt())}%)",
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.Bold,
                      color = fg,
                    )
                  }
                  LinearProgressIndicator(
                    progress = { animatedRatio },
                    color = fg,
                    trackColor = bg,
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(10.dp)
                      .clip(RoundedCornerShape(6.dp)),
                  )
                }
              }

              Spacer(Modifier.height(6.dp))
              Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                  .fillMaxWidth()
                  .background(MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(12.dp))
                  .padding(14.dp),
              ) {
                Column {
                  Text("সর্বোচ্চ নম্বর", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  Text(
                    ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(summary.highestMarks)),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = StatusPass,
                  )
                }
                Column(horizontalAlignment = Alignment.End) {
                  Text("গড় নম্বর", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                  Text(
                    ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(summary.averageMarks)),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MiniSummaryItem(
  label: String,
  value: String,
  color: androidx.compose.ui.graphics.Color,
  modifier: Modifier = Modifier,
) {
  Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = modifier) {
    Text(
      text = value,
      style = MaterialTheme.typography.titleLarge,
      fontWeight = FontWeight.Bold,
      color = color,
    )
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
    )
  }
}

@Composable
private fun MeritStudentCard(
  result: StudentExamResult,
  onClick: () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = MaterialTheme.shapes.large,
    modifier = Modifier
      .fillMaxWidth()
      .border(
        width = if (result.meritPosition in 1..3) 1.5.dp else 1.dp,
        color = if (result.meritPosition == 1) MedalGold.copy(alpha = 0.7f)
        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
        shape = MaterialTheme.shapes.large,
      )
      .clickable(onClick = onClick)
      .testTag("merit_card_${result.student.id}"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
    ) {
      MeritRankBadge(position = result.meritPosition)
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = result.student.fullName,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = "রোল ${ResultCalculator.toBengaliDigits(result.student.rollNumber)} • শাখা ${result.student.section} • মোট ${ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(result.totalObtainedMarks))}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        if (!result.isPassed) {
          Spacer(Modifier.height(2.dp))
          Surface(color = StatusFailContainer, shape = RoundedCornerShape(4.dp)) {
            Text(
              text = "${ResultCalculator.toBengaliDigits(result.failedCount)} বিষয়ে অকৃতকার্য",
              style = MaterialTheme.typography.labelSmall,
              color = StatusFail,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
        }
      }
      Column(horizontalAlignment = Alignment.End) {
        GradeBadge(letter = result.finalGrade)
        Spacer(Modifier.height(3.dp))
        Text(
          text = "GPA ${ResultCalculator.toBengaliDigits(ResultCalculator.formatGpa(result.gpa))}",
          style = MaterialTheme.typography.labelMedium,
          fontWeight = FontWeight.Bold,
          color = if (result.isPassed) StatusPass else StatusFail,
        )
      }
    }
  }
}
