package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.MarkDraft
import com.example.data.SubjectEntity
import com.example.data.UserEntity
import com.example.domain.ResultCalculator
import com.example.ui.components.DropdownSelector
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.GradeBadge
import com.example.ui.components.RollCircleAvatar
import com.example.viewmodel.SchoolDataSnapshot

private data class MarkInputState(
  val cq: String = "",
  val mcq: String = "",
  val practical: String = "",
  val isAbsent: Boolean = false,
)

@Composable
fun MarksEntryScreen(
  currentUser: UserEntity,
  data: SchoolDataSnapshot,
  isBusy: Boolean,
  onSaveMarksBatch: (examId: Long, subject: SubjectEntity, entries: List<MarkDraft>, userId: Long) -> Unit,
) {
  var selectedExamId by rememberSaveable { mutableStateOf(data.exams.firstOrNull()?.id ?: 0L) }
  var selectedClassId by rememberSaveable { mutableStateOf(data.classes.firstOrNull()?.id ?: 0L) }
  var selectedSection by rememberSaveable { mutableStateOf("সকল") }
  var selectedSubjectId by rememberSaveable { mutableStateOf(0L) }

  val activeExam = data.exams.firstOrNull { it.id == selectedExamId } ?: data.exams.firstOrNull()
  val activeClass = data.classes.firstOrNull { it.id == selectedClassId } ?: data.classes.firstOrNull()
  val classSubjects = remember(data.subjects, activeClass) {
    if (activeClass == null) emptyList() else data.subjects.filter { it.classId == activeClass.id }
  }
  val activeSubject = classSubjects.firstOrNull { it.id == selectedSubjectId } ?: classSubjects.firstOrNull()

  LaunchedEffect(activeExam?.id) {
    if (activeExam != null && selectedExamId != activeExam.id) selectedExamId = activeExam.id
  }
  LaunchedEffect(activeClass?.id) {
    if (activeClass != null && selectedClassId != activeClass.id) {
      selectedClassId = activeClass.id
      selectedSection = "সকল"
    }
  }
  LaunchedEffect(activeSubject?.id) {
    if (activeSubject != null && selectedSubjectId != activeSubject.id) selectedSubjectId = activeSubject.id
  }

  val students = remember(data.students, activeClass, selectedSection) {
    if (activeClass == null) emptyList()
    else data.students.filter {
      it.classId == activeClass.id && (selectedSection == "সকল" || it.section == selectedSection)
    }.sortedWith(compareBy({ it.section }, { it.rollNumber }))
  }

  // Mutable input map reset whenever exam/class/section/subject changes
  val inputMap = remember(activeExam?.id, activeSubject?.id, students.map { it.id }, data.marks.size) {
    mutableStateMapOf<Long, MarkInputState>()
  }

  LaunchedEffect(activeExam?.id, activeSubject?.id, students, data.marks) {
    if (activeExam != null && activeSubject != null) {
      students.forEach { st ->
        val existing = data.marks.firstOrNull {
          it.examId == activeExam.id && it.studentId == st.id && it.subjectId == activeSubject.id
        }
        inputMap[st.id] = if (existing == null) {
          MarkInputState()
        } else if (existing.isAbsent) {
          MarkInputState(isAbsent = true)
        } else {
          MarkInputState(
            cq = if (activeSubject.cqFull > 0) ResultCalculator.formatMark(existing.cqMark) else "",
            mcq = if (activeSubject.mcqFull > 0) ResultCalculator.formatMark(existing.mcqMark) else "",
            practical = if (activeSubject.practicalFull > 0) ResultCalculator.formatMark(existing.practicalMark) else "",
            isAbsent = false,
          )
        }
      }
    }
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    bottomBar = {
      if (activeExam != null && activeSubject != null && students.isNotEmpty()) {
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shadowElevation = 6.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 16.dp, vertical = 10.dp),
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${activeSubject.name} (পূর্ণমান ${ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(activeSubject.fullMarks))})",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "${ResultCalculator.toBengaliDigits(students.size)} জন শিক্ষার্থী • পাস ${ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(activeSubject.passMarks))}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
            Spacer(Modifier.width(12.dp))
            Button(
              enabled = !isBusy,
              onClick = {
                val drafts = students.map { st ->
                  val row = inputMap[st.id] ?: MarkInputState()
                  val cqVal = row.cq.toDoubleOrNull() ?: 0.0
                  val mcqVal = row.mcq.toDoubleOrNull() ?: 0.0
                  val pracVal = row.practical.toDoubleOrNull() ?: 0.0
                  val hasAny = row.cq.isNotBlank() || row.mcq.isNotBlank() || row.practical.isNotBlank()
                  MarkDraft(
                    studentId = st.id,
                    cq = cqVal,
                    mcq = mcqVal,
                    practical = pracVal,
                    isAbsent = row.isAbsent,
                    hasAnyValue = hasAny,
                  )
                }
                onSaveMarksBatch(activeExam.id, activeSubject, drafts, currentUser.id)
              },
              modifier = Modifier
                .height(48.dp)
                .testTag("save_all_marks_button"),
            ) {
              Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("সংরক্ষণ করুন", fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      // Selectors Card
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
              modifier = Modifier.weight(1f),
              testTag = "marks_exam_selector",
            )
            DropdownSelector(
              label = "শ্রেণি",
              selectedLabel = activeClass?.name ?: "নেই",
              items = data.classes,
              itemLabel = { it.name },
              onItemSelected = {
                selectedClassId = it.id
                selectedSection = "সকল"
                selectedSubjectId = 0L
              },
              modifier = Modifier.weight(1f),
              testTag = "marks_class_selector",
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val sectionList = if (activeClass == null) listOf("সকল") else listOf("সকল") + activeClass.sections
            DropdownSelector(
              label = "শাখা",
              selectedLabel = selectedSection,
              items = sectionList,
              itemLabel = { it },
              onItemSelected = { selectedSection = it },
              modifier = Modifier.weight(0.75f),
            )
            DropdownSelector(
              label = "বিষয়",
              selectedLabel = activeSubject?.name ?: "নেই",
              items = classSubjects,
              itemLabel = { "${it.name} (${ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(it.fullMarks))})" },
              onItemSelected = { selectedSubjectId = it.id },
              modifier = Modifier.weight(1.25f),
              testTag = "marks_subject_selector",
            )
          }
        }
      }

      when {
        activeExam == null -> EmptyStateCard(
          icon = Icons.Rounded.EditNote,
          title = "কোনো পরীক্ষা নেই",
          message = "নম্বর এন্ট্রি করার আগে অ্যাডমিন প্যানেল থেকে একটি পরীক্ষা তৈরি করুন।",
          modifier = Modifier.padding(16.dp),
        )
        activeClass == null || activeSubject == null -> EmptyStateCard(
          icon = Icons.Rounded.EditNote,
          title = "শ্রেণি বা বিষয় পাওয়া যায়নি",
          message = "এই শ্রেণির জন্য অ্যাডমিন প্যানেল থেকে বিষয় যুক্ত করুন।",
          modifier = Modifier.padding(16.dp),
        )
        students.isEmpty() -> EmptyStateCard(
          icon = Icons.Rounded.EditNote,
          title = "এই শ্রেণিতে শিক্ষার্থী নেই",
          message = "প্রথমে শিক্ষার্থী ট্যাব থেকে শিক্ষার্থী যুক্ত করুন।",
          modifier = Modifier.padding(16.dp),
        )
        else -> {
          LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxSize(),
          ) {
            items(students, key = { it.id }) { student ->
              val state = inputMap[student.id] ?: MarkInputState()
              val cqNum = state.cq.toDoubleOrNull() ?: 0.0
              val mcqNum = state.mcq.toDoubleOrNull() ?: 0.0
              val pracNum = state.practical.toDoubleOrNull() ?: 0.0
              val hasInput = state.isAbsent || state.cq.isNotBlank() || state.mcq.isNotBlank() || state.practical.isNotBlank()
              val liveTotal = if (state.isAbsent) 0.0 else cqNum + mcqNum + pracNum
              val liveGrade = if (hasInput) {
                ResultCalculator.calculateSubjectGrade(
                  obtainedTotal = liveTotal,
                  fullMarks = activeSubject.fullMarks,
                  passMarks = activeSubject.passMarks,
                  isAbsent = state.isAbsent,
                )
              } else {
                null
              }

              Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                  .fillMaxWidth()
                  .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), MaterialTheme.shapes.large),
              ) {
                Column(modifier = Modifier.padding(14.dp)) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                  ) {
                    RollCircleAvatar(rollNumber = student.rollNumber, size = 38.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                      Text(
                        text = student.fullName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                      )
                      Text(
                        text = "শাখা: ${student.section}" +
                          if (hasInput && !state.isAbsent) "  •  মোট: ${ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(liveTotal))}" else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                      )
                    }
                    if (liveGrade != null) {
                      GradeBadge(letter = liveGrade.letter)
                      Spacer(Modifier.width(6.dp))
                    }
                    FilterChip(
                      selected = state.isAbsent,
                      onClick = {
                        inputMap[student.id] = state.copy(isAbsent = !state.isAbsent)
                      },
                      label = { Text("অনু.") },
                    )
                  }

                  if (!state.isAbsent) {
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                      if (activeSubject.cqFull > 0.0) {
                        MarkNumberField(
                          label = "তত্ত্বীয় (${ResultCalculator.formatMark(activeSubject.cqFull)})",
                          value = state.cq,
                          maxMark = activeSubject.cqFull,
                          onChange = { inputMap[student.id] = state.copy(cq = it) },
                          modifier = Modifier.weight(1f),
                        )
                      }
                      if (activeSubject.mcqFull > 0.0) {
                        MarkNumberField(
                          label = "নৈর্ব্যক্তিক (${ResultCalculator.formatMark(activeSubject.mcqFull)})",
                          value = state.mcq,
                          maxMark = activeSubject.mcqFull,
                          onChange = { inputMap[student.id] = state.copy(mcq = it) },
                          modifier = Modifier.weight(1f),
                        )
                      }
                      if (activeSubject.practicalFull > 0.0) {
                        MarkNumberField(
                          label = "ব্যবহারিক (${ResultCalculator.formatMark(activeSubject.practicalFull)})",
                          value = state.practical,
                          maxMark = activeSubject.practicalFull,
                          onChange = { inputMap[student.id] = state.copy(practical = it) },
                          modifier = Modifier.weight(1f),
                        )
                      }
                    }
                  } else {
                    Spacer(Modifier.height(6.dp))
                    Surface(
                      color = MaterialTheme.colorScheme.errorContainer,
                      shape = RoundedCornerShape(8.dp),
                    ) {
                      Text(
                        text = "এই পরীক্ষায় অনুপস্থিত হিসেবে চিহ্নিত",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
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
  }
}

@Composable
private fun MarkNumberField(
  label: String,
  value: String,
  maxMark: Double,
  onChange: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val numeric = value.toDoubleOrNull()
  val isOver = numeric != null && numeric > maxMark
  OutlinedTextField(
    value = value,
    onValueChange = { raw ->
      val filtered = raw.filter { it.isDigit() || it == '.' }
      if (filtered.count { it == '.' } <= 1) {
        onChange(filtered)
      }
    },
    label = { Text(label, maxLines = 1) },
    isError = isOver,
    supportingText = if (isOver) { { Text("সর্বোচ্চ ${ResultCalculator.formatMark(maxMark)}") } } else null,
    singleLine = true,
    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
    modifier = modifier,
  )
}
