package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.domain.ResultCalculator
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.SearchBarField
import com.example.viewmodel.SchoolDataSnapshot

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
  data: SchoolDataSnapshot,
  onBack: () -> Unit,
  onOpenStudentDetail: (Long) -> Unit,
  onOpenMarksheet: (Long) -> Unit,
) {
  BackHandler(onBack = onBack)
  var query by rememberSaveable { mutableStateOf("") }
  val classMap = remember(data.classes) { data.classes.associateBy { it.id } }

  val results = remember(query, data.students) {
    val q = query.trim().lowercase()
    if (q.isEmpty()) data.students
    else data.students.filter { s ->
      s.fullName.lowercase().contains(q) ||
        s.rollNumber.toString().contains(q) ||
        ResultCalculator.toBengaliDigits(s.rollNumber).contains(q) ||
        s.registrationNo.lowercase().contains(q) ||
        s.fatherName.lowercase().contains(q) ||
        s.motherName.lowercase().contains(q) ||
        s.phone.contains(q) ||
        s.address.lowercase().contains(q)
    }
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = { Text("শিক্ষার্থীর তথ্য অনুসন্ধান", fontWeight = FontWeight.Bold) },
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
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      SearchBarField(
        query = query,
        onQueryChange = { query = it },
        placeholder = "নাম, রোল, রেজি. নং, অভিভাবক বা মোবাইল...",
        testTag = "global_search_input",
        modifier = Modifier.padding(16.dp),
      )

      if (results.isEmpty()) {
        EmptyStateCard(
          icon = Icons.Rounded.Search,
          title = "কোনো মিল পাওয়া যায়নি",
          message = "শিক্ষার্থীর নাম, রোল, রেজিস্ট্রেশন নম্বর অথবা মোবাইল নম্বর দিয়ে আবার চেষ্টা করুন।",
          modifier = Modifier.padding(horizontal = 16.dp),
        )
      } else {
        Text(
          text = "ফলাফল পাওয়া গেছে: ${ResultCalculator.toBengaliDigits(results.size)} জন",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp),
        )
        LazyColumn(
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
          modifier = Modifier.fillMaxSize(),
        ) {
          items(results, key = { it.id }) { student ->
            StudentListCard(
              student = student,
              className = classMap[student.classId]?.name ?: "",
              onClick = { onOpenStudentDetail(student.id) },
              onMarksheetClick = { onOpenMarksheet(student.id) },
            )
          }
        }
      }
    }
  }
}
