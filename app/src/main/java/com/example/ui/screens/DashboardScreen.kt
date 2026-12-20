package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UserEntity
import com.example.domain.ResultCalculator
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.KpiStatCard
import com.example.ui.components.RoleBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.MedalGold
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusInfoContainer
import com.example.ui.theme.StatusPass
import com.example.ui.theme.StatusPassContainer
import com.example.viewmodel.SchoolDataSnapshot
import java.util.Locale

@Composable
fun DashboardScreen(
  currentUser: UserEntity,
  data: SchoolDataSnapshot,
  onOpenSearch: () -> Unit,
  onNavigateToStudents: (classId: Long?) -> Unit,
  onOpenAddStudent: () -> Unit,
  onNavigateToMarks: () -> Unit,
  onNavigateToResults: () -> Unit,
  onOpenClassesAdmin: () -> Unit,
) {
  val latestExam = data.exams.firstOrNull { it.isPublished } ?: data.exams.firstOrNull()
  val allEvaluatedResults = if (latestExam != null) {
    data.classes.flatMap { cls ->
      val clsStudents = data.students.filter { it.classId == cls.id }
      val clsSubjects = data.subjects.filter { it.classId == cls.id }
      ResultCalculator.computeClassSummary(
        examId = latestExam.id,
        classId = cls.id,
        students = clsStudents,
        subjects = clsSubjects,
        marks = data.marks,
      ).rankedResults
    }
  } else {
    emptyList()
  }

  val passedTotal = allEvaluatedResults.count { it.isPassed }
  val gpa5Total = allEvaluatedResults.count { it.isPassed && it.gpa >= 5.0 }
  val passRate = if (allEvaluatedResults.isNotEmpty()) {
    (passedTotal.toDouble() / allEvaluatedResults.size) * 100.0
  } else {
    0.0
  }

  LazyColumn(
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp),
    modifier = Modifier.fillMaxSize(),
  ) {
    // Hero Banner Card
    item {
      Card(
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height(166.dp),
        ) {
          Image(
            painter = painterResource(id = R.drawable.img_school_hero),
            contentDescription = "বিদ্যালয়ের ব্যানার",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
          )
          Box(
            modifier = Modifier
              .fillMaxSize()
              .background(
                Brush.horizontalGradient(
                  listOf(
                    Color(0xEE073828),
                    Color(0xB3073828),
                    Color(0x44073828),
                  ),
                ),
              ),
          )
          Column(
            verticalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
              .fillMaxSize()
              .padding(18.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f),
              ) {
                Surface(
                  shape = CircleShape,
                  color = Color.White,
                  modifier = Modifier.size(46.dp),
                ) {
                  Image(
                    painter = painterResource(id = R.drawable.img_school_crest),
                    contentDescription = "বিদ্যালয়ের লোগো",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.padding(2.dp).clip(CircleShape),
                  )
                }
                Spacer(Modifier.width(10.dp))
                Column {
                  Text(
                    text = data.settings.schoolName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Text(
                    text = "EIIN: ${ResultCalculator.toBengaliDigits(data.settings.eiin)} • শিক্ষাবর্ষ ${data.settings.academicYear}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFD5F1E5),
                  )
                }
              }

              IconButton(
                onClick = onOpenSearch,
                modifier = Modifier
                  .clip(CircleShape)
                  .background(Color.White.copy(alpha = 0.18f))
                  .testTag("dashboard_search_button"),
              ) {
                Icon(
                  Icons.Rounded.Search,
                  contentDescription = "শিক্ষার্থী অনুসন্ধান",
                  tint = Color.White,
                )
              }
            }

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column {
                Text(
                  text = "স্বাগতম, ${currentUser.fullName}",
                  style = MaterialTheme.typography.titleSmall,
                  color = Color.White,
                  fontWeight = FontWeight.SemiBold,
                )
                Text(
                  text = currentUser.designation,
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFFE0F2EA),
                )
              }
              RoleBadge(role = currentUser.roleEnum)
            }
          }
        }
      }
    }

    // KPI Grid (2x2)
    item {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          KpiStatCard(
            title = "মোট শিক্ষার্থী",
            value = ResultCalculator.toBengaliDigits(data.students.size),
            subtitle = "${ResultCalculator.toBengaliDigits(data.classes.size)} শ্রেণি",
            icon = Icons.Rounded.Groups,
            accentColor = MaterialTheme.colorScheme.primary,
            accentContainer = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier.weight(1f),
          )
          KpiStatCard(
            title = "পাসের হার",
            value = "${ResultCalculator.toBengaliDigits(String.format(Locale.US, "%.1f", passRate))}%",
            subtitle = if (allEvaluatedResults.isNotEmpty()) "${ResultCalculator.toBengaliDigits(passedTotal)} উত্তীর্ণ" else "তথ্য নেই",
            icon = Icons.Rounded.TrendingUp,
            accentColor = StatusPass,
            accentContainer = StatusPassContainer,
            modifier = Modifier.weight(1f),
          )
        }
        Row(
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          KpiStatCard(
            title = "GPA ৫.০০ (A+)",
            value = ResultCalculator.toBengaliDigits(gpa5Total),
            subtitle = latestExam?.name?.take(12) ?: "পরীক্ষা নেই",
            icon = Icons.Rounded.Star,
            accentColor = MedalGold,
            accentContainer = MaterialTheme.colorScheme.tertiaryContainer,
            modifier = Modifier.weight(1f),
          )
          KpiStatCard(
            title = "মোট পরীক্ষা",
            value = ResultCalculator.toBengaliDigits(data.exams.size),
            subtitle = "${ResultCalculator.toBengaliDigits(data.exams.count { it.isPublished })} প্রকাশিত",
            icon = Icons.AutoMirrored.Rounded.Assignment,
            accentColor = StatusInfo,
            accentContainer = StatusInfoContainer,
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    // Quick Actions
    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        SectionHeader(title = "দ্রুত কার্যক্রম")
        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          QuickActionTile(
            label = "নতুন শিক্ষার্থী",
            icon = Icons.Rounded.Add,
            color = MaterialTheme.colorScheme.primary,
            container = MaterialTheme.colorScheme.primaryContainer,
            onClick = onOpenAddStudent,
            testTag = "quick_add_student",
            modifier = Modifier.weight(1f),
          )
          QuickActionTile(
            label = "নম্বর এন্ট্রি",
            icon = Icons.Rounded.EditNote,
            color = StatusInfo,
            container = StatusInfoContainer,
            onClick = onNavigateToMarks,
            testTag = "quick_marks_entry",
            modifier = Modifier.weight(1f),
          )
          QuickActionTile(
            label = "মেধাতালিকা",
            icon = Icons.Rounded.EmojiEvents,
            color = MedalGold,
            container = MaterialTheme.colorScheme.tertiaryContainer,
            onClick = onNavigateToResults,
            testTag = "quick_merit_list",
            modifier = Modifier.weight(1f),
          )
          QuickActionTile(
            label = "অনুসন্ধান",
            icon = Icons.Rounded.Search,
            color = MaterialTheme.colorScheme.secondary,
            container = MaterialTheme.colorScheme.secondaryContainer,
            onClick = onOpenSearch,
            testTag = "quick_search",
            modifier = Modifier.weight(1f),
          )
        }
      }
    }

    // Class-wise breakdown
    item {
      SectionHeader(
        title = "শ্রেণিভিত্তিক শিক্ষার্থী",
        actionLabel = if (currentUser.isAdmin) "শ্রেণি ব্যবস্থাপনা" else null,
        onAction = if (currentUser.isAdmin) onOpenClassesAdmin else null,
      )
    }

    if (data.classes.isEmpty()) {
      item {
        EmptyStateCard(
          icon = Icons.Rounded.Class,
          title = "এখনো কোনো শ্রেণি তৈরি হয়নি",
          message = "শিক্ষার্থী ও নম্বর এন্ট্রি শুরু করতে প্যানেল থেকে শ্রেণি ও বিষয় যুক্ত করুন।",
          actionLabel = if (currentUser.isAdmin) "শ্রেণি যুক্ত করুন" else null,
          onAction = if (currentUser.isAdmin) onOpenClassesAdmin else null,
        )
      }
    } else {
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = MaterialTheme.shapes.large,
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), MaterialTheme.shapes.large),
        ) {
          Column(modifier = Modifier.padding(vertical = 6.dp)) {
            val maxCount = (data.classes.maxOfOrNull { cls ->
              data.students.count { it.classId == cls.id }
            } ?: 1).coerceAtLeast(1)

            data.classes.forEachIndexed { idx, cls ->
              val count = data.students.count { it.classId == cls.id }
              val subjectCount = data.subjects.count { it.classId == cls.id }
              val ratio by animateFloatAsState(
                targetValue = count.toFloat() / maxCount.toFloat(),
                animationSpec = tween(450),
                label = "class_bar",
              )
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                  .fillMaxWidth()
                  .clickable { onNavigateToStudents(cls.id) }
                  .padding(horizontal = 16.dp, vertical = 12.dp),
              ) {
                Box(
                  contentAlignment = Alignment.Center,
                  modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                ) {
                  Text(
                    text = ResultCalculator.toBengaliDigits(cls.numericOrder),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    Text(
                      text = cls.name,
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                      text = "${ResultCalculator.toBengaliDigits(count)} জন",
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.primary,
                    )
                  }
                  Spacer(Modifier.height(4.dp))
                  LinearProgressIndicator(
                    progress = { ratio },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier
                      .fillMaxWidth()
                      .height(6.dp)
                      .clip(RoundedCornerShape(4.dp)),
                  )
                  Spacer(Modifier.height(3.dp))
                  Text(
                    text = "শাখা: ${cls.sections.joinToString(", ")}  •  বিষয়: ${ResultCalculator.toBengaliDigits(subjectCount)}টি",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Icon(
                  Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                  contentDescription = "দেখুন",
                  tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              if (idx < data.classes.lastIndex) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                )
              }
            }
          }
        }
      }
    }

    // Recent Exams & Published Status
    if (data.exams.isNotEmpty()) {
      item {
        SectionHeader(
          title = "সাম্প্রতিক পরীক্ষা",
          actionLabel = "ফলাফল দেখুন",
          onAction = onNavigateToResults,
        )
      }
      item {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          data.exams.take(3).forEach { exam ->
            Card(
              onClick = onNavigateToResults,
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              shape = MaterialTheme.shapes.medium,
              modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), MaterialTheme.shapes.medium),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(14.dp),
              ) {
                Box(
                  contentAlignment = Alignment.Center,
                  modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                ) {
                  Icon(
                    Icons.Rounded.Description,
                    contentDescription = exam.name,
                    tint = MaterialTheme.colorScheme.secondary,
                  )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = exam.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                  )
                  Text(
                    text = "${exam.academicYear} • ${exam.examDate.ifEmpty { exam.termType }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                Surface(
                  color = if (exam.isPublished) StatusPassContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                  shape = RoundedCornerShape(50),
                ) {
                  Text(
                    text = if (exam.isPublished) "প্রকাশিত" else "খসড়া",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (exam.isPublished) StatusPass else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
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
private fun QuickActionTile(
  label: String,
  icon: ImageVector,
  color: Color,
  container: Color,
  onClick: () -> Unit,
  testTag: String,
  modifier: Modifier = Modifier,
) {
  Card(
    onClick = onClick,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = RoundedCornerShape(16.dp),
    modifier = modifier
      .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(16.dp))
      .testTag(testTag),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier
        .fillMaxWidth()
        .padding(vertical = 12.dp, horizontal = 4.dp),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(container),
      ) {
        Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(22.dp))
      }
      Spacer(Modifier.height(6.dp))
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.SemiBold,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
