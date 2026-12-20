package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SchoolDao {
  // --- Users ---
  @Query("SELECT * FROM users ORDER BY role ASC, fullName ASC")
  fun observeAllUsers(): Flow<List<UserEntity>>

  @Query("SELECT COUNT(*) FROM users")
  fun observeUserCount(): Flow<Int>

  @Query("SELECT COUNT(*) FROM users")
  suspend fun getUserCount(): Int

  @Query("SELECT * FROM users WHERE LOWER(username) = LOWER(:username) LIMIT 1")
  suspend fun getUserByUsername(username: String): UserEntity?

  @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
  fun observeUserById(id: Long): Flow<UserEntity?>

  @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
  suspend fun getUserById(id: Long): UserEntity?

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertUser(user: UserEntity): Long

  @Update
  suspend fun updateUser(user: UserEntity)

  @Delete
  suspend fun deleteUser(user: UserEntity)

  @Query("SELECT COUNT(*) FROM users WHERE role = 'ADMIN' AND isActive = 1")
  suspend fun countActiveAdmins(): Int

  // --- School Settings ---
  @Query("SELECT * FROM school_settings WHERE id = 1 LIMIT 1")
  fun observeSettings(): Flow<SchoolSettingsEntity?>

  @Query("SELECT * FROM school_settings WHERE id = 1 LIMIT 1")
  suspend fun getSettings(): SchoolSettingsEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSettings(settings: SchoolSettingsEntity)

  // --- Classes ---
  @Query("SELECT * FROM school_classes ORDER BY numericOrder ASC, name ASC")
  fun observeClasses(): Flow<List<ClassEntity>>

  @Query("SELECT * FROM school_classes ORDER BY numericOrder ASC, name ASC")
  suspend fun getClassesList(): List<ClassEntity>

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertClass(schoolClass: ClassEntity): Long

  @Update
  suspend fun updateClass(schoolClass: ClassEntity)

  @Delete
  suspend fun deleteClass(schoolClass: ClassEntity)

  // --- Subjects ---
  @Query("SELECT * FROM subjects ORDER BY classId ASC, sortOrder ASC, name ASC")
  fun observeAllSubjects(): Flow<List<SubjectEntity>>

  @Query("SELECT * FROM subjects WHERE classId = :classId ORDER BY sortOrder ASC, name ASC")
  fun observeSubjectsByClass(classId: Long): Flow<List<SubjectEntity>>

  @Query("SELECT * FROM subjects WHERE classId = :classId ORDER BY sortOrder ASC, name ASC")
  suspend fun getSubjectsByClass(classId: Long): List<SubjectEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertSubject(subject: SubjectEntity): Long

  @Update
  suspend fun updateSubject(subject: SubjectEntity)

  @Delete
  suspend fun deleteSubject(subject: SubjectEntity)

  // --- Students ---
  @Query("SELECT * FROM students ORDER BY classId ASC, section ASC, rollNumber ASC")
  fun observeAllStudents(): Flow<List<StudentEntity>>

  @Query("SELECT * FROM students WHERE classId = :classId ORDER BY section ASC, rollNumber ASC")
  fun observeStudentsByClass(classId: Long): Flow<List<StudentEntity>>

  @Query("SELECT * FROM students WHERE id = :studentId LIMIT 1")
  fun observeStudentById(studentId: Long): Flow<StudentEntity?>

  @Query("SELECT * FROM students WHERE id = :studentId LIMIT 1")
  suspend fun getStudentById(studentId: Long): StudentEntity?

  @Query("SELECT * FROM students WHERE classId = :classId AND section = :section AND rollNumber = :rollNumber LIMIT 1")
  suspend fun findStudentByRoll(classId: Long, section: String, rollNumber: Int): StudentEntity?

  @Query("SELECT COUNT(*) FROM students")
  suspend fun getStudentCount(): Int

  @Insert(onConflict = OnConflictStrategy.ABORT)
  suspend fun insertStudent(student: StudentEntity): Long

  @Update
  suspend fun updateStudent(student: StudentEntity)

  @Delete
  suspend fun deleteStudent(student: StudentEntity)

  // --- Exams ---
  @Query("SELECT * FROM exams ORDER BY createdAt DESC, id DESC")
  fun observeExams(): Flow<List<ExamEntity>>

  @Query("SELECT * FROM exams WHERE id = :examId LIMIT 1")
  suspend fun getExamById(examId: Long): ExamEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertExam(exam: ExamEntity): Long

  @Update
  suspend fun updateExam(exam: ExamEntity)

  @Delete
  suspend fun deleteExam(exam: ExamEntity)

  // --- Marks ---
  @Query("SELECT * FROM marks")
  fun observeAllMarks(): Flow<List<MarkEntity>>

  @Query("SELECT * FROM marks WHERE examId = :examId")
  fun observeMarksByExam(examId: Long): Flow<List<MarkEntity>>

  @Query("SELECT * FROM marks WHERE examId = :examId AND subjectId = :subjectId")
  fun observeMarksByExamAndSubject(examId: Long, subjectId: Long): Flow<List<MarkEntity>>

  @Query("SELECT * FROM marks WHERE studentId = :studentId")
  fun observeMarksByStudent(studentId: Long): Flow<List<MarkEntity>>

  @Query("SELECT * FROM marks WHERE examId = :examId AND studentId = :studentId AND subjectId = :subjectId LIMIT 1")
  suspend fun getMark(examId: Long, studentId: Long, subjectId: Long): MarkEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertMark(mark: MarkEntity): Long

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertMarks(marks: List<MarkEntity>)

  @Query("DELETE FROM marks WHERE examId = :examId AND studentId = :studentId AND subjectId = :subjectId")
  suspend fun deleteMark(examId: Long, studentId: Long, subjectId: Long)

  // --- Bulk Reset (for Admin utility) ---
  @Query("DELETE FROM marks")
  suspend fun clearMarks()

  @Query("DELETE FROM students")
  suspend fun clearStudents()

  @Query("DELETE FROM subjects")
  suspend fun clearSubjects()

  @Query("DELETE FROM school_classes")
  suspend fun clearClasses()

  @Query("DELETE FROM exams")
  suspend fun clearExams()
}
