package com.example.data

import com.example.domain.ResultCalculator

object SampleDataSeeder {
  suspend fun seed(dao: SchoolDao, createdByUserId: Long) {
    if (dao.getClassesList().isNotEmpty()) return

    val class6Id = dao.insertClass(
      ClassEntity(name = "ষষ্ঠ শ্রেণি", numericOrder = 6, sectionsCsv = "ক,খ", groupsCsv = "সাধারণ"),
    )
    val class7Id = dao.insertClass(
      ClassEntity(name = "সপ্তম শ্রেণি", numericOrder = 7, sectionsCsv = "ক,খ", groupsCsv = "সাধারণ"),
    )
    val class8Id = dao.insertClass(
      ClassEntity(name = "অষ্টম শ্রেণি", numericOrder = 8, sectionsCsv = "ক,খ", groupsCsv = "সাধারণ"),
    )
    val class9Id = dao.insertClass(
      ClassEntity(
        name = "নবম শ্রেণি",
        numericOrder = 9,
        sectionsCsv = "ক,খ",
        groupsCsv = "বিজ্ঞান,মানবিক,ব্যবসায় শিক্ষা",
      ),
    )
    val class10Id = dao.insertClass(
      ClassEntity(
        name = "দশম শ্রেণি",
        numericOrder = 10,
        sectionsCsv = "ক,খ",
        groupsCsv = "বিজ্ঞান,মানবিক,ব্যবসায় শিক্ষা",
      ),
    )

    // Standard subjects per class
    val subjects6 = listOf(
      SubjectEntity(classId = class6Id, name = "বাংলা", code = "101", cqFull = 70.0, mcqFull = 30.0, passMarks = 33.0, sortOrder = 1),
      SubjectEntity(classId = class6Id, name = "ইংরেজি", code = "107", cqFull = 100.0, mcqFull = 0.0, passMarks = 33.0, sortOrder = 2),
      SubjectEntity(classId = class6Id, name = "গণিত", code = "109", cqFull = 70.0, mcqFull = 30.0, passMarks = 33.0, sortOrder = 3),
      SubjectEntity(classId = class6Id, name = "বিজ্ঞান", code = "127", cqFull = 70.0, mcqFull = 30.0, passMarks = 33.0, sortOrder = 4),
      SubjectEntity(classId = class6Id, name = "তথ্য ও যোগাযোগ প্রযুক্তি", code = "154", cqFull = 50.0, mcqFull = 25.0, practicalFull = 25.0, passMarks = 33.0, sortOrder = 5),
      SubjectEntity(classId = class6Id, name = "ধর্ম ও নৈতিক শিক্ষা", code = "111", cqFull = 70.0, mcqFull = 30.0, passMarks = 33.0, sortOrder = 6),
    )
    val subjects6Ids = subjects6.map { dao.insertSubject(it) }

    val subjects78Ids = mutableMapOf<Long, List<Long>>()
    for (cid in listOf(class7Id, class8Id)) {
      val list = listOf(
        SubjectEntity(classId = cid, name = "বাংলা", code = "101", cqFull = 70.0, mcqFull = 30.0, passMarks = 33.0, sortOrder = 1),
        SubjectEntity(classId = cid, name = "ইংরেজি", code = "107", cqFull = 100.0, mcqFull = 0.0, passMarks = 33.0, sortOrder = 2),
        SubjectEntity(classId = cid, name = "গণিত", code = "109", cqFull = 70.0, mcqFull = 30.0, passMarks = 33.0, sortOrder = 3),
        SubjectEntity(classId = cid, name = "বিজ্ঞান", code = "127", cqFull = 70.0, mcqFull = 30.0, passMarks = 33.0, sortOrder = 4),
        SubjectEntity(classId = cid, name = "বাংলাদেশ ও বিশ্বপরিচয়", code = "150", cqFull = 70.0, mcqFull = 30.0, passMarks = 33.0, sortOrder = 5),
        SubjectEntity(classId = cid, name = "তথ্য ও যোগাযোগ প্রযুক্তি", code = "154", cqFull = 50.0, mcqFull = 25.0, practicalFull = 25.0, passMarks = 33.0, sortOrder = 6),
      )
      subjects78Ids[cid] = list.map { dao.insertSubject(it) }
    }

    val subjects910Ids = mutableMapOf<Long, List<Long>>()
    for (cid in listOf(class9Id, class10Id)) {
      val list = listOf(
        SubjectEntity(classId = cid, name = "বাংলা", code = "101", cqFull = 70.0, mcqFull = 30.0, passMarks = 33.0, sortOrder = 1),
        SubjectEntity(classId = cid, name = "ইংরেজি", code = "107", cqFull = 100.0, mcqFull = 0.0, passMarks = 33.0, sortOrder = 2),
        SubjectEntity(classId = cid, name = "গণিত", code = "109", cqFull = 70.0, mcqFull = 30.0, passMarks = 33.0, sortOrder = 3),
        SubjectEntity(classId = cid, name = "পদার্থবিজ্ঞান", code = "136", cqFull = 50.0, mcqFull = 25.0, practicalFull = 25.0, passMarks = 33.0, sortOrder = 4),
        SubjectEntity(classId = cid, name = "রসায়ন", code = "137", cqFull = 50.0, mcqFull = 25.0, practicalFull = 25.0, passMarks = 33.0, sortOrder = 5),
        SubjectEntity(classId = cid, name = "তথ্য ও যোগাযোগ প্রযুক্তি", code = "154", cqFull = 50.0, mcqFull = 25.0, practicalFull = 25.0, passMarks = 33.0, sortOrder = 6),
        SubjectEntity(classId = cid, name = "উচ্চতর গণিত (৪র্থ)", code = "126", cqFull = 50.0, mcqFull = 25.0, practicalFull = 25.0, passMarks = 33.0, isOptional = true, sortOrder = 7),
      )
      subjects910Ids[cid] = list.map { dao.insertSubject(it) }
    }

    // Exams
    val settings = dao.getSettings() ?: SchoolSettingsEntity()
    val halfYearlyId = dao.insertExam(
      ExamEntity(
        name = "অর্ধবার্ষিক পরীক্ষা",
        academicYear = settings.academicYear,
        termType = "অর্ধবার্ষিক",
        examDate = "জুন ২০২৬",
        isPublished = true,
      ),
    )
    dao.insertExam(
      ExamEntity(
        name = "বার্ষিক পরীক্ষা",
        academicYear = settings.academicYear,
        termType = "বার্ষিক",
        examDate = "নভেম্বর ২০২৬",
        isPublished = false,
      ),
    )

    // Sample students for Class 10 (Section ক) — rich merit list demo
    val class10Students = listOf(
      Triple(1, "তানজীম আহমেদ রাফি", "মো. কামরুল ইসলাম" to "নাসরিন আক্তার"),
      Triple(2, "নুসরাত জাহান মীম", "মো. রফিকুল ইসলাম" to "ফাতেমা বেগম"),
      Triple(3, "সাদিকুর রহমান", "আব্দুর রহমান" to "সালমা খাতুন"),
      Triple(4, "ফারজানা ইয়াসমিন", "মো. জহিরুল ইসলাম" to "রোকেয়া বেগম"),
      Triple(5, "মেহেদী হাসান শুভ", "মো. শফিকুল আলম" to "হাসিনা আক্তার"),
      Triple(6, "তাসনিম তাবাসসুম", "মো. আনোয়ার হোসেন" to "শাহনাজ পারভীন"),
      Triple(7, "আরিফুল ইসলাম", "মো. নুরুল ইসলাম" to "আমেনা খাতুন"),
      Triple(8, "সুমাইয়া আক্তার", "মো. সাইফুল ইসলাম" to "মরিয়ম বেগম"),
    )

    val class10MarksProfile = listOf(
      listOf(92.0, 88.0, 95.0, 91.0, 89.0, 94.0, 90.0), // GPA 5.00
      listOf(87.0, 84.0, 86.0, 82.0, 85.0, 90.0, 88.0), // GPA 5.00
      listOf(80.0, 76.0, 85.0, 83.0, 78.0, 88.0, 84.0), // GPA 5.00 with bonus
      listOf(75.0, 72.0, 74.0, 71.0, 76.0, 81.0, 73.0), // A
      listOf(66.0, 62.0, 68.0, 64.0, 65.0, 74.0, 70.0), // A-
      listOf(58.0, 54.0, 56.0, 52.0, 55.0, 68.0, 62.0), // B
      listOf(46.0, 44.0, 48.0, 42.0, 47.0, 58.0, 51.0), // C
      listOf(54.0, 28.0, 45.0, 50.0, 49.0, 62.0, 55.0), // Failed in English
    )

    val class10SubjectList = dao.getSubjectsByClass(class10Id)
    val marksToInsert = mutableListOf<MarkEntity>()

    class10Students.forEachIndexed { idx, (roll, name, parents) ->
      val sid = dao.insertStudent(
        StudentEntity(
          classId = class10Id,
          section = "ক",
          rollNumber = roll,
          registrationNo = "2026100${roll}",
          fullName = name,
          fatherName = parents.first,
          motherName = parents.second,
          groupName = "বিজ্ঞান",
          gender = if (idx % 2 == 0) "ছাত্র" else "ছাত্রী",
          dateOfBirth = "1${idx % 9}-0${(idx % 9) + 1}-2010",
          phone = "01711-2345${10 + roll}",
          address = "ধানমন্ডি, ঢাকা",
          bloodGroup = listOf("A+", "B+", "O+", "AB+")[idx % 4],
        ),
      )
      val scores = class10MarksProfile[idx]
      class10SubjectList.forEachIndexed { sIdx, subj ->
        val targetTotal = scores.getOrElse(sIdx) { 60.0 }
        val cq = if (subj.practicalFull > 0.0) (targetTotal * 0.48).toInt().toDouble()
          else if (subj.mcqFull > 0.0) (targetTotal * 0.68).toInt().toDouble()
          else targetTotal
        val prac = if (subj.practicalFull > 0.0) minOf(subj.practicalFull, (targetTotal * 0.27).toInt().toDouble()) else 0.0
        val mcq = if (subj.mcqFull > 0.0) (targetTotal - cq - prac).coerceIn(0.0, subj.mcqFull) else 0.0
        val finalCq = (targetTotal - mcq - prac).coerceIn(0.0, subj.cqFull)
        val total = finalCq + mcq + prac
        val grade = ResultCalculator.calculateSubjectGrade(total, subj.fullMarks, subj.passMarks, false)
        marksToInsert.add(
          MarkEntity(
            examId = halfYearlyId,
            studentId = sid,
            subjectId = subj.id,
            cqMark = finalCq,
            mcqMark = mcq,
            practicalMark = prac,
            totalMark = total,
            gradeLetter = grade.letter,
            gradePoint = grade.point,
            isAbsent = false,
            enteredByUserId = createdByUserId,
          ),
        )
      }
    }

    // Sample students for Class 6, 7, 8, 9
    val extraClass6 = listOf(
      Triple(1, "নাফিসা ইসলাম", "মো. তারিকুল ইসলাম" to "রুবিনা ইয়াসমিন"),
      Triple(2, "রাফসান মাহমুদ", "মো. মাহমুদুল হাসান" to "তাহমিনা আক্তার"),
      Triple(3, "আফিফা সুলতানা", "মো. সাইদুর রহমান" to "শামীমা আক্তার"),
    )
    val c6Subjects = dao.getSubjectsByClass(class6Id)
    extraClass6.forEachIndexed { idx, (roll, name, parents) ->
      val sid = dao.insertStudent(
        StudentEntity(
          classId = class6Id,
          section = "ক",
          rollNumber = roll,
          registrationNo = "2026060$roll",
          fullName = name,
          fatherName = parents.first,
          motherName = parents.second,
          groupName = "সাধারণ",
          gender = if (idx == 1) "ছাত্র" else "ছাত্রী",
          phone = "01812-3400${10 + roll}",
          address = "মিরপুর, ঢাকা",
        ),
      )
      val base = listOf(88.0, 76.0, 64.0)[idx]
      c6Subjects.forEachIndexed { sIdx, subj ->
        val target = (base + (sIdx % 3) * 3 - 2).coerceIn(35.0, subj.fullMarks)
        val prac = if (subj.practicalFull > 0.0) minOf(subj.practicalFull, (target * 0.25).toInt().toDouble()) else 0.0
        val mcq = if (subj.mcqFull > 0.0) minOf(subj.mcqFull, (target * 0.28).toInt().toDouble()) else 0.0
        val cq = (target - mcq - prac).coerceIn(0.0, subj.cqFull)
        val total = cq + mcq + prac
        val grade = ResultCalculator.calculateSubjectGrade(total, subj.fullMarks, subj.passMarks, false)
        marksToInsert.add(
          MarkEntity(
            examId = halfYearlyId,
            studentId = sid,
            subjectId = subj.id,
            cqMark = cq,
            mcqMark = mcq,
            practicalMark = prac,
            totalMark = total,
            gradeLetter = grade.letter,
            gradePoint = grade.point,
            enteredByUserId = createdByUserId,
          ),
        )
      }
    }

    // Class 9 sample students
    dao.insertStudent(
      StudentEntity(
        classId = class9Id,
        section = "ক",
        rollNumber = 1,
        registrationNo = "20260901",
        fullName = "ইফতেখার আলম",
        fatherName = "মো. মিজানুর রহমান",
        motherName = "হালিমা খাতুন",
        groupName = "বিজ্ঞান",
        gender = "ছাত্র",
        phone = "01911-556677",
        address = "উত্তরা, ঢাকা",
      ),
    )
    dao.insertStudent(
      StudentEntity(
        classId = class9Id,
        section = "খ",
        rollNumber = 1,
        registrationNo = "20260902",
        fullName = "সাদিয়া আফরোজ",
        fatherName = "মো. শহিদুল ইসলাম",
        motherName = "নূরজাহান বেগম",
        groupName = "মানবিক",
        gender = "ছাত্রী",
        phone = "01611-223344",
        address = "বনানী, ঢাকা",
      ),
    )

    // Class 8 & 7 sample students
    dao.insertStudent(
      StudentEntity(
        classId = class8Id,
        section = "ক",
        rollNumber = 1,
        registrationNo = "20260801",
        fullName = "মাহির ফয়সাল",
        fatherName = "মো. ফয়সাল আহমেদ",
        motherName = "তানিয়া ইসলাম",
        groupName = "সাধারণ",
        gender = "ছাত্র",
        phone = "01715-889900",
        address = "মোহাম্মদপুর, ঢাকা",
      ),
    )
    dao.insertStudent(
      StudentEntity(
        classId = class7Id,
        section = "ক",
        rollNumber = 1,
        registrationNo = "20260701",
        fullName = "জান্নাতুল ফেরদৌস",
        fatherName = "মো. আলমগীর হোসেন",
        motherName = "সাজেদা বেগম",
        groupName = "সাধারণ",
        gender = "ছাত্রী",
        phone = "01722-667788",
        address = "গুলশান, ঢাকা",
      ),
    )

    if (marksToInsert.isNotEmpty()) {
      dao.upsertMarks(marksToInsert)
    }

    // Keep references used cleanly
    subjects6Ids.size
    subjects78Ids.size
    subjects910Ids.size
  }
}
