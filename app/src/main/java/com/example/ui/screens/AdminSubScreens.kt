package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.ClassEntity
import com.example.data.ExamEntity
import com.example.data.SchoolSettingsEntity
import com.example.data.SubjectEntity
import com.example.data.UserEntity
import com.example.data.UserRole
import com.example.domain.ResultCalculator
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.DropdownSelector
import com.example.ui.components.RoleBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.StatusFail
import com.example.ui.theme.StatusFailContainer
import com.example.ui.theme.StatusPass
import com.example.ui.theme.StatusPassContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SchoolSettingsScreen(
  settings: SchoolSettingsEntity,
  canEdit: Boolean,
  onSave: (SchoolSettingsEntity) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  var name by remember(settings) { mutableStateOf(settings.schoolName) }
  var nameEn by remember(settings) { mutableStateOf(settings.schoolNameEn) }
  var address by remember(settings) { mutableStateOf(settings.address) }
  var eiin by remember(settings) { mutableStateOf(settings.eiin) }
  var year by remember(settings) { mutableStateOf(settings.academicYear) }
  var estd by remember(settings) { mutableStateOf(settings.establishedYear) }
  var principal by remember(settings) { mutableStateOf(settings.principalName) }
  var phone by remember(settings) { mutableStateOf(settings.phone) }
  var email by remember(settings) { mutableStateOf(settings.email) }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = { Text("প্রতিষ্ঠানের তথ্য", fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "পেছনে")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
      )
    },
  ) { innerPadding ->
    Column(
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding)
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
    ) {
      OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("বিদ্যালয়ের নাম (বাংলা)") }, enabled = canEdit, modifier = Modifier.fillMaxWidth())
      OutlinedTextField(value = nameEn, onValueChange = { nameEn = it }, label = { Text("School Name (English)") }, enabled = canEdit, modifier = Modifier.fillMaxWidth())
      OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("ঠিকানা") }, enabled = canEdit, modifier = Modifier.fillMaxWidth())
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(value = eiin, onValueChange = { eiin = it }, label = { Text("EIIN নম্বর") }, enabled = canEdit, modifier = Modifier.weight(1f))
        OutlinedTextField(value = estd, onValueChange = { estd = it }, label = { Text("স্থাপিত সাল") }, enabled = canEdit, modifier = Modifier.weight(1f))
      }
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(value = year, onValueChange = { year = it }, label = { Text("শিক্ষাবর্ষ") }, enabled = canEdit, modifier = Modifier.weight(1f))
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("ফোন নম্বর") }, enabled = canEdit, modifier = Modifier.weight(1.2f))
      }
      OutlinedTextField(value = principal, onValueChange = { principal = it }, label = { Text("প্রধান শিক্ষকের নাম") }, enabled = canEdit, modifier = Modifier.fillMaxWidth())
      OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("ইমেইল") }, enabled = canEdit, modifier = Modifier.fillMaxWidth())

      if (canEdit) {
        Spacer(Modifier.height(6.dp))
        Button(
          onClick = {
            onSave(
              settings.copy(
                schoolName = name,
                schoolNameEn = nameEn,
                address = address,
                eiin = eiin,
                academicYear = year,
                establishedYear = estd,
                principalName = principal,
                phone = phone,
                email = email,
              ),
            )
          },
          modifier = Modifier.fillMaxWidth().height(52.dp),
        ) {
          Icon(Icons.Rounded.Save, contentDescription = null)
          Spacer(Modifier.width(8.dp))
          Text("তথ্য সংরক্ষণ করুন", fontWeight = FontWeight.Bold)
        }
      } else {
        Text(
          text = "শুধুমাত্র অ্যাডমিন প্রতিষ্ঠানের তথ্য পরিবর্তন করতে পারবেন।",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageClassesScreen(
  classes: List<ClassEntity>,
  subjects: List<SubjectEntity>,
  canEdit: Boolean,
  onSaveClass: (ClassEntity) -> Unit,
  onDeleteClass: (ClassEntity) -> Unit,
  onSaveSubject: (SubjectEntity) -> Unit,
  onDeleteSubject: (SubjectEntity) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  var selectedClassId by remember(classes) { mutableStateOf(classes.firstOrNull()?.id ?: 0L) }
  val activeClass = classes.firstOrNull { it.id == selectedClassId } ?: classes.firstOrNull()
  val activeSubjects = remember(subjects, activeClass) {
    if (activeClass == null) emptyList() else subjects.filter { it.classId == activeClass.id }
  }

  var showClassDialog by remember { mutableStateOf(false) }
  var editingClass by remember { mutableStateOf<ClassEntity?>(null) }
  var showSubjectDialog by remember { mutableStateOf(false) }
  var editingSubject by remember { mutableStateOf<SubjectEntity?>(null) }
  var deletingClass by remember { mutableStateOf<ClassEntity?>(null) }
  var deletingSubject by remember { mutableStateOf<SubjectEntity?>(null) }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = { Text("শ্রেণি ও বিষয় ব্যবস্থাপনা", fontWeight = FontWeight.Bold) },
        navigationIcon = {
          IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "পেছনে")
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
      )
    },
    floatingActionButton = {
      if (canEdit) {
        FloatingActionButton(
          onClick = { editingClass = null; showClassDialog = true },
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
        ) {
          Icon(Icons.Rounded.Add, contentDescription = "নতুন শ্রেণি যুক্ত করুন")
        }
      }
    },
  ) { innerPadding ->
    LazyColumn(
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 92.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      item {
        SectionHeader(
          title = "শ্রেণিসমূহ (${ResultCalculator.toBengaliDigits(classes.size)})",
          actionLabel = if (canEdit) "+ নতুন শ্রেণি" else null,
          onAction = if (canEdit) { { editingClass = null; showClassDialog = true } } else null,
        )
      }
      item {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.horizontalScroll(rememberScrollState()),
        ) {
          classes.forEach { cls ->
            FilterChip(
              selected = activeClass?.id == cls.id,
              onClick = { selectedClassId = cls.id },
              label = { Text(cls.name) },
            )
          }
        }
      }
      if (activeClass != null) {
        item {
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), MaterialTheme.shapes.large),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(14.dp),
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(activeClass.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text(
                  "শাখা: ${activeClass.sectionsCsv}  •  বিভাগ: ${activeClass.groupsCsv}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              if (canEdit) {
                IconButton(onClick = { editingClass = activeClass; showClassDialog = true }) {
                  Icon(Icons.Rounded.Edit, contentDescription = "সম্পাদনা")
                }
                IconButton(onClick = { deletingClass = activeClass }) {
                  Icon(Icons.Rounded.Delete, contentDescription = "মুছে ফেলুন", tint = StatusFail)
                }
              }
            }
          }
        }

        item {
          SectionHeader(
            title = "${activeClass.name}-এর বিষয়সমূহ (${ResultCalculator.toBengaliDigits(activeSubjects.size)})",
            actionLabel = if (canEdit) "+ বিষয় যুক্ত" else null,
            onAction = if (canEdit) { { editingSubject = null; showSubjectDialog = true } } else null,
          )
        }

        items(activeSubjects, key = { it.id }) { subject ->
          Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), MaterialTheme.shapes.medium),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(12.dp),
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                  Text(subject.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                  if (subject.isOptional) {
                    Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(4.dp)) {
                      Text(
                        "ঐচ্ছিক",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                      )
                    }
                  }
                }
                Text(
                  "কোড: ${subject.code.ifEmpty { "-" }} • পূর্ণমান ${ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(subject.fullMarks))} (তত্ত্ব:${ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(subject.cqFull))}, নৈর্ব্য:${ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(subject.mcqFull))}, ব্যব:${ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(subject.practicalFull))}) • পাস ${ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(subject.passMarks))}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              if (canEdit) {
                IconButton(onClick = { editingSubject = subject; showSubjectDialog = true }) {
                  Icon(Icons.Rounded.Edit, contentDescription = "সম্পাদনা", modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = { deletingSubject = subject }) {
                  Icon(Icons.Rounded.Delete, contentDescription = "মুছে ফেলুন", tint = StatusFail, modifier = Modifier.size(20.dp))
                }
              }
            }
          }
        }
      }
    }
  }

  if (showClassDialog) {
    ClassFormDialog(
      existing = editingClass,
      onDismiss = { showClassDialog = false },
      onSave = { cls -> showClassDialog = false; onSaveClass(cls) },
    )
  }
  if (showSubjectDialog && activeClass != null) {
    SubjectFormDialog(
      classId = activeClass.id,
      existing = editingSubject,
      onDismiss = { showSubjectDialog = false },
      onSave = { subj -> showSubjectDialog = false; onSaveSubject(subj) },
    )
  }
  if (deletingClass != null) {
    ConfirmDialog(
      title = "শ্রেণি মুছে ফেলবেন?",
      message = "${deletingClass!!.name}-এর সকল শিক্ষার্থী, বিষয় ও নম্বর মুছে যাবে।",
      onConfirm = { onDeleteClass(deletingClass!!); deletingClass = null },
      onDismiss = { deletingClass = null },
    )
  }
  if (deletingSubject != null) {
    ConfirmDialog(
      title = "বিষয় মুছে ফেলবেন?",
      message = "${deletingSubject!!.name}-এর সকল নম্বর মুছে যাবে।",
      onConfirm = { onDeleteSubject(deletingSubject!!); deletingSubject = null },
      onDismiss = { deletingSubject = null },
    )
  }
}

@Composable
private fun ClassFormDialog(
  existing: ClassEntity?,
  onDismiss: () -> Unit,
  onSave: (ClassEntity) -> Unit,
) {
  var name by remember { mutableStateOf(existing?.name ?: "") }
  var orderText by remember { mutableStateOf(existing?.numericOrder?.toString() ?: "6") }
  var sections by remember { mutableStateOf(existing?.sectionsCsv ?: "ক,খ") }
  var groups by remember { mutableStateOf(existing?.groupsCsv ?: "সাধারণ") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (existing == null) "নতুন শ্রেণি যুক্ত করুন" else "শ্রেণি সম্পাদনা", fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("শ্রেণির নাম *") }, placeholder = { Text("যেমন: ষষ্ঠ শ্রেণি") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = orderText, onValueChange = { orderText = it.filter { c -> c.isDigit() } }, label = { Text("ক্রম নম্বর (যেমন: 6)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = sections, onValueChange = { sections = it }, label = { Text("শাখাসমূহ (কমা দিয়ে)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = groups, onValueChange = { groups = it }, label = { Text("বিভাগসমূহ (কমা দিয়ে)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
      }
    },
    confirmButton = {
      Button(
        enabled = name.isNotBlank(),
        onClick = {
          onSave(
            ClassEntity(
              id = existing?.id ?: 0L,
              name = name,
              numericOrder = orderText.toIntOrNull() ?: 6,
              sectionsCsv = sections.ifBlank { "ক" },
              groupsCsv = groups.ifBlank { "সাধারণ" },
            ),
          )
        },
      ) { Text("সংরক্ষণ") }
    },
    dismissButton = { OutlinedButton(onClick = onDismiss) { Text("বাতিল") } },
  )
}

@Composable
private fun SubjectFormDialog(
  classId: Long,
  existing: SubjectEntity?,
  onDismiss: () -> Unit,
  onSave: (SubjectEntity) -> Unit,
) {
  var name by remember { mutableStateOf(existing?.name ?: "") }
  var code by remember { mutableStateOf(existing?.code ?: "") }
  var cqText by remember { mutableStateOf(existing?.cqFull?.let { ResultCalculator.formatMark(it) } ?: "70") }
  var mcqText by remember { mutableStateOf(existing?.mcqFull?.let { ResultCalculator.formatMark(it) } ?: "30") }
  var pracText by remember { mutableStateOf(existing?.practicalFull?.let { ResultCalculator.formatMark(it) } ?: "0") }
  var passText by remember { mutableStateOf(existing?.passMarks?.let { ResultCalculator.formatMark(it) } ?: "33") }
  var isOptional by remember { mutableStateOf(existing?.isOptional ?: false) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (existing == null) "নতুন বিষয় যুক্ত করুন" else "বিষয় সম্পাদনা", fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("বিষয়ের নাম *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = code, onValueChange = { code = it }, label = { Text("বিষয় কোড") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(value = cqText, onValueChange = { cqText = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("তত্ত্বীয়") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
          OutlinedTextField(value = mcqText, onValueChange = { mcqText = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("নৈর্ব্য.") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
          OutlinedTextField(value = pracText, onValueChange = { pracText = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("ব্যব.") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.weight(1f))
        }
        OutlinedTextField(value = passText, onValueChange = { passText = it.filter { c -> c.isDigit() || c == '.' } }, label = { Text("পাস নম্বর") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true, modifier = Modifier.fillMaxWidth())
        Row(verticalAlignment = Alignment.CenterVertically) {
          Checkbox(checked = isOptional, onCheckedChange = { isOptional = it })
          Text("ঐচ্ছিক (৪র্থ বিষয়)")
        }
      }
    },
    confirmButton = {
      Button(
        enabled = name.isNotBlank(),
        onClick = {
          onSave(
            SubjectEntity(
              id = existing?.id ?: 0L,
              classId = classId,
              name = name,
              code = code,
              cqFull = cqText.toDoubleOrNull() ?: 0.0,
              mcqFull = mcqText.toDoubleOrNull() ?: 0.0,
              practicalFull = pracText.toDoubleOrNull() ?: 0.0,
              passMarks = passText.toDoubleOrNull() ?: 33.0,
              isOptional = isOptional,
              sortOrder = existing?.sortOrder ?: 0,
            ),
          )
        },
      ) { Text("সংরক্ষণ") }
    },
    dismissButton = { OutlinedButton(onClick = onDismiss) { Text("বাতিল") } },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageExamsScreen(
  exams: List<ExamEntity>,
  defaultAcademicYear: String,
  canEdit: Boolean,
  onSaveExam: (ExamEntity) -> Unit,
  onTogglePublished: (ExamEntity) -> Unit,
  onDeleteExam: (ExamEntity) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  var showDialog by remember { mutableStateOf(false) }
  var editing by remember { mutableStateOf<ExamEntity?>(null) }
  var deleting by remember { mutableStateOf<ExamEntity?>(null) }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = { Text("পরীক্ষা ব্যবস্থাপনা", fontWeight = FontWeight.Bold) },
        navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "পেছনে") } },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
      )
    },
    floatingActionButton = {
      if (canEdit) {
        FloatingActionButton(
          onClick = { editing = null; showDialog = true },
          containerColor = MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
        ) { Icon(Icons.Rounded.Add, contentDescription = "নতুন পরীক্ষা") }
      }
    },
  ) { innerPadding ->
    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      items(exams, key = { it.id }) { exam ->
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = MaterialTheme.shapes.large,
          modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), MaterialTheme.shapes.large),
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(14.dp)) {
            Column(modifier = Modifier.weight(1f)) {
              Text(exam.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              Text("${exam.academicYear} • ${exam.termType} • ${exam.examDate.ifEmpty { "-" }}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
              Spacer(Modifier.height(4.dp))
              Surface(
                color = if (exam.isPublished) StatusPassContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                shape = RoundedCornerShape(50),
              ) {
                Text(
                  if (exam.isPublished) "প্রকাশিত" else "খসড়া",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (exam.isPublished) StatusPass else MaterialTheme.colorScheme.onSurfaceVariant,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
              }
            }
            if (canEdit) {
              IconButton(onClick = { onTogglePublished(exam) }) {
                Icon(
                  if (exam.isPublished) Icons.Rounded.CheckCircle else Icons.Rounded.Public,
                  contentDescription = "প্রকাশ টগল",
                  tint = if (exam.isPublished) StatusPass else MaterialTheme.colorScheme.primary,
                )
              }
              IconButton(onClick = { editing = exam; showDialog = true }) {
                Icon(Icons.Rounded.Edit, contentDescription = "সম্পাদনা")
              }
              IconButton(onClick = { deleting = exam }) {
                Icon(Icons.Rounded.Delete, contentDescription = "মুছে ফেলুন", tint = StatusFail)
              }
            }
          }
        }
      }
    }
  }

  if (showDialog) {
    ExamFormDialog(
      defaultAcademicYear = defaultAcademicYear,
      existing = editing,
      onDismiss = { showDialog = false },
      onSave = { ex -> showDialog = false; onSaveExam(ex) },
    )
  }
  if (deleting != null) {
    ConfirmDialog(
      title = "পরীক্ষা মুছে ফেলবেন?",
      message = "${deleting!!.name}-এর সকল নম্বর স্থায়ীভাবে মুছে যাবে।",
      onConfirm = { onDeleteExam(deleting!!); deleting = null },
      onDismiss = { deleting = null },
    )
  }
}

@Composable
private fun ExamFormDialog(
  defaultAcademicYear: String,
  existing: ExamEntity?,
  onDismiss: () -> Unit,
  onSave: (ExamEntity) -> Unit,
) {
  var name by remember { mutableStateOf(existing?.name ?: "") }
  var year by remember { mutableStateOf(existing?.academicYear ?: defaultAcademicYear) }
  var termType by remember { mutableStateOf(existing?.termType ?: "অর্ধবার্ষিক") }
  var date by remember { mutableStateOf(existing?.examDate ?: "") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(if (existing == null) "নতুন পরীক্ষা তৈরি" else "পরীক্ষা সম্পাদনা", fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("পরীক্ষার নাম *") }, placeholder = { Text("যেমন: বার্ষিক পরীক্ষা") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = year, onValueChange = { year = it }, label = { Text("শিক্ষাবর্ষ") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        DropdownSelector(
          label = "পরীক্ষার ধরন",
          selectedLabel = termType,
          items = listOf("প্রথম সাময়িক", "অর্ধবার্ষিক", "বার্ষিক", "প্রাক-নির্বাচনী", "নির্বাচনী", "মডেল টেস্ট"),
          itemLabel = { it },
          onItemSelected = { termType = it },
        )
        OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("পরীক্ষার সময় / তারিখ") }, placeholder = { Text("নভেম্বর ২০২৬") }, singleLine = true, modifier = Modifier.fillMaxWidth())
      }
    },
    confirmButton = {
      Button(
        enabled = name.isNotBlank(),
        onClick = {
          onSave(
            ExamEntity(
              id = existing?.id ?: 0L,
              name = name,
              academicYear = year,
              termType = termType,
              examDate = date,
              isPublished = existing?.isPublished ?: false,
              createdAt = existing?.createdAt ?: System.currentTimeMillis(),
            ),
          )
        },
      ) { Text("সংরক্ষণ") }
    },
    dismissButton = { OutlinedButton(onClick = onDismiss) { Text("বাতিল") } },
  )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ManageTeachersScreen(
  users: List<UserEntity>,
  currentUserId: Long,
  onCreateUser: (name: String, username: String, password: String, role: UserRole, designation: String, phone: String, assignedClass: String) -> Unit,
  onToggleActive: (UserEntity) -> Unit,
  onResetPassword: (UserEntity, String) -> Unit,
  onDeleteUser: (UserEntity) -> Unit,
  onBack: () -> Unit,
) {
  BackHandler(onBack = onBack)
  var showCreateDialog by remember { mutableStateOf(false) }
  var resetTarget by remember { mutableStateOf<UserEntity?>(null) }
  var deleteTarget by remember { mutableStateOf<UserEntity?>(null) }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = { Text("শিক্ষক ও অ্যাডমিন প্যানেল", fontWeight = FontWeight.Bold) },
        navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "পেছনে") } },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
      )
    },
    floatingActionButton = {
      FloatingActionButton(
        onClick = { showCreateDialog = true },
        containerColor = MaterialTheme.colorScheme.primary,
        contentColor = MaterialTheme.colorScheme.onPrimary,
      ) { Icon(Icons.Rounded.Add, contentDescription = "শিক্ষক যুক্ত করুন") }
    },
  ) { innerPadding ->
    LazyColumn(
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.fillMaxSize().padding(innerPadding),
    ) {
      items(users, key = { it.id }) { user ->
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          shape = MaterialTheme.shapes.large,
          modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f), MaterialTheme.shapes.large),
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
              Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                  Text(user.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                  RoleBadge(role = user.roleEnum)
                }
                Text("${user.designation} • @${user.username}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (user.phone.isNotBlank() || user.assignedClassName.isNotBlank()) {
                  Text("${user.assignedClassName.ifEmpty { "সকল শ্রেণি" }} • ${user.phone}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
              }
              Surface(
                color = if (user.isActive) StatusPassContainer else StatusFailContainer,
                shape = RoundedCornerShape(50),
              ) {
                Text(
                  if (user.isActive) "সক্রিয়" else "নিষ্ক্রিয়",
                  style = MaterialTheme.typography.labelSmall,
                  color = if (user.isActive) StatusPass else StatusFail,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
              }
            }
            if (user.id != currentUserId) {
              Spacer(Modifier.height(6.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                IconButton(onClick = { onToggleActive(user) }) {
                  Icon(
                    if (user.isActive) Icons.Rounded.Block else Icons.Rounded.CheckCircle,
                    contentDescription = "সক্রিয়/নিষ্ক্রিয়",
                    tint = if (user.isActive) StatusFail else StatusPass,
                  )
                }
                IconButton(onClick = { resetTarget = user }) {
                  Icon(Icons.Rounded.Key, contentDescription = "পাসওয়ার্ড রিসেট", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(onClick = { deleteTarget = user }) {
                  Icon(Icons.Rounded.Delete, contentDescription = "মুছে ফেলুন", tint = StatusFail)
                }
              }
            }
          }
        }
      }
    }
  }

  if (showCreateDialog) {
    CreateUserDialog(
      onDismiss = { showCreateDialog = false },
      onCreate = { name, username, password, role, desig, phone, cls ->
        showCreateDialog = false
        onCreateUser(name, username, password, role, desig, phone, cls)
      },
    )
  }
  if (resetTarget != null) {
    ResetPasswordDialog(
      user = resetTarget!!,
      onDismiss = { resetTarget = null },
      onReset = { np -> onResetPassword(resetTarget!!, np); resetTarget = null },
    )
  }
  if (deleteTarget != null) {
    ConfirmDialog(
      title = "অ্যাকাউন্ট মুছে ফেলবেন?",
      message = "${deleteTarget!!.fullName}-এর লগইন অ্যাকাউন্ট স্থায়ীভাবে মুছে যাবে।",
      onConfirm = { onDeleteUser(deleteTarget!!); deleteTarget = null },
      onDismiss = { deleteTarget = null },
    )
  }
}

@Composable
private fun CreateUserDialog(
  onDismiss: () -> Unit,
  onCreate: (String, String, String, UserRole, String, String, String) -> Unit,
) {
  var name by remember { mutableStateOf("") }
  var username by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var role by remember { mutableStateOf(UserRole.TEACHER) }
  var designation by remember { mutableStateOf("সহকারী শিক্ষক") }
  var phone by remember { mutableStateOf("") }
  var assignedClass by remember { mutableStateOf("") }
  var err by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("নতুন শিক্ষক / অ্যাডমিন", fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
        OutlinedTextField(value = name, onValueChange = { name = it; err = null }, label = { Text("পূর্ণ নাম *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = username, onValueChange = { username = it; err = null }, label = { Text("ইউজারনেম *") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
          value = password,
          onValueChange = { password = it; err = null },
          label = { Text("পাসওয়ার্ড (৬+ অক্ষর) *") },
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        DropdownSelector(
          label = "ভূমিকা (Role)",
          selectedLabel = if (role == UserRole.ADMIN) "অ্যাডমিন" else "শিক্ষক",
          items = UserRole.entries,
          itemLabel = { if (it == UserRole.ADMIN) "অ্যাডমিন (পূর্ণ অধিকার)" else "শিক্ষক" },
          onItemSelected = { role = it },
        )
        OutlinedTextField(value = designation, onValueChange = { designation = it }, label = { Text("পদবি") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = assignedClass, onValueChange = { assignedClass = it }, label = { Text("দায়িত্বপ্রাপ্ত শ্রেণি") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("মোবাইল নম্বর") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), singleLine = true, modifier = Modifier.fillMaxWidth())
        if (err != null) Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
      }
    },
    confirmButton = {
      Button(onClick = {
        when {
          name.isBlank() -> err = "নাম লিখুন"
          username.trim().length < 3 -> err = "ইউজারনেম কমপক্ষে ৩ অক্ষরের হতে হবে"
          password.length < 6 -> err = "পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে"
          else -> onCreate(name, username, password, role, designation, phone, assignedClass)
        }
      }) { Text("তৈরি করুন") }
    },
    dismissButton = { OutlinedButton(onClick = onDismiss) { Text("বাতিল") } },
  )
}

@Composable
private fun ResetPasswordDialog(
  user: UserEntity,
  onDismiss: () -> Unit,
  onReset: (String) -> Unit,
) {
  var newPass by remember { mutableStateOf("") }
  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("পাসওয়ার্ড রিসেট", fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("${user.fullName} (@${user.username})-এর জন্য নতুন পাসওয়ার্ড দিন:")
        OutlinedTextField(
          value = newPass,
          onValueChange = { newPass = it },
          label = { Text("নতুন পাসওয়ার্ড (৬+ অক্ষর)") },
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(enabled = newPass.length >= 6, onClick = { onReset(newPass) }) { Text("রিসেট করুন") }
    },
    dismissButton = { OutlinedButton(onClick = onDismiss) { Text("বাতিল") } },
  )
}
