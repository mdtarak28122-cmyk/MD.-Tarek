package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.StudentEntity
import com.example.domain.ResultCalculator
import com.example.domain.StudentExamResult
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.GradeBadge
import com.example.ui.components.SectionHeader
import com.example.viewmodel.SchoolDataSnapshot

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentDetailScreen(
  studentId: Long,
  data: SchoolDataSnapshot,
  computeResult: (examId: Long, studentId: Long) -> StudentExamResult?,
  onBack: () -> Unit,
  onSaveStudent: (StudentEntity, () -> Unit) -> Unit,
  onDeleteStudent: (StudentEntity, () -> Unit) -> Unit,
  onOpenMarksheet: (examId: Long, studentId: Long) -> Unit,
) {
  BackHandler(onBack = onBack)

  val student = data.students.firstOrNull { it.id == studentId }
  val schoolClass = student?.let { s -> data.classes.firstOrNull { it.id == s.classId } }
  var showEditDialog by remember { mutableStateOf(false) }
  var showDeleteDialog by remember { mutableStateOf(false) }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = { Text("শিক্ষার্থীর প্রোফাইল", fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "পেছনে")
          }
        },
        actions = {
          if (student != null) {
            IconButton(onClick = { showEditDialog = true }) {
              Icon(Icons.Rounded.Edit, contentDescription = "সম্পাদনা")
            }
            IconButton(onClick = { showDeleteDialog = true }) {
              Icon(Icons.Rounded.Delete, contentDescription = "মুছে ফেলুন", tint = MaterialTheme.colorScheme.error)
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface,
        ),
      )
    },
  ) { innerPadding ->
    if (student == null) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.fillMaxSize().padding(innerPadding),
      ) {
        Text("শিক্ষার্থী পাওয়া যায়নি")
      }
      return@Scaffold
    }

    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      // Profile Header Card
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
          shape = RoundedCornerShape(20.dp),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(18.dp),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.2f)),
            ) {
              Text(
                text = ResultCalculator.toBengaliDigits(student.rollNumber),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
              )
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = student.fullName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
              )
              Spacer(Modifier.height(4.dp))
              Text(
                text = "${schoolClass?.name ?: ""} • শাখা ${student.section} • ${student.groupName}",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFFD5F1E5),
              )
              if (student.registrationNo.isNotBlank()) {
                Text(
                  text = "রেজিস্ট্রেশন: ${student.registrationNo}",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color(0xFFE0F2EA),
                )
              }
            }
          }
        }
      }

      // Personal Info Card
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = MaterialTheme.shapes.large,
          modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), MaterialTheme.shapes.large),
        ) {
          Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp),
          ) {
            Text(
              text = "ব্যক্তিগত ও অভিভাবকের তথ্য",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.primary,
            )
            DetailInfoRow("পিতার নাম", student.fatherName.ifEmpty { "-" })
            DetailInfoRow("মাতার নাম", student.motherName.ifEmpty { "-" })
            DetailInfoRow("লিঙ্গ / রক্তের গ্রুপ", "${student.gender} • ${student.bloodGroup.ifEmpty { "-" }}")
            DetailInfoRow("জন্ম তারিখ", student.dateOfBirth.ifEmpty { "-" })
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
              Spacer(Modifier.width(6.dp))
              Text(student.phone.ifEmpty { "ফোন নম্বর নেই" }, style = MaterialTheme.typography.bodyMedium)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
              Spacer(Modifier.width(6.dp))
              Text(student.address.ifEmpty { "ঠিকানা নেই" }, style = MaterialTheme.typography.bodyMedium)
            }
          }
        }
      }

      // Exam Results History
      item {
        SectionHeader(title = "পরীক্ষার ফলাফল ও মার্কশিট")
      }

      if (data.exams.isEmpty()) {
        item {
          Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = "এখনো কোনো পরীক্ষা তৈরি হয়নি।",
              modifier = Modifier.padding(16.dp),
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else {
        items(data.exams, key = { it.id }) { exam ->
          val res = computeResult(exam.id, student.id)
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), MaterialTheme.shapes.large),
          ) {
            Column(modifier = Modifier.padding(16.dp)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = exam.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                  )
                  Text(
                    text = "${exam.academicYear} • ${exam.termType}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
                if (res != null && res.enteredSubjectCount > 0) {
                  GradeBadge(letter = res.finalGrade)
                }
              }

              Spacer(Modifier.height(10.dp))
              if (res == null || res.enteredSubjectCount == 0) {
                Text(
                  text = "এই পরীক্ষায় এখনো নম্বর এন্ট্রি হয়নি।",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              } else {
                Row(
                  horizontalArrangement = Arrangement.SpaceBetween,
                  modifier = Modifier.fillMaxWidth(),
                ) {
                  Column {
                    Text("মোট নম্বর", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                      "${ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(res.totalObtainedMarks))} / ${ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(res.totalFullMarks))}",
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                  Column {
                    Text("GPA", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                      ResultCalculator.toBengaliDigits(ResultCalculator.formatGpa(res.gpa)),
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.primary,
                    )
                  }
                  Column {
                    Text("মেধাক্রম", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                      if (res.meritPosition > 0) "${ResultCalculator.toBengaliDigits(res.meritPosition)}ম" else "-",
                      style = MaterialTheme.typography.titleSmall,
                      fontWeight = FontWeight.Bold,
                    )
                  }
                }
              }
              Spacer(Modifier.height(12.dp))
              Button(
                onClick = { onOpenMarksheet(exam.id, student.id) },
                modifier = Modifier.fillMaxWidth(),
              ) {
                Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("মার্কশিট দেখুন ও PDF ডাউনলোড")
              }
            }
          }
        }
      }
    }
  }

  if (showEditDialog && student != null) {
    StudentFormDialog(
      classes = data.classes,
      defaultClassId = student.classId,
      existing = student,
      onDismiss = { showEditDialog = false },
      onSave = { updated ->
        onSaveStudent(updated) { showEditDialog = false }
      },
    )
  }

  if (showDeleteDialog && student != null) {
    ConfirmDialog(
      title = "শিক্ষার্থী মুছে ফেলুন?",
      message = "${student.fullName}-এর সকল তথ্য ও পরীক্ষার নম্বর স্থায়ীভাবে মুছে যাবে। আপনি কি নিশ্চিত?",
      confirmLabel = "মুছে ফেলুন",
      onConfirm = {
        showDeleteDialog = false
        onDeleteStudent(student, onBack)
      },
      onDismiss = { showDeleteDialog = false },
    )
  }
}

@Composable
private fun DetailInfoRow(label: String, value: String) {
  Row(
    horizontalArrangement = Arrangement.SpaceBetween,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
      Spacer(Modifier.width(6.dp))
      Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
  }
}
