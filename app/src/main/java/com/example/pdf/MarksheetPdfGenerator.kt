package com.example.pdf

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.ClassEntity
import com.example.data.ExamEntity
import com.example.data.SchoolSettingsEntity
import com.example.domain.ClassResultSummary
import com.example.domain.ResultCalculator
import com.example.domain.StudentExamResult
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object MarksheetPdfGenerator {
  private const val PAGE_WIDTH = 595 // A4 width in points
  private const val PAGE_HEIGHT = 842 // A4 height in points

  private val colorEmerald = Color.rgb(13, 106, 77)
  private val colorEmeraldSoft = Color.rgb(225, 244, 236)
  private val colorNavy = Color.rgb(27, 58, 92)
  private val colorGold = Color.rgb(181, 130, 26)
  private val colorText = Color.rgb(24, 32, 28)
  private val colorMuted = Color.rgb(88, 102, 95)
  private val colorBorder = Color.rgb(190, 206, 198)
  private val colorFail = Color.rgb(198, 40, 40)
  private val colorRowAlt = Color.rgb(245, 249, 247)

  private fun loadTypeface(context: Context, bold: Boolean): Typeface {
    val base = ResourcesCompat.getFont(context, R.font.hind_siliguri) ?: Typeface.SANS_SERIF
    return if (bold) Typeface.create(base, Typeface.BOLD) else Typeface.create(base, Typeface.NORMAL)
  }

  private fun loadCrestBitmap(context: Context): Bitmap? {
    return try {
      BitmapFactory.decodeResource(context.resources, R.drawable.img_school_crest)
    } catch (_: Exception) {
      null
    }
  }

  fun buildMarksheetPdfBytes(
    context: Context,
    settings: SchoolSettingsEntity,
    schoolClass: ClassEntity?,
    exam: ExamEntity,
    result: StudentExamResult,
  ): ByteArray {
    val doc = PdfDocument()
    val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, 1).create()
    val page = doc.startPage(pageInfo)
    drawMarksheetPage(context, page.canvas, settings, schoolClass, exam, result)
    doc.finishPage(page)

    val output = ByteArrayOutputStream()
    doc.writeTo(output)
    doc.close()
    return output.toByteArray()
  }

  fun buildMeritListPdfBytes(
    context: Context,
    settings: SchoolSettingsEntity,
    schoolClass: ClassEntity?,
    sectionLabel: String,
    exam: ExamEntity,
    summary: ClassResultSummary,
  ): ByteArray {
    val doc = PdfDocument()
    val regularType = loadTypeface(context, false)
    val boldType = loadTypeface(context, true)
    val crest = loadCrestBitmap(context)

    val rows = summary.rankedResults
    val rowsPerFirstPage = 22
    val rowsPerNextPage = 28

    var offset = 0
    var pageNumber = 1

    while (offset < rows.size || pageNumber == 1) {
      val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
      val page = doc.startPage(pageInfo)
      val canvas = page.canvas
      canvas.drawColor(Color.WHITE)

      // Outer border
      val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.5f
        color = colorEmerald
      }
      canvas.drawRect(24f, 24f, PAGE_WIDTH - 24f, PAGE_HEIGHT - 24f, borderPaint)

      var y = 44f
      if (pageNumber == 1) {
        y = drawSchoolHeader(canvas, crest, boldType, regularType, settings, y)
        val bannerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorNavy }
        canvas.drawRoundRect(RectF(40f, y, PAGE_WIDTH - 40f, y + 26f), 4f, 4f, bannerPaint)
        val bannerText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          typeface = boldType
          textSize = 11.5f
          color = Color.WHITE
          textAlign = Paint.Align.CENTER
        }
        canvas.drawText(
          "মেধাতালিকা — ${exam.name} (${exam.academicYear}) | ${schoolClass?.name ?: ""} ($sectionLabel)",
          PAGE_WIDTH / 2f,
          y + 17f,
          bannerText,
        )
        y += 38f

        // Summary line
        val sumPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorEmeraldSoft }
        canvas.drawRoundRect(RectF(40f, y, PAGE_WIDTH - 40f, y + 28f), 4f, 4f, sumPaint)
        val sumText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          typeface = boldType
          textSize = 9.5f
          color = colorEmerald
          textAlign = Paint.Align.CENTER
        }
        val summaryLine =
          "মোট পরীক্ষার্থী: ${ResultCalculator.toBengaliDigits(summary.evaluatedStudents)}   |   " +
            "উত্তীর্ণ: ${ResultCalculator.toBengaliDigits(summary.passedCount)}   |   " +
            "অনুত্তীর্ণ: ${ResultCalculator.toBengaliDigits(summary.failedCount)}   |   " +
            "পাসের হার: ${ResultCalculator.toBengaliDigits(String.format(Locale.US, "%.1f", summary.passRatePercent))}%   |   " +
            "GPA ৫.০০: ${ResultCalculator.toBengaliDigits(summary.gpa5Count)}"
        canvas.drawText(summaryLine, PAGE_WIDTH / 2f, y + 18f, sumText)
        y += 40f
      } else {
        val contPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          typeface = boldType
          textSize = 11f
          color = colorEmerald
        }
        canvas.drawText(
          "${settings.schoolName} — মেধাতালিকা (${schoolClass?.name ?: ""}, পৃষ্ঠা ${ResultCalculator.toBengaliDigits(pageNumber)})",
          40f,
          y + 12f,
          contPaint,
        )
        y += 26f
      }

      // Table columns: মেধাক্রম | রোল | শিক্ষার্থীর নাম | শাখা | মোট নম্বর | GPA | গ্রেড | ফলাফল
      val cols = floatArrayOf(40f, 88f, 128f, 290f, 336f, 400f, 450f, 496f, 555f)
      val headers = listOf("মেধা", "রোল", "শিক্ষার্থীর নাম", "শাখা", "মোট নম্বর", "GPA", "গ্রেড", "অবস্থা")
      val headHeight = 24f

      val headBg = Paint().apply { color = colorEmerald }
      canvas.drawRect(cols.first(), y, cols.last(), y + headHeight, headBg)
      val headText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = boldType
        textSize = 9.5f
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
      }
      for (i in headers.indices) {
        val cx = (cols[i] + cols[i + 1]) / 2f
        canvas.drawText(headers[i], cx, y + 15.5f, headText)
      }
      y += headHeight

      val cellText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = regularType
        textSize = 9.2f
        color = colorText
        textAlign = Paint.Align.CENTER
      }
      val cellTextLeft = Paint(cellText).apply { textAlign = Paint.Align.LEFT }
      val cellBold = Paint(cellText).apply { typeface = boldType }
      val linePaint = Paint().apply {
        color = colorBorder
        strokeWidth = 0.7f
      }
      val altBg = Paint().apply { color = colorRowAlt }

      val limit = if (pageNumber == 1) rowsPerFirstPage else rowsPerNextPage
      val end = minOf(offset + limit, rows.size)

      for (i in offset until end) {
        val item = rows[i]
        val rowH = 22f
        if ((i - offset) % 2 == 1) {
          canvas.drawRect(cols.first(), y, cols.last(), y + rowH, altBg)
        }
        canvas.drawLine(cols.first(), y + rowH, cols.last(), y + rowH, linePaint)
        for (c in cols) {
          canvas.drawLine(c, y, c, y + rowH, linePaint)
        }

        val rankStr = if (item.meritPosition > 0) ResultCalculator.toBengaliDigits(item.meritPosition) else "-"
        canvas.drawText(rankStr, (cols[0] + cols[1]) / 2f, y + 14.5f, cellBold)
        canvas.drawText(ResultCalculator.toBengaliDigits(item.student.rollNumber), (cols[1] + cols[2]) / 2f, y + 14.5f, cellText)
        val clippedName = if (item.student.fullName.length > 26) item.student.fullName.take(25) + "…" else item.student.fullName
        canvas.drawText(clippedName, cols[2] + 6f, y + 14.5f, cellTextLeft)
        canvas.drawText(item.student.section, (cols[3] + cols[4]) / 2f, y + 14.5f, cellText)
        canvas.drawText(ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(item.totalObtainedMarks)), (cols[4] + cols[5]) / 2f, y + 14.5f, cellBold)
        canvas.drawText(ResultCalculator.toBengaliDigits(ResultCalculator.formatGpa(item.gpa)), (cols[5] + cols[6]) / 2f, y + 14.5f, cellBold)

        val gradePaint = Paint(cellBold).apply {
          color = if (item.isPassed) colorEmerald else colorFail
        }
        canvas.drawText(item.finalGrade, (cols[6] + cols[7]) / 2f, y + 14.5f, gradePaint)
        canvas.drawText(if (item.isPassed) "উত্তীর্ণ" else "অনুত্তীর্ণ", (cols[7] + cols[8]) / 2f, y + 14.5f, gradePaint)
        y += rowH
      }

      if (rows.isEmpty()) {
        val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
          typeface = regularType
          textSize = 11f
          color = colorMuted
          textAlign = Paint.Align.CENTER
        }
        canvas.drawText("এই শ্রেণিতে এখনো কোনো ফলাফল এন্ট্রি হয়নি।", PAGE_WIDTH / 2f, y + 36f, emptyPaint)
      }

      // Footer
      val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = regularType
        textSize = 8f
        color = colorMuted
      }
      val dateStr = SimpleDateFormat("dd/MM/yyyy hh:mm a", Locale.US).format(Date())
      canvas.drawText("প্রকাশের তারিখ: $dateStr", 40f, PAGE_HEIGHT - 38f, footPaint)
      footPaint.textAlign = Paint.Align.RIGHT
      canvas.drawText("প্রধান শিক্ষকের স্বাক্ষর: ___________________", PAGE_WIDTH - 40f, PAGE_HEIGHT - 38f, footPaint)

      doc.finishPage(page)
      offset = end
      pageNumber++
    }

    val output = ByteArrayOutputStream()
    doc.writeTo(output)
    doc.close()
    return output.toByteArray()
  }

  private fun drawMarksheetPage(
    context: Context,
    canvas: Canvas,
    settings: SchoolSettingsEntity,
    schoolClass: ClassEntity?,
    exam: ExamEntity,
    result: StudentExamResult,
  ) {
    val regularType = loadTypeface(context, false)
    val boldType = loadTypeface(context, true)
    val crest = loadCrestBitmap(context)

    canvas.drawColor(Color.WHITE)

    // Elegant double frame
    val outerStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 3f
      color = colorEmerald
    }
    val innerStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 1f
      color = colorGold
    }
    canvas.drawRect(22f, 22f, PAGE_WIDTH - 22f, PAGE_HEIGHT - 22f, outerStroke)
    canvas.drawRect(27f, 27f, PAGE_WIDTH - 27f, PAGE_HEIGHT - 27f, innerStroke)

    var y = 46f
    y = drawSchoolHeader(canvas, crest, boldType, regularType, settings, y)

    // Transcript Title Pill
    val titleBox = RectF(130f, y, PAGE_WIDTH - 130f, y + 26f)
    val titleBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorEmerald }
    canvas.drawRoundRect(titleBox, 13f, 13f, titleBg)
    val titleText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = boldType
      textSize = 11.5f
      color = Color.WHITE
      textAlign = Paint.Align.CENTER
    }
    canvas.drawText("একাডেমিক ট্রান্সক্রিপ্ট / মার্কশিট", PAGE_WIDTH / 2f, y + 17f, titleText)
    y += 36f

    // Exam Subtitle
    val examText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = boldType
      textSize = 11f
      color = colorNavy
      textAlign = Paint.Align.CENTER
    }
    canvas.drawText(
      "${exam.name} — শিক্ষাবর্ষ ${exam.academicYear}",
      PAGE_WIDTH / 2f,
      y + 10f,
      examText,
    )
    y += 22f

    // Student Info Card
    val infoRect = RectF(42f, y, PAGE_WIDTH - 42f, y + 96f)
    val infoBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = colorRowAlt }
    val infoBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 1f
      color = colorBorder
    }
    canvas.drawRoundRect(infoRect, 6f, 6f, infoBg)
    canvas.drawRoundRect(infoRect, 6f, 6f, infoBorder)

    val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = regularType
      textSize = 9.5f
      color = colorMuted
    }
    val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = boldType
      textSize = 10f
      color = colorText
    }

    val col1Label = 54f
    val col1Val = 132f
    val col2Label = 326f
    val col2Val = 408f

    val student = result.student
    val infoRows = listOf(
      Triple("শিক্ষার্থীর নাম:", student.fullName, "রোল নম্বর:" to ResultCalculator.toBengaliDigits(student.rollNumber)),
      Triple("পিতার নাম:", student.fatherName.ifEmpty { "-" }, "রেজিস্ট্রেশন নং:" to student.registrationNo.ifEmpty { "-" }),
      Triple("মাতার নাম:", student.motherName.ifEmpty { "-" }, "শ্রেণি ও শাখা:" to "${schoolClass?.name ?: "-"} (${student.section})"),
      Triple("বিভাগ / গ্রুপ:", student.groupName, "মেধাক্রম:" to if (result.meritPosition > 0) "${ResultCalculator.toBengaliDigits(result.meritPosition)}ম" else "-"),
    )
    var iy = y + 20f
    for ((l1, v1, rightPair) in infoRows) {
      canvas.drawText(l1, col1Label, iy, labelPaint)
      canvas.drawText(v1.take(28), col1Val, iy, valuePaint)
      canvas.drawText(rightPair.first, col2Label, iy, labelPaint)
      canvas.drawText(rightPair.second, col2Val, iy, valuePaint)
      iy += 21f
    }
    y += 110f

    // Marks Table
    val cols = floatArrayOf(42f, 204f, 248f, 290f, 332f, 378f, 434f, 492f, 553f)
    val headers = listOf("বিষয়ের নাম", "কোড", "তত্ত্বীয়", "নৈর্ব্যক্তিক", "ব্যবহারিক", "মোট নম্বর", "লেটার গ্রেড", "গ্রেড পয়েন্ট")
    val headerH = 28f
    val headerBg = Paint().apply { color = colorNavy }
    canvas.drawRect(cols.first(), y, cols.last(), y + headerH, headerBg)

    val hText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = boldType
      textSize = 9f
      color = Color.WHITE
      textAlign = Paint.Align.CENTER
    }
    for (i in headers.indices) {
      canvas.drawText(headers[i], (cols[i] + cols[i + 1]) / 2f, y + 17.5f, hText)
    }
    y += headerH

    val rowPaint = Paint().apply { color = colorRowAlt }
    val gridPaint = Paint().apply {
      color = colorBorder
      strokeWidth = 0.8f
    }
    val cellRegular = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = regularType
      textSize = 9.5f
      color = colorText
      textAlign = Paint.Align.CENTER
    }
    val cellLeft = Paint(cellRegular).apply { textAlign = Paint.Align.LEFT }
    val cellBold = Paint(cellRegular).apply { typeface = boldType }

    for ((idx, row) in result.rows.withIndex()) {
      val rowH = 26f
      if (idx % 2 == 1) {
        canvas.drawRect(cols.first(), y, cols.last(), y + rowH, rowPaint)
      }
      canvas.drawLine(cols.first(), y + rowH, cols.last(), y + rowH, gridPaint)
      for (x in cols) {
        canvas.drawLine(x, y, x, y + rowH, gridPaint)
      }

      val subjTitle = if (row.subject.isOptional) "${row.subject.name} *" else row.subject.name
      canvas.drawText(subjTitle.take(28), cols[0] + 7f, y + 16.5f, cellLeft)
      canvas.drawText(ResultCalculator.toBengaliDigits(row.subject.code.ifEmpty { "-" }), (cols[1] + cols[2]) / 2f, y + 16.5f, cellRegular)

      val mark = row.mark
      if (mark == null) {
        for (c in 2..7) {
          canvas.drawText("-", (cols[c] + cols[c + 1]) / 2f, y + 16.5f, cellRegular)
        }
      } else if (mark.isAbsent) {
        canvas.drawText("অনু.", (cols[2] + cols[3]) / 2f, y + 16.5f, cellRegular)
        canvas.drawText("অনু.", (cols[3] + cols[4]) / 2f, y + 16.5f, cellRegular)
        canvas.drawText("অনু.", (cols[4] + cols[5]) / 2f, y + 16.5f, cellRegular)
        canvas.drawText("০", (cols[5] + cols[6]) / 2f, y + 16.5f, cellBold)
        val failPaint = Paint(cellBold).apply { color = colorFail }
        canvas.drawText("F", (cols[6] + cols[7]) / 2f, y + 16.5f, failPaint)
        canvas.drawText("০.০০", (cols[7] + cols[8]) / 2f, y + 16.5f, failPaint)
      } else {
        canvas.drawText(ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(mark.cqMark)), (cols[2] + cols[3]) / 2f, y + 16.5f, cellRegular)
        canvas.drawText(
          if (row.subject.mcqFull > 0) ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(mark.mcqMark)) else "-",
          (cols[3] + cols[4]) / 2f,
          y + 16.5f,
          cellRegular,
        )
        canvas.drawText(
          if (row.subject.practicalFull > 0) ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(mark.practicalMark)) else "-",
          (cols[4] + cols[5]) / 2f,
          y + 16.5f,
          cellRegular,
        )
        canvas.drawText(ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(row.totalMark)), (cols[5] + cols[6]) / 2f, y + 16.5f, cellBold)
        val gPaint = Paint(cellBold).apply { color = if (row.isPassed) colorEmerald else colorFail }
        canvas.drawText(row.gradeLetter, (cols[6] + cols[7]) / 2f, y + 16.5f, gPaint)
        canvas.drawText(ResultCalculator.toBengaliDigits(ResultCalculator.formatGpa(row.gradePoint)), (cols[7] + cols[8]) / 2f, y + 16.5f, gPaint)
      }
      y += rowH
    }

    // Footnote for optional subject
    if (result.rows.any { it.subject.isOptional }) {
      val notePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = regularType
        textSize = 8.2f
        color = colorMuted
      }
      canvas.drawText(
        "* ঐচ্ছিক (৪র্থ) বিষয় — ২.০০ এর অতিরিক্ত পয়েন্ট মূল GPA-এর সাথে যোগ হয়েছে।",
        42f,
        y + 14f,
        notePaint,
      )
      y += 24f
    } else {
      y += 14f
    }

    // Result Summary Strip
    val sumBox = RectF(42f, y, PAGE_WIDTH - 42f, y + 58f)
    val sumBg = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = if (result.isPassed) colorEmeraldSoft else Color.rgb(253, 226, 226)
    }
    val sumBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 1.2f
      color = if (result.isPassed) colorEmerald else colorFail
    }
    canvas.drawRoundRect(sumBox, 8f, 8f, sumBg)
    canvas.drawRoundRect(sumBox, 8f, 8f, sumBorder)

    val sumColW = (PAGE_WIDTH - 84f) / 4f
    val sumItems = listOf(
      "মোট প্রাপ্ত নম্বর" to "${ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(result.totalObtainedMarks))} / ${ResultCalculator.toBengaliDigits(ResultCalculator.formatMark(result.totalFullMarks))}",
      "প্রাপ্ত GPA" to ResultCalculator.toBengaliDigits(ResultCalculator.formatGpa(result.gpa)),
      "চূড়ান্ত গ্রেড" to result.finalGrade,
      "ফলাফল" to if (result.enteredSubjectCount == 0) "অমূল্যায়িত" else if (result.isPassed) "উত্তীর্ণ" else "অনুত্তীর্ণ",
    )
    for (i in sumItems.indices) {
      val cx = 42f + sumColW * i + sumColW / 2f
      val lbl = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = regularType
        textSize = 9f
        color = colorMuted
        textAlign = Paint.Align.CENTER
      }
      val v = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = boldType
        textSize = if (i == 1 || i == 2) 15f else 12f
        color = if (result.isPassed) colorEmerald else colorFail
        textAlign = Paint.Align.CENTER
      }
      canvas.drawText(sumItems[i].first, cx, y + 21f, lbl)
      canvas.drawText(sumItems[i].second, cx, y + 43f, v)
      if (i < 3) {
        canvas.drawLine(42f + sumColW * (i + 1), y + 10f, 42f + sumColW * (i + 1), y + 48f, sumBorder)
      }
    }
    y += 78f

    // Bangladesh Grading Scale Reference Table
    val scaleTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = boldType
      textSize = 9.5f
      color = colorNavy
    }
    canvas.drawText("গ্রেডিং পদ্ধতি (GPA ৫.০০ স্কেল):", 42f, y, scaleTitle)
    y += 8f
    val sCols = floatArrayOf(42f, 115f, 188f, 261f, 334f, 407f, 480f, 553f)
    val sGrades = listOf("A+ (80-100)", "A (70-79)", "A- (60-69)", "B (50-59)", "C (40-49)", "D (33-39)", "F (0-32)")
    val sPoints = listOf("৫.০০", "৪.০০", "৩.৫০", "৩.০০", "২.০০", "১.০০", "০.০০")
    val sBg = Paint().apply { color = colorRowAlt }
    canvas.drawRect(sCols.first(), y, sCols.last(), y + 36f, sBg)
    canvas.drawRect(sCols.first(), y, sCols.last(), y + 36f, infoBorder)
    canvas.drawLine(sCols.first(), y + 18f, sCols.last(), y + 18f, gridPaint)
    val sText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = regularType
      textSize = 8f
      color = colorText
      textAlign = Paint.Align.CENTER
    }
    val sBold = Paint(sText).apply { typeface = boldType; color = colorEmerald }
    for (i in sGrades.indices) {
      val cx = (sCols[i] + sCols[i + 1]) / 2f
      canvas.drawText(sGrades[i], cx, y + 12.5f, sText)
      canvas.drawText(sPoints[i], cx, y + 30f, sBold)
      if (i > 0) canvas.drawLine(sCols[i], y, sCols[i], y + 36f, gridPaint)
    }

    // Signatures at bottom
    val sigY = PAGE_HEIGHT - 82f
    val sigLine = Paint().apply {
      color = colorText
      strokeWidth = 0.9f
    }
    val sigText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = boldType
      textSize = 9.5f
      color = colorText
      textAlign = Paint.Align.CENTER
    }
    val sigCenters = listOf(115f, PAGE_WIDTH / 2f, PAGE_WIDTH - 115f)
    val sigLabels = listOf("অভিভাবকের স্বাক্ষর", "শ্রেণি শিক্ষকের স্বাক্ষর", "প্রধান শিক্ষকের স্বাক্ষর")
    for (i in sigCenters.indices) {
      canvas.drawLine(sigCenters[i] - 58f, sigY, sigCenters[i] + 58f, sigY, sigLine)
      canvas.drawText(sigLabels[i], sigCenters[i], sigY + 14f, sigText)
    }

    // Footer timestamp
    val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = regularType
      textSize = 8f
      color = colorMuted
      textAlign = Paint.Align.CENTER
    }
    val dateStr = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US).format(Date())
    canvas.drawText(
      "প্রকাশিত: $dateStr  •  ${settings.schoolName}  •  EIIN: ${settings.eiin}",
      PAGE_WIDTH / 2f,
      PAGE_HEIGHT - 38f,
      footPaint,
    )
  }

  private fun drawSchoolHeader(
    canvas: Canvas,
    crest: Bitmap?,
    boldType: Typeface,
    regularType: Typeface,
    settings: SchoolSettingsEntity,
    startY: Float,
  ): Float {
    var y = startY
    if (crest != null) {
      val dest = RectF(46f, y, 102f, y + 56f)
      canvas.drawBitmap(crest, null, dest, Paint(Paint.FILTER_BITMAP_FLAG))
    }

    val namePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = boldType
      textSize = 19f
      color = colorEmerald
      textAlign = Paint.Align.CENTER
    }
    val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      typeface = regularType
      textSize = 10f
      color = colorMuted
      textAlign = Paint.Align.CENTER
    }

    canvas.drawText(settings.schoolName, PAGE_WIDTH / 2f + 12f, y + 20f, namePaint)
    canvas.drawText(settings.address, PAGE_WIDTH / 2f + 12f, y + 36f, subPaint)
    canvas.drawText(
      "EIIN: ${ResultCalculator.toBengaliDigits(settings.eiin)}  |  স্থাপিত: ${settings.establishedYear}  |  ফোন: ${settings.phone}",
      PAGE_WIDTH / 2f + 12f,
      y + 50f,
      subPaint,
    )

    y += 62f
    val divider = Paint().apply {
      color = colorGold
      strokeWidth = 1.4f
    }
    canvas.drawLine(42f, y, PAGE_WIDTH - 42f, y, divider)
    return y + 10f
  }

  fun writeBytesToUri(context: Context, uri: Uri, bytes: ByteArray): Result<Unit> {
    return runCatching {
      context.contentResolver.openOutputStream(uri)?.use { out ->
        out.write(bytes)
        out.flush()
      } ?: error("ফাইলটি সংরক্ষণ করা যায়নি")
    }
  }

  fun sharePdf(context: Context, safeFileName: String, bytes: ByteArray): Result<Unit> {
    return runCatching {
      val sanitized = safeFileName.replace(Regex("[^a-zA-Z0-9._-]"), "_")
      val dir = File(context.cacheDir, "marksheets").apply { mkdirs() }
      val target = File(dir, if (sanitized.endsWith(".pdf")) sanitized else "$sanitized.pdf")
      val basePath = dir.canonicalPath + File.separator
      val targetPath = target.canonicalPath
      require(targetPath.startsWith(basePath)) { "অবৈধ ফাইলের নাম" }

      FileOutputStream(target).use { out ->
        out.write(bytes)
        out.flush()
      }

      val uri = FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        target,
      )
      val intent = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
      context.startActivity(Intent.createChooser(intent, "PDF শেয়ার করুন"))
    }
  }

  fun printPdf(context: Context, jobName: String, bytes: ByteArray) {
    val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
    val adapter = object : PrintDocumentAdapter() {
      override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes?,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback?,
        extras: Bundle?,
      ) {
        if (cancellationSignal?.isCanceled == true) {
          callback?.onLayoutCancelled()
          return
        }
        val info = PrintDocumentInfo.Builder("$jobName.pdf")
          .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
          .build()
        callback?.onLayoutFinished(info, true)
      }

      override fun onWrite(
        pages: Array<out PageRange>?,
        destination: ParcelFileDescriptor?,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback?,
      ) {
        if (cancellationSignal?.isCanceled == true || destination == null) {
          callback?.onWriteCancelled()
          return
        }
        try {
          FileOutputStream(destination.fileDescriptor).use { out ->
            out.write(bytes)
            out.flush()
          }
          callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (e: Exception) {
          callback?.onWriteFailed(e.message)
        }
      }
    }
    printManager.print(jobName, adapter, null)
  }
}

@Suppress("unused")
private fun Rect.toRectF() = RectF(left.toFloat(), top.toFloat(), right.toFloat(), bottom.toFloat())
