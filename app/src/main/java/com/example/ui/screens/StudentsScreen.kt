package com.example.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.ClassEntity
import com.example.data.StudentEntity
import com.example.domain.ResultCalculator
import com.example.ui.components.DropdownSelector
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.RollCircleAvatar
import com.example.ui.components.SearchBarField
import com.example.viewmodel.SchoolDataSnapshot

@Composable
fun StudentsScreen(
  data: SchoolDataSnapshot,
  initialClassId: Long?,
  openAddOnStart: Boolean,
  onAddStartConsumed: () -> Unit,
  onSaveStudent: (StudentEntity, () -> Unit) -> Unit,
  onOpenStudentDetail: (Long) -> Unit,
  onOpenMarksheet: (studentId: Long) -> Unit,
) {
  var selectedClassId by rememberSaveable { mutableStateOf(initialClassId ?: 0L) }
  var selectedSection by rememberSaveable { mutableStateOf("সকল") }
  var searchQuery by rememberSaveable { mutableStateOf("") }
  var showFormDialog by remember { mutableStateOf(false) }
  var editingStudent by remember { mutableStateOf<StudentEntity?>(null) }

  LaunchedEffect(initialClassId) {
    if (initialClassId != null && initialClassId > 0L) {
      selectedClassId = initialClassId
      selectedSection = "সকল"
    }
  }

  LaunchedEffect(openAddOnStart) {
    if (openAddOnStart) {
      editingStudent = null
      showFormDialog = true
      onAddStartConsumed()
    }
  }

  val classMap = remember(data.classes) { data.classes.associateBy { it.id } }
  val activeClass = classMap[selectedClassId]
  val sectionChoices = remember(activeClass) {
    if (activeClass == null) listOf("সকল") else listOf("সকল") + activeClass.sections
  }

  val filteredStudents = remember(data.students, selectedClassId, selectedSection, searchQuery) {
    val q = searchQuery.trim().lowercase()
    data.students.filter { s ->
      val matchClass = selectedClassId == 0L || s.classId == selectedClassId
      val matchSection = selectedSection == "সকল" || s.section == selectedSection
      val matchQuery = q.isEmpty() ||
        s.fullName.lowercase().contains(q) ||
        s.rollNumber.toString().contains(q) ||
        ResultCalculator.toBengaliDigits(s.rollNumber).contains(q) ||
        s.registrationNo.lowercase().contains(q) ||
        s.fatherName.lowercase().contains(q) ||
        s.phone.contains(q)
      matchClass && matchSection && matchQuery
    }.sortedWith(compareBy({ classMap[it.classId]?.numericOrder ?: 99 }, { it.section }, { it.rollNumber }))
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    floatingActionButton = {
      if (data.classes.isNotEmpty()) {
        FloatingActionButton(
          onClick = {
            editingStudent = null
            showFormDialog = true
          },
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
          modifier = Modifier.testTag("add_student_fab"),
        ) {
          Icon(Icons.Rounded.Add, contentDescription = "নতুন শিক্ষার্থী যুক্ত করুন")
        }
      }
    },
  ) { innerPadding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
      ) {
        SearchBarField(
          query = searchQuery,
          onQueryChange = { searchQuery = it },
          placeholder = "নাম, রোল, রেজিস্ট্রেশন বা মোবাইল লিখুন",
          testTag = "students_search_input",
        )

        // Class Filter Chips
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.horizontalScroll(rememberScrollState()),
        ) {
          FilterChip(
            selected = selectedClassId == 0L,
            onClick = { selectedClassId = 0L; selectedSection = "সকল" },
            label = { Text("সকল (${ResultCalculator.toBengaliDigits(data.students.size)})") },
          )
          data.classes.forEach { cls ->
            val cnt = data.students.count { it.classId == cls.id }
            FilterChip(
              selected = selectedClassId == cls.id,
              onClick = { selectedClassId = cls.id; selectedSection = "সকল" },
              label = { Text("${cls.name} (${ResultCalculator.toBengaliDigits(cnt)})") },
            )
          }
        }

        // Section chips when a class is selected
        if (sectionChoices.size > 2) {
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.horizontalScroll(rememberScrollState()),
          ) {
            Text(
              text = "শাখা:",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            sectionChoices.forEach { sec ->
              FilterChip(
                selected = selectedSection == sec,
                onClick = { selectedSection = sec },
                label = { Text(sec) },
              )
            }
          }
        }
      }

      if (data.classes.isEmpty()) {
        EmptyStateCard(
          icon = Icons.Rounded.Group,
          title = "প্রথমে শ্রেণি তৈরি করুন",
          message = "শিক্ষার্থী যুক্ত করার আগে অ্যাডমিন প্যানেল থেকে অন্তত একটি শ্রেণি যুক্ত করুন।",
          modifier = Modifier.padding(16.dp),
        )
      } else if (filteredStudents.isEmpty()) {
        EmptyStateCard(
          icon = Icons.Rounded.Group,
          title = "কোনো শিক্ষার্থী পাওয়া যায়নি",
          message = if (searchQuery.isNotBlank()) "অন্য নাম বা রোল দিয়ে অনুসন্ধান করুন।" else "নিচের + বাটনে চাপ দিয়ে নতুন শিক্ষার্থী যুক্ত করুন।",
          actionLabel = "নতুন শিক্ষার্থী যুক্ত করুন",
          onAction = { editingStudent = null; showFormDialog = true },
          modifier = Modifier.padding(16.dp),
        )
      } else {
        Text(
          text = "মোট প্রদর্শিত শিক্ষার্থী: ${ResultCalculator.toBengaliDigits(filteredStudents.size)} জন",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
        )
        LazyColumn(
          contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 92.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxSize(),
        ) {
          items(filteredStudents, key = { it.id }) { student ->
            val clsName = classMap[student.classId]?.name ?: ""
            StudentListCard(
              student = student,
              className = clsName,
              onClick = { onOpenStudentDetail(student.id) },
              onMarksheetClick = { onOpenMarksheet(student.id) },
            )
          }
        }
      }
    }
  }

  if (showFormDialog) {
    StudentFormDialog(
      classes = data.classes,
      defaultClassId = if (selectedClassId > 0L) selectedClassId else data.classes.firstOrNull()?.id ?: 0L,
      existing = editingStudent,
      onDismiss = { showFormDialog = false },
      onSave = { student ->
        onSaveStudent(student) {
          showFormDialog = false
        }
      },
    )
  }
}

@Composable
fun StudentListCard(
  student: StudentEntity,
  className: String,
  onClick: () -> Unit,
  onMarksheetClick: () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = MaterialTheme.shapes.large,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), MaterialTheme.shapes.large)
      .clickable(onClick = onClick)
      .testTag("student_card_${student.id}"),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .fillMaxWidth()
        .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
    ) {
      RollCircleAvatar(rollNumber = student.rollNumber)
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = student.fullName,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Spacer(Modifier.height(2.dp))
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Surface(
            color = MaterialTheme.colorScheme.secondaryContainer,
            shape = RoundedCornerShape(6.dp),
          ) {
            Text(
              text = "$className • শাখা ${student.section}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSecondaryContainer,
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
            )
          }
          if (student.groupName != "সাধারণ") {
            Text(
              text = student.groupName,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
            )
          }
        }
        if (student.fatherName.isNotBlank() || student.phone.isNotBlank()) {
          Spacer(Modifier.height(3.dp))
          Row(verticalAlignment = Alignment.CenterVertically) {
            if (student.fatherName.isNotBlank()) {
              Text(
                text = "পিতা: ${student.fatherName}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false),
              )
            }
            if (student.phone.isNotBlank()) {
              Spacer(Modifier.width(8.dp))
              Icon(
                Icons.Rounded.Phone,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(13.dp),
              )
              Spacer(Modifier.width(2.dp))
              Text(
                text = student.phone,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
              )
            }
          }
        }
      }
      IconButton(
        onClick = onMarksheetClick,
        modifier = Modifier.testTag("student_marksheet_btn_${student.id}"),
      ) {
        Icon(
          Icons.Rounded.Description,
          contentDescription = "মার্কশিট দেখুন",
          tint = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}

@Composable
fun StudentFormDialog(
  classes: List<ClassEntity>,
  defaultClassId: Long,
  existing: StudentEntity?,
  onDismiss: () -> Unit,
  onSave: (StudentEntity) -> Unit,
) {
  var selectedClass by remember {
    mutableStateOf(
      classes.firstOrNull { it.id == (existing?.classId ?: defaultClassId) } ?: classes.first(),
    )
  }
  var section by remember { mutableStateOf(existing?.section ?: selectedClass.sections.first()) }
  var groupName by remember { mutableStateOf(existing?.groupName ?: selectedClass.groups.first()) }
  var rollText by remember { mutableStateOf(existing?.rollNumber?.toString() ?: "") }
  var regNo by remember { mutableStateOf(existing?.registrationNo ?: "") }
  var fullName by remember { mutableStateOf(existing?.fullName ?: "") }
  var fatherName by remember { mutableStateOf(existing?.fatherName ?: "") }
  var motherName by remember { mutableStateOf(existing?.motherName ?: "") }
  var gender by remember { mutableStateOf(existing?.gender ?: "ছাত্র") }
  var dob by remember { mutableStateOf(existing?.dateOfBirth ?: "") }
  var phone by remember { mutableStateOf(existing?.phone ?: "") }
  var address by remember { mutableStateOf(existing?.address ?: "") }
  var bloodGroup by remember { mutableStateOf(existing?.bloodGroup ?: "") }
  var errorText by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = if (existing == null) "নতুন শিক্ষার্থী যুক্ত করুন" else "শিক্ষার্থীর তথ্য সম্পাদনা",
        fontWeight = FontWeight.Bold,
      )
    },
    text = {
      Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
      ) {
        DropdownSelector(
          label = "শ্রেণি *",
          selectedLabel = selectedClass.name,
          items = classes,
          itemLabel = { it.name },
          onItemSelected = { cls ->
            selectedClass = cls
            section = cls.sections.first()
            groupName = cls.groups.first()
          },
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          DropdownSelector(
            label = "শাখা",
            selectedLabel = section,
            items = selectedClass.sections,
            itemLabel = { it },
            onItemSelected = { section = it },
            modifier = Modifier.weight(1f),
          )
          DropdownSelector(
            label = "বিভাগ",
            selectedLabel = groupName,
            items = selectedClass.groups,
            itemLabel = { it },
            onItemSelected = { groupName = it },
            modifier = Modifier.weight(1f),
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = rollText,
            onValueChange = { rollText = it.filter { c -> c.isDigit() }; errorText = null },
            label = { Text("রোল নং *") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("student_roll_input"),
          )
          OutlinedTextField(
            value = regNo,
            onValueChange = { regNo = it },
            label = { Text("রেজিস্ট্রেশন") },
            singleLine = true,
            modifier = Modifier.weight(1.3f),
          )
        }
        OutlinedTextField(
          value = fullName,
          onValueChange = { fullName = it; errorText = null },
          label = { Text("শিক্ষার্থীর পূর্ণ নাম *") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("student_name_input"),
        )
        OutlinedTextField(
          value = fatherName,
          onValueChange = { fatherName = it },
          label = { Text("পিতার নাম") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = motherName,
          onValueChange = { motherName = it },
          label = { Text("মাতার নাম") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          DropdownSelector(
            label = "লিঙ্গ",
            selectedLabel = gender,
            items = listOf("ছাত্র", "ছাত্রী"),
            itemLabel = { it },
            onItemSelected = { gender = it },
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = bloodGroup,
            onValueChange = { bloodGroup = it },
            label = { Text("রক্তের গ্রুপ") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = dob,
            onValueChange = { dob = it },
            label = { Text("জন্ম তারিখ") },
            placeholder = { Text("01-01-2010") },
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("মোবাইল") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            modifier = Modifier.weight(1.2f),
          )
        }
        OutlinedTextField(
          value = address,
          onValueChange = { address = it },
          label = { Text("ঠিকানা") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        if (errorText != null) {
          Text(
            text = errorText!!,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          val roll = rollText.toIntOrNull()
          when {
            fullName.isBlank() -> errorText = "শিক্ষার্থীর নাম লিখুন"
            roll == null || roll <= 0 -> errorText = "সঠিক রোল নম্বর লিখুন"
            else -> onSave(
              StudentEntity(
                id = existing?.id ?: 0L,
                classId = selectedClass.id,
                section = section,
                rollNumber = roll,
                registrationNo = regNo,
                fullName = fullName,
                fatherName = fatherName,
                motherName = motherName,
                groupName = groupName,
                gender = gender,
                dateOfBirth = dob,
                phone = phone,
                address = address,
                bloodGroup = bloodGroup,
                createdAt = existing?.createdAt ?: System.currentTimeMillis(),
              ),
            )
          }
        },
        modifier = Modifier.testTag("save_student_button"),
      ) {
        Text("সংরক্ষণ করুন")
      }
    },
    dismissButton = {
      OutlinedButton(onClick = onDismiss) { Text("বাতিল") }
    },
  )
}
