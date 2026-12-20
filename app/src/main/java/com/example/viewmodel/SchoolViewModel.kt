package com.example.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ClassEntity
import com.example.data.ExamEntity
import com.example.data.MarkDraft
import com.example.data.MarkEntity
import com.example.data.SchoolDatabase
import com.example.data.SchoolRepository
import com.example.data.SchoolSettingsEntity
import com.example.data.SessionManager
import com.example.data.StudentEntity
import com.example.data.SubjectEntity
import com.example.data.UserEntity
import com.example.data.UserRole
import com.example.domain.ClassResultSummary
import com.example.domain.ResultCalculator
import com.example.domain.StudentExamResult
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AuthState {
  data object Loading : AuthState
  data object NeedsInitialSetup : AuthState
  data object LoggedOut : AuthState
  data class Authenticated(val user: UserEntity) : AuthState
}

data class SchoolDataSnapshot(
  val settings: SchoolSettingsEntity = SchoolSettingsEntity(),
  val classes: List<ClassEntity> = emptyList(),
  val subjects: List<SubjectEntity> = emptyList(),
  val students: List<StudentEntity> = emptyList(),
  val exams: List<ExamEntity> = emptyList(),
  val marks: List<MarkEntity> = emptyList(),
  val users: List<UserEntity> = emptyList(),
)

sealed interface UiFeedback {
  data class Success(val message: String) : UiFeedback
  data class Error(val message: String) : UiFeedback
}

@OptIn(ExperimentalCoroutinesApi::class)
class SchoolViewModel(application: Application) : AndroidViewModel(application) {
  private val dao = SchoolDatabase.getInstance(application).schoolDao()
  private val sessionManager = SessionManager(application)
  private val repository = SchoolRepository(dao, sessionManager)

  private val _isBusy = MutableStateFlow(false)
  val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

  private val _feedback = MutableSharedFlow<UiFeedback>(extraBufferCapacity = 4)
  val feedback: SharedFlow<UiFeedback> = _feedback.asSharedFlow()

  private val currentUserFlow = repository.loggedInUserId.flatMapLatest { uid ->
    if (uid == null) flowOf(null) else repository.observeUser(uid)
  }

  val authState: StateFlow<AuthState> = combine(
    repository.userCount,
    currentUserFlow,
  ) { count, user ->
    when {
      count == 0 -> AuthState.NeedsInitialSetup
      user != null && user.isActive -> AuthState.Authenticated(user)
      else -> AuthState.LoggedOut
    }
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000L),
    initialValue = AuthState.Loading,
  )

  private val baseDataFlow = combine(
    repository.settings,
    repository.classes,
    repository.allSubjects,
    repository.allStudents,
    repository.exams,
  ) { settings, classes, subjects, students, exams ->
    SchoolDataSnapshot(
      settings = settings ?: SchoolSettingsEntity(),
      classes = classes,
      subjects = subjects,
      students = students,
      exams = exams,
    )
  }

  val dataState: StateFlow<SchoolDataSnapshot> = combine(
    baseDataFlow,
    repository.allMarks,
    repository.allUsers,
  ) { base, marks, users ->
    base.copy(marks = marks, users = users)
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(5000L),
    initialValue = SchoolDataSnapshot(),
  )

  // --- Auth Actions ---
  fun setupInitialAdmin(
    schoolName: String,
    eiin: String,
    academicYear: String,
    adminName: String,
    username: String,
    password: String,
    includeSampleData: Boolean,
  ) {
    runAction(successMsg = "অ্যাডমিন অ্যাকাউন্ট তৈরি হয়েছে") {
      repository.setupInitialAdmin(
        schoolName = schoolName,
        eiin = eiin,
        academicYear = academicYear,
        adminName = adminName,
        username = username,
        password = password,
        includeSampleData = includeSampleData,
      )
    }
  }

  fun login(username: String, password: String) {
    runAction(successMsg = null) {
      repository.login(username, password)
    }
  }

  fun logout() {
    viewModelScope.launch {
      repository.logout()
      _feedback.emit(UiFeedback.Success("সফলভাবে লগআউট হয়েছে"))
    }
  }

  fun changePassword(userId: Long, currentPassword: String, newPassword: String) {
    runAction(successMsg = "পাসওয়ার্ড পরিবর্তন করা হয়েছে") {
      repository.changePassword(userId, currentPassword, newPassword)
    }
  }

  // --- Users (Admin) ---
  fun createUser(
    fullName: String,
    username: String,
    password: String,
    role: UserRole,
    designation: String,
    phone: String,
    assignedClassName: String,
  ) {
    runAction(successMsg = "নতুন অ্যাকাউন্ট যুক্ত হয়েছে") {
      repository.createUser(fullName, username, password, role, designation, phone, assignedClassName)
    }
  }

  fun toggleUserActive(user: UserEntity, currentUserId: Long) {
    runAction(successMsg = "ব্যবহারকারীর অবস্থা হালনাগাদ হয়েছে") {
      repository.toggleUserActive(user, currentUserId)
    }
  }

  fun resetUserPassword(user: UserEntity, newPassword: String) {
    runAction(successMsg = "পাসওয়ার্ড রিসেট করা হয়েছে") {
      repository.resetUserPassword(user, newPassword)
    }
  }

  fun deleteUser(user: UserEntity, currentUserId: Long) {
    runAction(successMsg = "ব্যবহারকারী মুছে ফেলা হয়েছে") {
      repository.deleteUser(user, currentUserId)
    }
  }

  // --- Settings ---
  fun saveSettings(settings: SchoolSettingsEntity) {
    runAction(successMsg = "প্রতিষ্ঠানের তথ্য সংরক্ষিত হয়েছে") {
      repository.saveSettings(settings)
    }
  }

  // --- Classes & Subjects ---
  fun saveClass(schoolClass: ClassEntity) {
    runAction(successMsg = "শ্রেণি সংরক্ষিত হয়েছে") {
      repository.saveClass(schoolClass)
    }
  }

  fun deleteClass(schoolClass: ClassEntity) {
    runAction(successMsg = "শ্রেণি মুছে ফেলা হয়েছে") {
      repository.deleteClass(schoolClass)
    }
  }

  fun saveSubject(subject: SubjectEntity) {
    runAction(successMsg = "বিষয় সংরক্ষিত হয়েছে") {
      repository.saveSubject(subject)
    }
  }

  fun deleteSubject(subject: SubjectEntity) {
    runAction(successMsg = "বিষয় মুছে ফেলা হয়েছে") {
      repository.deleteSubject(subject)
    }
  }

  // --- Students ---
  fun saveStudent(student: StudentEntity, onSaved: () -> Unit = {}) {
    runAction(successMsg = "শিক্ষার্থীর তথ্য সংরক্ষিত হয়েছে", onSuccess = onSaved) {
      repository.saveStudent(student)
    }
  }

  fun deleteStudent(student: StudentEntity, onDeleted: () -> Unit = {}) {
    runAction(successMsg = "শিক্ষার্থী মুছে ফেলা হয়েছে", onSuccess = onDeleted) {
      repository.deleteStudent(student)
    }
  }

  // --- Exams ---
  fun saveExam(exam: ExamEntity) {
    runAction(successMsg = "পরীক্ষা সংরক্ষিত হয়েছে") {
      repository.saveExam(exam)
    }
  }

  fun toggleExamPublished(exam: ExamEntity) {
    val msg = if (exam.isPublished) "ফলাফল অপ্রকাশিত করা হয়েছে" else "ফলাফল প্রকাশিত হয়েছে"
    runAction(successMsg = msg) {
      repository.toggleExamPublished(exam)
    }
  }

  fun deleteExam(exam: ExamEntity) {
    runAction(successMsg = "পরীক্ষা মুছে ফেলা হয়েছে") {
      repository.deleteExam(exam)
    }
  }

  // --- Marks ---
  fun saveMarksBatch(
    examId: Long,
    subject: SubjectEntity,
    entries: List<MarkDraft>,
    enteredByUserId: Long,
  ) {
    runAction(successMsg = "${subject.name}-এর নম্বর সংরক্ষিত হয়েছে") {
      repository.saveMarksBatch(examId, subject, entries, enteredByUserId)
    }
  }

  // --- Utility ---
  fun loadSampleData(userId: Long) {
    runAction(successMsg = "নমুনা শ্রেণি, শিক্ষার্থী ও নম্বর যুক্ত হয়েছে") {
      repository.loadSampleData(userId)
    }
  }

  fun clearAcademicData() {
    runAction(successMsg = "সকল একাডেমিক তথ্য মুছে ফেলা হয়েছে") {
      repository.clearAcademicData()
    }
  }

  // --- Calculation Helpers ---
  fun computeClassSummary(
    data: SchoolDataSnapshot,
    examId: Long,
    classId: Long,
    sectionFilter: String? = null,
  ): ClassResultSummary {
    val classStudents = data.students.filter {
      it.classId == classId && (sectionFilter == null || sectionFilter == "সকল" || it.section == sectionFilter)
    }
    val classSubjects = data.subjects.filter { it.classId == classId }
    return ResultCalculator.computeClassSummary(
      examId = examId,
      classId = classId,
      students = classStudents,
      subjects = classSubjects,
      marks = data.marks,
    )
  }

  fun computeStudentResult(
    data: SchoolDataSnapshot,
    examId: Long,
    studentId: Long,
  ): StudentExamResult? {
    val student = data.students.firstOrNull { it.id == studentId } ?: return null
    val summary = computeClassSummary(data, examId, student.classId, null)
    summary.rankedResults.firstOrNull { it.student.id == studentId }?.let { return it }

    // If student has no marks yet, return unevaluated result shell
    val classSubjects = data.subjects.filter { it.classId == student.classId }
    return ResultCalculator.evaluateStudent(student, classSubjects, emptyMap())
  }

  private fun <T> runAction(
    successMsg: String?,
    onSuccess: () -> Unit = {},
    block: suspend () -> Result<T>,
  ) {
    viewModelScope.launch {
      _isBusy.value = true
      try {
        val result = block()
        result.fold(
          onSuccess = {
            if (!successMsg.isNullOrBlank()) {
              _feedback.emit(UiFeedback.Success(successMsg))
            }
            onSuccess()
          },
          onFailure = { err ->
            _feedback.emit(UiFeedback.Error(err.message ?: "একটি ত্রুটি ঘটেছে"))
          },
        )
      } finally {
        _isBusy.value = false
      }
    }
  }
}
