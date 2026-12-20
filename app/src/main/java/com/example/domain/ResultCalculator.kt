package com.example.domain

import com.example.data.MarkEntity
import com.example.data.StudentEntity
import com.example.data.SubjectEntity
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt

data class SubjectGrade(
  val letter: String,
  val point: Double,
)

data class SubjectResultRow(
  val subject: SubjectEntity,
  val mark: MarkEntity?,
  val totalMark: Double,
  val gradeLetter: String,
  val gradePoint: Double,
  val isAbsent: Boolean,
  val isPassed: Boolean,
)

data class StudentExamResult(
  val student: StudentEntity,
  val rows: List<SubjectResultRow>,
  val totalFullMarks: Double,
  val totalObtainedMarks: Double,
  val percentage: Double,
  val gpaWithoutOptional: Double,
  val optionalBonus: Double,
  val gpa: Double,
  val finalGrade: String,
  val isPassed: Boolean,
  val failedCount: Int,
  val meritPosition: Int = 0,
  val enteredSubjectCount: Int = 0,
  val totalSubjectCount: Int = 0,
)

data class ClassResultSummary(
  val examId: Long,
  val classId: Long,
  val totalStudents: Int,
  val evaluatedStudents: Int,
  val passedCount: Int,
  val failedCount: Int,
  val passRatePercent: Double,
  val gpa5Count: Int,
  val highestMarks: Double,
  val averageMarks: Double,
  val gradeDistribution: Map<String, Int>,
  val rankedResults: List<StudentExamResult>,
)

object ResultCalculator {
  val GRADE_ORDER = listOf("A+", "A", "A-", "B", "C", "D", "F")

  fun calculateSubjectGrade(
    obtainedTotal: Double,
    fullMarks: Double,
    passMarks: Double,
    isAbsent: Boolean,
  ): SubjectGrade {
    if (isAbsent || fullMarks <= 0.0) return SubjectGrade("F", 0.0)
    if (obtainedTotal < passMarks) return SubjectGrade("F", 0.0)
    val percent = (obtainedTotal / fullMarks) * 100.0
    return when {
      percent >= 80.0 -> SubjectGrade("A+", 5.0)
      percent >= 70.0 -> SubjectGrade("A", 4.0)
      percent >= 60.0 -> SubjectGrade("A-", 3.5)
      percent >= 50.0 -> SubjectGrade("B", 3.0)
      percent >= 40.0 -> SubjectGrade("C", 2.0)
      percent >= 33.0 -> SubjectGrade("D", 1.0)
      else -> SubjectGrade("F", 0.0)
    }
  }

  fun letterFromGpa(gpa: Double, isPassed: Boolean): String {
    if (!isPassed) return "F"
    return when {
      gpa >= 5.0 -> "A+"
      gpa >= 4.0 -> "A"
      gpa >= 3.5 -> "A-"
      gpa >= 3.0 -> "B"
      gpa >= 2.0 -> "C"
      gpa >= 1.0 -> "D"
      else -> "F"
    }
  }

  fun evaluateStudent(
    student: StudentEntity,
    subjects: List<SubjectEntity>,
    marksBySubjectId: Map<Long, MarkEntity>,
  ): StudentExamResult {
    val orderedSubjects = subjects.sortedWith(compareBy({ it.isOptional }, { it.sortOrder }, { it.name }))
    val rows = orderedSubjects.map { subject ->
      val mark = marksBySubjectId[subject.id]
      if (mark == null) {
        SubjectResultRow(
          subject = subject,
          mark = null,
          totalMark = 0.0,
          gradeLetter = "-",
          gradePoint = 0.0,
          isAbsent = false,
          isPassed = false,
        )
      } else {
        val grade = calculateSubjectGrade(
          obtainedTotal = mark.totalMark,
          fullMarks = subject.fullMarks,
          passMarks = subject.passMarks,
          isAbsent = mark.isAbsent,
        )
        SubjectResultRow(
          subject = subject,
          mark = mark,
          totalMark = if (mark.isAbsent) 0.0 else mark.totalMark,
          gradeLetter = grade.letter,
          gradePoint = grade.point,
          isAbsent = mark.isAbsent,
          isPassed = !mark.isAbsent && grade.point > 0.0,
        )
      }
    }

    val enteredCount = rows.count { it.mark != null }
    val compulsoryRows = rows.filter { !it.subject.isOptional }
    val optionalRows = rows.filter { it.subject.isOptional }

    val compulsoryFailed = compulsoryRows.count { it.mark == null || !it.isPassed }
    val hasMarks = enteredCount > 0
    val isPassed = hasMarks && compulsoryRows.isNotEmpty() && compulsoryFailed == 0

    val totalFull = rows.sumOf { it.subject.fullMarks }
    val totalObtained = rows.sumOf { it.totalMark }
    val percentage = if (totalFull > 0.0) (totalObtained / totalFull) * 100.0 else 0.0

    val baseGpa = if (compulsoryRows.isNotEmpty() && isPassed) {
      compulsoryRows.sumOf { it.gradePoint } / compulsoryRows.size
    } else {
      0.0
    }

    val optionalBonusPoints = optionalRows.sumOf { row ->
      if (row.mark != null && row.isPassed && row.gradePoint > 2.0) {
        row.gradePoint - 2.0
      } else {
        0.0
      }
    }

    val finalGpa = if (isPassed && compulsoryRows.isNotEmpty()) {
      val withBonus = (compulsoryRows.sumOf { it.gradePoint } + optionalBonusPoints) / compulsoryRows.size
      min(5.0, round2(withBonus))
    } else {
      0.0
    }

    val finalGrade = letterFromGpa(finalGpa, isPassed)
    val failedCount = compulsoryRows.count { it.mark != null && !it.isPassed } +
      compulsoryRows.count { it.mark == null }

    return StudentExamResult(
      student = student,
      rows = rows,
      totalFullMarks = totalFull,
      totalObtainedMarks = totalObtained,
      percentage = round2(percentage),
      gpaWithoutOptional = round2(baseGpa),
      optionalBonus = round2(optionalBonusPoints),
      gpa = finalGpa,
      finalGrade = if (hasMarks) finalGrade else "-",
      isPassed = isPassed,
      failedCount = if (hasMarks) failedCount else 0,
      enteredSubjectCount = enteredCount,
      totalSubjectCount = orderedSubjects.size,
    )
  }

  fun computeClassSummary(
    examId: Long,
    classId: Long,
    students: List<StudentEntity>,
    subjects: List<SubjectEntity>,
    marks: List<MarkEntity>,
  ): ClassResultSummary {
    val marksByStudent = marks.filter { it.examId == examId }.groupBy { it.studentId }
    val evaluated = students.map { student ->
      val studentMarks = marksByStudent[student.id].orEmpty().associateBy { it.subjectId }
      evaluateStudent(student, subjects, studentMarks)
    }

    val withMarks = evaluated.filter { it.enteredSubjectCount > 0 }
    val sorted = withMarks.sortedWith(
      compareByDescending<StudentExamResult> { it.isPassed }
        .thenByDescending { if (it.isPassed) it.gpa else 0.0 }
        .thenBy { if (!it.isPassed) it.failedCount else 0 }
        .thenByDescending { it.totalObtainedMarks }
        .thenBy { it.student.rollNumber },
    )

    val ranked = sorted.mapIndexed { index, result ->
      result.copy(meritPosition = if (result.isPassed) index + 1 else 0)
    }

    val passedCount = ranked.count { it.isPassed }
    val failedCount = ranked.count { !it.isPassed }
    val passRate = if (ranked.isNotEmpty()) (passedCount.toDouble() / ranked.size) * 100.0 else 0.0
    val gpa5Count = ranked.count { it.isPassed && it.gpa >= 5.0 }
    val highest = ranked.maxOfOrNull { it.totalObtainedMarks } ?: 0.0
    val average = if (ranked.isNotEmpty()) ranked.map { it.totalObtainedMarks }.average() else 0.0

    val dist = linkedMapOf<String, Int>()
    GRADE_ORDER.forEach { dist[it] = 0 }
    ranked.forEach { res ->
      if (dist.containsKey(res.finalGrade)) {
        dist[res.finalGrade] = (dist[res.finalGrade] ?: 0) + 1
      }
    }

    return ClassResultSummary(
      examId = examId,
      classId = classId,
      totalStudents = students.size,
      evaluatedStudents = ranked.size,
      passedCount = passedCount,
      failedCount = failedCount,
      passRatePercent = round2(passRate),
      gpa5Count = gpa5Count,
      highestMarks = highest,
      averageMarks = round2(average),
      gradeDistribution = dist,
      rankedResults = ranked,
    )
  }

  fun round2(value: Double): Double {
    return (value * 100.0).roundToInt() / 100.0
  }

  fun formatMark(value: Double): String {
    return if (value % 1.0 == 0.0) {
      value.toInt().toString()
    } else {
      String.format(Locale.US, "%.1f", value)
    }
  }

  fun formatGpa(value: Double): String {
    return String.format(Locale.US, "%.2f", value)
  }

  fun gradeDescriptionBn(letter: String): String = when (letter) {
    "A+" -> "অসাধারণ"
    "A" -> "অত্যন্ত ভালো"
    "A-" -> "ভালো"
    "B" -> "সন্তোষজনক"
    "C" -> "মোটামুটি"
    "D" -> "উত্তীর্ণ"
    "F" -> "অকৃতকার্য"
    else -> "অমূল্যায়িত"
  }

  fun toBengaliDigits(input: Any): String {
    val map = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    return input.toString().map { ch ->
      if (ch in '0'..'9') map[ch - '0'] else ch
    }.joinToString("")
  }
}
