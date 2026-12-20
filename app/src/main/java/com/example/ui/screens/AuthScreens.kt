package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.SchoolSettingsEntity

@Composable
fun InitialSetupScreen(
  isBusy: Boolean,
  onCreateAdmin: (
    schoolName: String,
    eiin: String,
    academicYear: String,
    adminName: String,
    username: String,
    password: String,
    includeSampleData: Boolean,
  ) -> Unit,
) {
  var schoolName by rememberSaveable { mutableStateOf("আদর্শ উচ্চ বিদ্যালয়") }
  var eiin by rememberSaveable { mutableStateOf("108245") }
  var academicYear by rememberSaveable { mutableStateOf("২০২৬") }
  var adminName by rememberSaveable { mutableStateOf("") }
  var username by rememberSaveable { mutableStateOf("admin") }
  var password by rememberSaveable { mutableStateOf("") }
  var confirmPassword by rememberSaveable { mutableStateOf("") }
  var showPassword by rememberSaveable { mutableStateOf(false) }
  var includeSampleData by rememberSaveable { mutableStateOf(true) }
  var localError by rememberSaveable { mutableStateOf<String?>(null) }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .statusBarsPadding()
        .navigationBarsPadding()
        .imePadding()
        .padding(bottom = 24.dp),
    ) {
      AuthHeroHeader(
        title = "স্কুল রেজাল্ট ম্যানেজমেন্ট সিস্টেম",
        subtitle = "প্রথমবার ব্যবহারের জন্য বিদ্যালয় ও অ্যাডমিন অ্যাকাউন্ট তৈরি করুন",
      )

      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        shape = MaterialTheme.shapes.extraLarge,
        modifier = Modifier
          .widthIn(max = 520.dp)
          .fillMaxWidth()
          .padding(horizontal = 16.dp)
          .padding(top = 16.dp),
      ) {
        Column(
          verticalArrangement = Arrangement.spacedBy(12.dp),
          modifier = Modifier.padding(20.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            ) {
              Icon(
                Icons.Rounded.AdminPanelSettings,
                contentDescription = "অ্যাডমিন সেটআপ",
                tint = MaterialTheme.colorScheme.primary,
              )
            }
            Column {
              Text(
                text = "প্রাথমিক সেটআপ",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "অ্যাডমিন হিসেবে আপনি শিক্ষক ও সকল ফলাফল নিয়ন্ত্রণ করবেন",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }

          OutlinedTextField(
            value = schoolName,
            onValueChange = { schoolName = it; localError = null },
            label = { Text("বিদ্যালয়ের নাম *") },
            leadingIcon = { Icon(Icons.Rounded.School, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("setup_school_name"),
          )

          Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            OutlinedTextField(
              value = eiin,
              onValueChange = { eiin = it },
              label = { Text("EIIN নম্বর") },
              leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null) },
              singleLine = true,
              keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
              modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
              value = academicYear,
              onValueChange = { academicYear = it },
              label = { Text("শিক্ষাবর্ষ") },
              leadingIcon = { Icon(Icons.Rounded.CalendarMonth, contentDescription = null) },
              singleLine = true,
              modifier = Modifier.weight(1f),
            )
          }

          OutlinedTextField(
            value = adminName,
            onValueChange = { adminName = it; localError = null },
            label = { Text("প্রধান শিক্ষক / অ্যাডমিনের নাম *") },
            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("setup_admin_name"),
          )

          OutlinedTextField(
            value = username,
            onValueChange = { username = it; localError = null },
            label = { Text("লগইন ইউজারনেম *") },
            leadingIcon = { Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("setup_username"),
          )

          OutlinedTextField(
            value = password,
            onValueChange = { password = it; localError = null },
            label = { Text("পাসওয়ার্ড (কমপক্ষে ৬ অক্ষর) *") },
            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
            trailingIcon = {
              IconButton(onClick = { showPassword = !showPassword }) {
                Icon(
                  if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                  contentDescription = if (showPassword) "পাসওয়ার্ড লুকান" else "পাসওয়ার্ড দেখান",
                )
              }
            },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("setup_password"),
          )

          OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it; localError = null },
            label = { Text("পাসওয়ার্ড পুনরায় লিখুন *") },
            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("setup_confirm_password"),
          )

          Surface(
            onClick = { includeSampleData = !includeSampleData },
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
              Checkbox(
                checked = includeSampleData,
                onCheckedChange = { includeSampleData = it },
              )
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = "নমুনা শ্রেণি, বিষয় ও শিক্ষার্থী যুক্ত করুন",
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.SemiBold,
                )
                Text(
                  text = "শুরুতেই GPA, মেধাতালিকা ও মার্কশিট PDF পরীক্ষা করার জন্য (পরে পরিবর্তন/মুছে ফেলা যাবে)",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }

          if (localError != null) {
            Text(
              text = localError!!,
              color = MaterialTheme.colorScheme.error,
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.SemiBold,
            )
          }

          Button(
            onClick = {
              when {
                schoolName.isBlank() -> localError = "বিদ্যালয়ের নাম লিখুন"
                adminName.isBlank() -> localError = "অ্যাডমিনের নাম লিখুন"
                username.trim().length < 3 -> localError = "ইউজারনেম কমপক্ষে ৩ অক্ষরের হতে হবে"
                password.length < 6 -> localError = "পাসওয়ার্ড কমপক্ষে ৬ অক্ষরের হতে হবে"
                password != confirmPassword -> localError = "দুটি পাসওয়ার্ড এক নয়"
                else -> onCreateAdmin(
                  schoolName,
                  eiin,
                  academicYear,
                  adminName,
                  username,
                  password,
                  includeSampleData,
                )
              }
            },
            enabled = !isBusy,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("setup_submit_button"),
          ) {
            if (isBusy) {
              CircularProgressIndicator(
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp,
                modifier = Modifier.size(22.dp),
              )
            } else {
              Text(
                text = "অ্যাডমিন অ্যাকাউন্ট তৈরি ও শুরু করুন",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          Text(
            text = "নিরাপত্তার জন্য পাসওয়ার্ড এনক্রিপ্টেড (PBKDF2) অবস্থায় এই ডিভাইসের লোকাল ডেটাবেজে সংরক্ষিত থাকবে।",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }
  }
}

@Composable
fun LoginScreen(
  settings: SchoolSettingsEntity,
  isBusy: Boolean,
  onLogin: (username: String, password: String) -> Unit,
) {
  var username by rememberSaveable { mutableStateOf("") }
  var password by rememberSaveable { mutableStateOf("") }
  var showPassword by rememberSaveable { mutableStateOf(false) }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .statusBarsPadding()
        .navigationBarsPadding()
        .imePadding()
        .padding(bottom = 24.dp),
    ) {
      AuthHeroHeader(
        title = settings.schoolName,
        subtitle = "EIIN: ${settings.eiin}  •  শিক্ষাবর্ষ: ${settings.academicYear}",
      )

      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        shape = MaterialTheme.shapes.extraLarge,
        modifier = Modifier
          .widthIn(max = 460.dp)
          .fillMaxWidth()
          .padding(horizontal = 16.dp)
          .padding(top = 20.dp),
      ) {
        Column(
          verticalArrangement = Arrangement.spacedBy(14.dp),
          modifier = Modifier.padding(22.dp),
        ) {
          Text(
            text = "শিক্ষক ও অ্যাডমিন লগইন",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = "ফলাফল ব্যবস্থাপনা, নম্বর এন্ট্রি ও মার্কশিট তৈরির জন্য সাইন ইন করুন",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )

          OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("ইউজারনেম") },
            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("login_username"),
          )

          OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("পাসওয়ার্ড") },
            leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
            trailingIcon = {
              IconButton(onClick = { showPassword = !showPassword }) {
                Icon(
                  if (showPassword) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                  contentDescription = if (showPassword) "পাসওয়ার্ড লুকান" else "পাসওয়ার্ড দেখান",
                )
              }
            },
            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("login_password"),
          )

          Button(
            onClick = { onLogin(username, password) },
            enabled = !isBusy && username.isNotBlank() && password.isNotBlank(),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("login_submit_button"),
          ) {
            if (isBusy) {
              CircularProgressIndicator(
                color = MaterialTheme.colorScheme.onPrimary,
                strokeWidth = 2.dp,
                modifier = Modifier.size(22.dp),
              )
            } else {
              Icon(Icons.AutoMirrored.Rounded.Login, contentDescription = null)
              Spacer(Modifier.size(8.dp))
              Text(
                text = "লগইন করুন",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
              )
            }
          }

          Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
              .fillMaxWidth()
              .border(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
          ) {
            Text(
              text = "অ্যাডমিন প্যানেল থেকে নতুন শিক্ষক অ্যাকাউন্ট তৈরি ও পাসওয়ার্ড রিসেট করা যাবে।",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(12.dp),
              textAlign = TextAlign.Center,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun AuthHeroHeader(
  title: String,
  subtitle: String,
) {
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .height(210.dp),
  ) {
    Image(
      painter = painterResource(id = R.drawable.img_school_hero),
      contentDescription = "বিদ্যালয়ের ব্যানার",
      contentScale = ContentScale.Crop,
      modifier = Modifier.fillMaxSize(),
    )
    Box(
      modifier = Modifier
        .fillMaxSize()
        .background(
          Brush.verticalGradient(
            listOf(
              Color(0x66062E22),
              Color(0xCC062E22),
            ),
          ),
        ),
    )
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 24.dp),
    ) {
      Surface(
        shape = CircleShape,
        color = Color.White,
        shadowElevation = 6.dp,
        modifier = Modifier.size(72.dp),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_school_crest),
          contentDescription = "বিদ্যালয়ের লোগো",
          contentScale = ContentScale.Crop,
          modifier = Modifier.padding(4.dp).clip(CircleShape),
        )
      }
      Spacer(Modifier.height(12.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        textAlign = TextAlign.Center,
      )
      Spacer(Modifier.height(4.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = Color(0xFFE0F2EA),
        textAlign = TextAlign.Center,
      )
    }
  }
}
