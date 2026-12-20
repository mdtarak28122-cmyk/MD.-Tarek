package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Assignment
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Class
import androidx.compose.material.icons.rounded.Dataset
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.UserEntity
import com.example.domain.ResultCalculator
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.RoleBadge
import com.example.ui.components.SectionHeader
import com.example.ui.theme.StatusFail
import com.example.ui.theme.StatusFailContainer
import com.example.ui.theme.StatusInfo
import com.example.ui.theme.StatusInfoContainer
import com.example.viewmodel.SchoolDataSnapshot

@Composable
fun AdminPanelScreen(
  currentUser: UserEntity,
  data: SchoolDataSnapshot,
  onOpenSchoolSettings: () -> Unit,
  onOpenManageClasses: () -> Unit,
  onOpenManageExams: () -> Unit,
  onOpenManageTeachers: () -> Unit,
  onChangePassword: (current: String, newPass: String) -> Unit,
  onLoadSampleData: () -> Unit,
  onClearAcademicData: () -> Unit,
  onLogout: () -> Unit,
) {
  var showPasswordDialog by remember { mutableStateOf(false) }
  var showResetConfirm by remember { mutableStateOf(false) }
  var showLogoutConfirm by remember { mutableStateOf(false) }

  LazyColumn(
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    modifier = Modifier.fillMaxSize(),
  ) {
    // Active User Profile Card
    item {
      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          modifier = Modifier.padding(18.dp),
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
              .size(56.dp)
              .clip(CircleShape)
              .background(Color.White.copy(alpha = 0.2f)),
          ) {
            Icon(
              Icons.Rounded.Person,
              contentDescription = null,
              tint = Color.White,
              modifier = Modifier.size(30.dp),
            )
          }
          Spacer(Modifier.width(14.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = currentUser.fullName,
              style = MaterialTheme.typography.titleLarge,
              fontWeight = FontWeight.Bold,
              color = Color.White,
            )
            Text(
              text = "${currentUser.designation}  •  @${currentUser.username}",
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFFD5F1E5),
            )
            Spacer(Modifier.height(6.dp))
            RoleBadge(role = currentUser.roleEnum)
          }
        }
      }
    }

    // Management Menu
    item {
      SectionHeader(title = if (currentUser.isAdmin) "অ্যাডমিন ও একাডেমিক ব্যবস্থাপনা" else "একাডেমিক তথ্য ও মেনু")
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PanelMenuItem(
          title = "প্রতিষ্ঠানের তথ্য",
          subtitle = "${data.settings.schoolName} • EIIN: ${ResultCalculator.toBengaliDigits(data.settings.eiin)}",
          icon = Icons.Rounded.School,
          iconColor = MaterialTheme.colorScheme.primary,
          iconBg = MaterialTheme.colorScheme.primaryContainer,
          onClick = onOpenSchoolSettings,
          testTag = "panel_school_settings",
        )
        PanelMenuItem(
          title = "শ্রেণি ও বিষয় ব্যবস্থাপনা",
          subtitle = "${ResultCalculator.toBengaliDigits(data.classes.size)}টি শ্রেণি • ${ResultCalculator.toBengaliDigits(data.subjects.size)}টি বিষয়",
          icon = Icons.Rounded.Class,
          iconColor = StatusInfo,
          iconBg = StatusInfoContainer,
          onClick = onOpenManageClasses,
          testTag = "panel_manage_classes",
        )
        PanelMenuItem(
          title = "পরীক্ষা ব্যবস্থাপনা",
          subtitle = "${ResultCalculator.toBengaliDigits(data.exams.size)}টি পরীক্ষা (${ResultCalculator.toBengaliDigits(data.exams.count { it.isPublished })} প্রকাশিত)",
          icon = Icons.AutoMirrored.Rounded.Assignment,
          iconColor = MaterialTheme.colorScheme.secondary,
          iconBg = MaterialTheme.colorScheme.secondaryContainer,
          onClick = onOpenManageExams,
          testTag = "panel_manage_exams",
        )
        if (currentUser.isAdmin) {
          PanelMenuItem(
            title = "শিক্ষক ও অ্যাডমিন প্যানেল",
            subtitle = "মোট ${ResultCalculator.toBengaliDigits(data.users.size)} জন ব্যবহারকারী পরিচালনা করুন",
            icon = Icons.Rounded.AdminPanelSettings,
            iconColor = MaterialTheme.colorScheme.tertiary,
            iconBg = MaterialTheme.colorScheme.tertiaryContainer,
            onClick = onOpenManageTeachers,
            testTag = "panel_manage_teachers",
          )
        }
      }
    }

    // Account & Data Utilities
    item {
      SectionHeader(title = "নিরাপত্তা ও ডেটাবেজ")
    }

    item {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PanelMenuItem(
          title = "পাসওয়ার্ড পরিবর্তন করুন",
          subtitle = "আপনার অ্যাকাউন্টের লগইন পাসওয়ার্ড আপডেট করুন",
          icon = Icons.Rounded.Key,
          iconColor = MaterialTheme.colorScheme.primary,
          iconBg = MaterialTheme.colorScheme.primaryContainer,
          onClick = { showPasswordDialog = true },
          testTag = "panel_change_password",
        )

        if (currentUser.isAdmin && data.classes.isEmpty()) {
          PanelMenuItem(
            title = "নমুনা শ্রেণি ও শিক্ষার্থী লোড করুন",
            subtitle = "পরীক্ষার জন্য ষষ্ঠ–দশম শ্রেণির ডেমো তথ্য যুক্ত করুন",
            icon = Icons.Rounded.Dataset,
            iconColor = StatusInfo,
            iconBg = StatusInfoContainer,
            onClick = onLoadSampleData,
            testTag = "panel_load_sample",
          )
        }

        if (currentUser.isAdmin && (data.classes.isNotEmpty() || data.students.isNotEmpty())) {
          PanelMenuItem(
            title = "সকল একাডেমিক তথ্য মুছে ফেলুন",
            subtitle = "নতুন শিক্ষাবর্ষের জন্য শ্রেণি, শিক্ষার্থী ও নম্বর রিসেট করুন",
            icon = Icons.Rounded.DeleteSweep,
            iconColor = StatusFail,
            iconBg = StatusFailContainer,
            onClick = { showResetConfirm = true },
            testTag = "panel_clear_data",
          )
        }

        PanelMenuItem(
          title = "লগআউট করুন",
          subtitle = "বর্তমান অ্যাকাউন্ট থেকে সাইন আউট করুন",
          icon = Icons.AutoMirrored.Rounded.Logout,
          iconColor = StatusFail,
          iconBg = StatusFailContainer,
          onClick = { showLogoutConfirm = true },
          testTag = "panel_logout_button",
        )
      }
    }
  }

  if (showPasswordDialog) {
    ChangePasswordDialog(
      onDismiss = { showPasswordDialog = false },
      onConfirm = { cur, next ->
        showPasswordDialog = false
        onChangePassword(cur, next)
      },
    )
  }

  if (showResetConfirm) {
    ConfirmDialog(
      title = "সকল একাডেমিক তথ্য মুছে ফেলবেন?",
      message = "সকল শ্রেণি, বিষয়, শিক্ষার্থী, পরীক্ষা ও নম্বর স্থায়ীভাবে মুছে যাবে। শিক্ষক/অ্যাডমিন অ্যাকাউন্ট অক্ষত থাকবে।",
      confirmLabel = "সব মুছে ফেলুন",
      onConfirm = {
        showResetConfirm = false
        onClearAcademicData()
      },
      onDismiss = { showResetConfirm = false },
    )
  }

  if (showLogoutConfirm) {
    ConfirmDialog(
      title = "লগআউট করতে চান?",
      message = "আপনি বর্তমান সেশন থেকে সাইন আউট হবেন।",
      confirmLabel = "লগআউট",
      onConfirm = {
        showLogoutConfirm = false
        onLogout()
      },
      onDismiss = { showLogoutConfirm = false },
    )
  }
}

@Composable
private fun PanelMenuItem(
  title: String,
  subtitle: String,
  icon: ImageVector,
  iconColor: Color,
  iconBg: Color,
  onClick: () -> Unit,
  testTag: String,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    shape = MaterialTheme.shapes.large,
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f), MaterialTheme.shapes.large)
      .clickable(onClick = onClick)
      .testTag(testTag),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
    ) {
      Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
          .size(44.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(iconBg),
      ) {
        Icon(icon, contentDescription = title, tint = iconColor, modifier = Modifier.size(22.dp))
      }
      Spacer(Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      }
      Icon(
        Icons.AutoMirrored.Rounded.KeyboardArrowRight,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}

@Composable
private fun ChangePasswordDialog(
  onDismiss: () -> Unit,
  onConfirm: (current: String, next: String) -> Unit,
) {
  var currentPass by remember { mutableStateOf("") }
  var newPass by remember { mutableStateOf("") }
  var confirmPass by remember { mutableStateOf("") }
  var err by remember { mutableStateOf<String?>(null) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("পাসওয়ার্ড পরিবর্তন", fontWeight = FontWeight.Bold) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = currentPass,
          onValueChange = { currentPass = it; err = null },
          label = { Text("বর্তমান পাসওয়ার্ড") },
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = newPass,
          onValueChange = { newPass = it; err = null },
          label = { Text("নতুন পাসওয়ার্ড (৬+ অক্ষর)") },
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = confirmPass,
          onValueChange = { confirmPass = it; err = null },
          label = { Text("নতুন পাসওয়ার্ড পুনরায়") },
          visualTransformation = PasswordVisualTransformation(),
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        if (err != null) {
          Text(err!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
      }
    },
    confirmButton = {
      Button(onClick = {
        when {
          currentPass.isBlank() -> err = "বর্তমান পাসওয়ার্ড লিখুন"
          newPass.length < 6 -> err = "নতুন পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে"
          newPass != confirmPass -> err = "নতুন পাসওয়ার্ড দুটি মেলেনি"
          else -> onConfirm(currentPass, newPass)
        }
      }) {
        Text("পরিবর্তন করুন")
      }
    },
    dismissButton = {
      OutlinedButton(onClick = onDismiss) { Text("বাতিল") }
    },
  )
}
