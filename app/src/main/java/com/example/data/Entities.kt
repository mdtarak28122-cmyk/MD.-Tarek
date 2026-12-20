package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class UserRole {
  ADMIN,
  TEACHER,
}

@Entity(
  tableName = "users",
  indices = [Index(value = ["username"], unique = true)],
)
data class UserEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val fullName: String,
  val username: String,
  val passwordHash: String,
  val role: String = UserRole.TEACHER.name,
  val designation: String = "সহকারী শিক্ষক",
  val phone: String = "",
  val assignedClassName: String = "",
  val isActive: Boolean = true,
  val createdAt: Long = System.currentTimeMillis(),
) {
  val roleEnum: UserRole
    get() = UserRole.entries.firstOrNull { it.name == role } ?: UserRole.TEACHER

  val isAdmin: Boolean
    get() = roleEnum == UserRole.ADMIN
}

@Entity(tableName = "school_settings")
data class SchoolSettingsEntity(
  @PrimaryKey val id: Int = 1,
  val schoolName: String = "আদর্শ উচ্চ বিদ্যালয়",
  val schoolNameEn: String = "Adarsha High School",
  val address: String = "ঢাকা, বাংলাদেশ",
  val eiin: String = "108245",
  val academicYear: String = "২০২৬",
  val establishedYear: String = "১৯৮৫",
  val principalName: String = "প্রধান শিক্ষক",
  val phone: String = "01700-000000",
  val email: String = "school@example.edu.bd",
  val passPercentage: Double = 33.0,
)

@Entity(
  tableName = "school_classes",
  indices = [Index(value = ["name"], unique = true)],
)
data class ClassEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val name: String,
  val numericOrder: Int = 6,
  val sectionsCsv: String = "ক,খ",
  val groupsCsv: String = "সাধারণ",
) {
  val sections: List<String>
    get() = sectionsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { listOf("ক") }

  val groups: List<String>
    get() = groupsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }.ifEmpty { listOf("সাধারণ") }
}

@Entity(
  tableName = "subjects",
  foreignKeys = [
    ForeignKey(
      entity = ClassEntity::class,
      parentColumns = ["id"],
      childColumns = ["classId"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
  indices = [Index(value = ["classId"])],
)
data class SubjectEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val classId: Long,
  val name: String,
  val code: String,
  val cqFull: Double = 70.0,
  val mcqFull: Double = 30.0,
  val practicalFull: Double = 0.0,
  val passMarks: Double = 33.0,
  val isOptional: Boolean = false,
  val sortOrder: Int = 0,
) {
  val fullMarks: Double
    get() = cqFull + mcqFull + practicalFull
}

@Entity(
  tableName = "students",
  foreignKeys = [
    ForeignKey(
      entity = ClassEntity::class,
      parentColumns = ["id"],
      childColumns = ["classId"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
  indices = [
    Index(value = ["classId"]),
    Index(value = ["classId", "section", "rollNumber"], unique = true),
  ],
)
data class StudentEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val classId: Long,
  val section: String = "ক",
  val rollNumber: Int,
  val registrationNo: String = "",
  val fullName: String,
  val fatherName: String = "",
  val motherName: String = "",
  val groupName: String = "সাধারণ",
  val gender: String = "ছাত্র",
  val dateOfBirth: String = "",
  val phone: String = "",
  val address: String = "",
  val bloodGroup: String = "",
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "exams")
data class ExamEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val name: String,
  val academicYear: String = "২০২৬",
  val termType: String = "সাময়িক",
  val examDate: String = "",
  val isPublished: Boolean = false,
  val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
  tableName = "marks",
  foreignKeys = [
    ForeignKey(
      entity = ExamEntity::class,
      parentColumns = ["id"],
      childColumns = ["examId"],
      onDelete = ForeignKey.CASCADE,
    ),
    ForeignKey(
      entity = StudentEntity::class,
      parentColumns = ["id"],
      childColumns = ["studentId"],
      onDelete = ForeignKey.CASCADE,
    ),
    ForeignKey(
      entity = SubjectEntity::class,
      parentColumns = ["id"],
      childColumns = ["subjectId"],
      onDelete = ForeignKey.CASCADE,
    ),
  ],
  indices = [
    Index(value = ["examId"]),
    Index(value = ["studentId"]),
    Index(value = ["subjectId"]),
    Index(value = ["examId", "studentId", "subjectId"], unique = true),
  ],
)
data class MarkEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val examId: Long,
  val studentId: Long,
  val subjectId: Long,
  val cqMark: Double = 0.0,
  val mcqMark: Double = 0.0,
  val practicalMark: Double = 0.0,
  val totalMark: Double = 0.0,
  val gradeLetter: String = "F",
  val gradePoint: Double = 0.0,
  val isAbsent: Boolean = false,
  val enteredByUserId: Long = 0L,
  val updatedAt: Long = System.currentTimeMillis(),
)
