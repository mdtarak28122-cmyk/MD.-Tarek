package com.example.data

import com.example.domain.ResultCalculator
import kotlinx.coroutines.flow.Flow

class SchoolRepository(
  private val dao: SchoolDao,
  private val sessionManager: SessionManager,
) {
  val loggedInUserId: Flow<Long?> = sessionManager.loggedInUserId
  val userCount: Flow<Int> = dao.observeUserCount()
  val allUsers: Flow<List<UserEntity>> = dao.observeAllUsers()
  val settings: Flow<SchoolSettingsEntity?> = dao.observeSettings()
  val classes: Flow<List<ClassEntity>> = dao.observeClasses()
  val allSubjects: Flow<List<SubjectEntity>> = dao.observeAllSubjects()
  val allStudents: Flow<List<StudentEntity>> = dao.observeAllStudents()
  val exams: Flow<List<ExamEntity>> = dao.observeExams()
  val allMarks: Flow<List<MarkEntity>> = dao.observeAllMarks()

  fun observeUser(id: Long): Flow<UserEntity?> = dao.observeUserById(id)

  // --- First-run Admin Setup & Authentication ---
  suspend fun setupInitialAdmin(
    schoolName: String,
    eiin: String,
    academicYear: String,
    adminName: String,
    username: String,
    password: String,
    includeSampleData: Boolean,
  ): Result<UserEntity> {
    return runCatching {
      require(schoolName.isNotBlank()) { "বিদ্যালয়ের নাম লিখুন" }
      require(adminName.isNotBlank()) { "অ্যাডমিনের নাম লিখুন" }
      require(username.trim().length >= 3) { "ইউজারনেম কমপক্ষে ৩ অক্ষরের হতে হবে" }
      require(password.length >= 6) { "পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে" }
      require(dao.getUserCount() == 0) { "অ্যাডমিন অ্যাকাউন্ট ইতিমধ্যে তৈরি হয়েছে" }

      dao.upsertSettings(
        SchoolSettingsEntity(
          id = 1,
          schoolName = schoolName.trim(),
          eiin = eiin.trim().ifEmpty { "000000" },
          academicYear = academicYear.trim().ifEmpty { "২০২৬" },
          principalName = adminName.trim(),
        ),
      )

      val hash = PasswordHasher.hash(password.toCharArray())
      val userId = dao.insertUser(
        UserEntity(
          fullName = adminName.trim(),
          username = username.trim().lowercase(),
          passwordHash = hash,
          role = UserRole.ADMIN.name,
          designation = "প্রধান শিক্ষক / অ্যাডমিন",
          isActive = true,
        ),
      )

      if (includeSampleData) {
        SampleDataSeeder.seed(dao, userId)
      }

      val user = dao.getUserById(userId) ?: error("অ্যাকাউন্ট তৈরি করা যায়নি")
      sessionManager.saveSession(userId)
      user
    }
  }

  suspend fun login(username: String, password: String): Result<UserEntity> {
    return runCatching {
      require(username.isNotBlank() && password.isNotBlank()) {
        "ইউজারনেম ও পাসওয়ার্ড লিখুন"
      }
      val user = dao.getUserByUsername(username.trim())
        ?: error("ইউজারনেম বা পাসওয়ার্ড সঠিক নয়")
      if (!user.isActive) {
        error("এই অ্যাকাউন্টটি নিষ্ক্রিয় করা হয়েছে। অ্যাডমিনের সাথে যোগাযোগ করুন।")
      }
      if (!PasswordHasher.verify(password.toCharArray(), user.passwordHash)) {
        error("ইউজারনেম বা পাসওয়ার্ড সঠিক নয়")
      }
      sessionManager.saveSession(user.id)
      user
    }
  }

  suspend fun logout() {
    sessionManager.clearSession()
  }

  suspend fun changePassword(
    userId: Long,
    currentPassword: String,
    newPassword: String,
  ): Result<Unit> {
    return runCatching {
      require(newPassword.length >= 6) { "নতুন পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে" }
      val user = dao.getUserById(userId) ?: error("ব্যবহারকারী পাওয়া যায়নি")
      if (!PasswordHasher.verify(currentPassword.toCharArray(), user.passwordHash)) {
        error("বর্তমান পাসওয়ার্ড সঠিক নয়")
      }
      val newHash = PasswordHasher.hash(newPassword.toCharArray())
      dao.updateUser(user.copy(passwordHash = newHash))
    }
  }

  // --- Teacher & Admin User Management ---
  suspend fun createUser(
    fullName: String,
    username: String,
    password: String,
    role: UserRole,
    designation: String,
    phone: String,
    assignedClassName: String,
  ): Result<Long> {
    return runCatching {
      require(fullName.isNotBlank()) { "নাম লিখুন" }
      require(username.trim().length >= 3) { "ইউজারনেম কমপক্ষে ৩ অক্ষরের হতে হবে" }
      require(password.length >= 6) { "পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে" }
      if (dao.getUserByUsername(username.trim()) != null) {
        error("এই ইউজারনেম ইতিমধ্যে ব্যবহৃত হয়েছে")
      }
      dao.insertUser(
        UserEntity(
          fullName = fullName.trim(),
          username = username.trim().lowercase(),
          passwordHash = PasswordHasher.hash(password.toCharArray()),
          role = role.name,
          designation = designation.trim().ifEmpty {
            if (role == UserRole.ADMIN) "অ্যাডমিন" else "সহকারী শিক্ষক"
          },
          phone = phone.trim(),
          assignedClassName = assignedClassName.trim(),
          isActive = true,
        ),
      )
    }
  }

  suspend fun toggleUserActive(user: UserEntity, currentUserId: Long): Result<Unit> {
    return runCatching {
      if (user.id == currentUserId) error("নিজের অ্যাকাউন্ট নিষ্ক্রিয় করা যাবে না")
      if (user.isAdmin && user.isActive && dao.countActiveAdmins() <= 1) {
        error("কমপক্ষে একজন সক্রিয় অ্যাডমিন থাকতে হবে")
      }
      dao.updateUser(user.copy(isActive = !user.isActive))
    }
  }

  suspend fun resetUserPassword(user: UserEntity, newPassword: String): Result<Unit> {
    return runCatching {
      require(newPassword.length >= 6) { "পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে" }
      dao.updateUser(user.copy(passwordHash = PasswordHasher.hash(newPassword.toCharArray())))
    }
  }

  suspend fun deleteUser(user: UserEntity, currentUserId: Long): Result<Unit> {
    return runCatching {
      if (user.id == currentUserId) error("নিজের অ্যাকাউন্ট মুছা যাবে না")
      if (user.isAdmin && dao.countActiveAdmins() <= 1) {
        error("শেষ অ্যাডমিন অ্যাকাউন্ট মুছা যাবে না")
      }
      dao.deleteUser(user)
    }
  }

  // --- School Settings ---
  suspend fun saveSettings(settings: SchoolSettingsEntity): Result<Unit> {
    return runCatching {
      require(settings.schoolName.isNotBlank()) { "বিদ্যালয়ের নাম খালি রাখা যাবে না" }
      dao.upsertSettings(settings.copy(id = 1))
    }
  }

  // --- Classes ---
  suspend fun saveClass(schoolClass: ClassEntity): Result<Long> {
    return runCatching {
      require(schoolClass.name.isNotBlank()) { "শ্রেণির নাম লিখুন" }
      if (schoolClass.id == 0L) {
        dao.insertClass(schoolClass.copy(name = schoolClass.name.trim()))
      } else {
        dao.updateClass(schoolClass.copy(name = schoolClass.name.trim()))
        schoolClass.id
      }
    }
  }

  suspend fun deleteClass(schoolClass: ClassEntity): Result<Unit> {
    return runCatching { dao.deleteClass(schoolClass) }
  }

  // --- Subjects ---
  suspend fun saveSubject(subject: SubjectEntity): Result<Long> {
    return runCatching {
      require(subject.name.isNotBlank()) { "বিষয়ের নাম লিখুন" }
      require(subject.fullMarks > 0.0) { "পূর্ণমান ০-এর বেশি হতে হবে" }
      require(subject.passMarks in 0.0..subject.fullMarks) { "পাস নম্বর সঠিক নয়" }
      if (subject.id == 0L) {
        dao.insertSubject(subject.copy(name = subject.name.trim(), code = subject.code.trim()))
      } else {
        dao.updateSubject(subject.copy(name = subject.name.trim(), code = subject.code.trim()))
        subject.id
      }
    }
  }

  suspend fun deleteSubject(subject: SubjectEntity): Result<Unit> {
    return runCatching { dao.deleteSubject(subject) }
  }

  // --- Students ---
  suspend fun saveStudent(student: StudentEntity): Result<Long> {
    return runCatching {
      require(student.fullName.isNotBlank()) { "শিক্ষার্থীর নাম লিখুন" }
      require(student.rollNumber > 0) { "সঠিক রোল নম্বর লিখুন" }
      val duplicate = dao.findStudentByRoll(student.classId, student.section.trim(), student.rollNumber)
      if (duplicate != null && duplicate.id != student.id) {
        error("এই শ্রেণি ও শাখায় রোল ${ResultCalculator.toBengaliDigits(student.rollNumber)} ইতিমধ্যে আছে")
      }
      val normalized = student.copy(
        fullName = student.fullName.trim(),
        section = student.section.trim().ifEmpty { "ক" },
        groupName = student.groupName.trim().ifEmpty { "সাধারণ" },
        fatherName = student.fatherName.trim(),
        motherName = student.motherName.trim(),
        registrationNo = student.registrationNo.trim(),
        phone = student.phone.trim(),
        address = student.address.trim(),
      )
      if (normalized.id == 0L) {
        dao.insertStudent(normalized)
      } else {
        dao.updateStudent(normalized)
        normalized.id
      }
    }
  }

  suspend fun deleteStudent(student: StudentEntity): Result<Unit> {
    return runCatching { dao.deleteStudent(student) }
  }

  // --- Exams ---
  suspend fun saveExam(exam: ExamEntity): Result<Long> {
    return runCatching {
      require(exam.name.isNotBlank()) { "পরীক্ষার নাম লিখুন" }
      if (exam.id == 0L) {
        dao.insertExam(exam.copy(name = exam.name.trim()))
      } else {
        dao.updateExam(exam.copy(name = exam.name.trim()))
        exam.id
      }
    }
  }

  suspend fun toggleExamPublished(exam: ExamEntity): Result<Unit> {
    return runCatching {
      dao.updateExam(exam.copy(isPublished = !exam.isPublished))
    }
  }

  suspend fun deleteExam(exam: ExamEntity): Result<Unit> {
    return runCatching { dao.deleteExam(exam) }
  }

  // --- Marks ---
  suspend fun saveMarksBatch(
    examId: Long,
    subject: SubjectEntity,
    entries: List<MarkDraft>,
    enteredByUserId: Long,
  ): Result<Unit> {
    return runCatching {
      val toSave = mutableListOf<MarkEntity>()
      for (draft in entries) {
        if (!draft.isAbsent && !draft.hasAnyValue) {
          dao.deleteMark(examId, draft.studentId, subject.id)
          continue
        }
        val cq = if (draft.isAbsent) 0.0 else draft.cq.coerceIn(0.0, subject.cqFull)
        val mcq = if (draft.isAbsent) 0.0 else draft.mcq.coerceIn(0.0, subject.mcqFull)
        val practical = if (draft.isAbsent) 0.0 else draft.practical.coerceIn(0.0, subject.practicalFull)
        val total = cq + mcq + practical
        val grade = ResultCalculator.calculateSubjectGrade(
          obtainedTotal = total,
          fullMarks = subject.fullMarks,
          passMarks = subject.passMarks,
          isAbsent = draft.isAbsent,
        )
        val existing = dao.getMark(examId, draft.studentId, subject.id)
        toSave.add(
          MarkEntity(
            id = existing?.id ?: 0L,
            examId = examId,
            studentId = draft.studentId,
            subjectId = subject.id,
            cqMark = cq,
            mcqMark = mcq,
            practicalMark = practical,
            totalMark = total,
            gradeLetter = grade.letter,
            gradePoint = grade.point,
            isAbsent = draft.isAbsent,
            enteredByUserId = enteredByUserId,
            updatedAt = System.currentTimeMillis(),
          ),
        )
      }
      if (toSave.isNotEmpty()) {
        dao.upsertMarks(toSave)
      }
    }
  }

  // --- Utility ---
  suspend fun loadSampleData(userId: Long): Result<Unit> {
    return runCatching { SampleDataSeeder.seed(dao, userId) }
  }

  suspend fun clearAcademicData(): Result<Unit> {
    return runCatching {
      dao.clearMarks()
      dao.clearStudents()
      dao.clearSubjects()
      dao.clearClasses()
      dao.clearExams()
    }
  }
}

data class MarkDraft(
  val studentId: Long,
  val cq: Double,
  val mcq: Double,
  val practical: Double,
  val isAbsent: Boolean,
  val hasAnyValue: Boolean,
)
