package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.UserEntity
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.InitialSetupScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.ManageClassesScreen
import com.example.ui.screens.ManageExamsScreen
import com.example.ui.screens.ManageTeachersScreen
import com.example.ui.screens.MarksEntryScreen
import com.example.ui.screens.MarksheetScreen
import com.example.ui.screens.ResultsScreen
import com.example.ui.screens.SchoolSettingsScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.StudentDetailScreen
import com.example.ui.screens.StudentsScreen
import com.example.ui.theme.SchoolResultTheme
import com.example.ui.theme.StatusFail
import com.example.viewmodel.AuthState
import com.example.viewmodel.SchoolDataSnapshot
import com.example.viewmodel.SchoolViewModel
import com.example.viewmodel.UiFeedback
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      SchoolResultTheme {
        SchoolResultApp()
      }
    }
  }
}

private enum class MainTab(
  val label: String,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val tag: String,
) {
  HOME("হোম", Icons.Rounded.Dashboard, Icons.Outlined.Dashboard, "nav_home"),
  STUDENTS("শিক্ষার্থী", Icons.Rounded.Groups, Icons.Outlined.Groups, "nav_students"),
  MARKS("নম্বর", Icons.Rounded.EditNote, Icons.Outlined.EditNote, "nav_marks"),
  RESULTS("ফলাফল", Icons.Rounded.EmojiEvents, Icons.Outlined.EmojiEvents, "nav_results"),
  PANEL("প্যানেল", Icons.Rounded.AdminPanelSettings, Icons.Outlined.AdminPanelSettings, "nav_panel"),
}

private sealed interface SubRoute {
  data object None : SubRoute
  data object Search : SubRoute
  data class StudentDetail(val studentId: Long) : SubRoute
  data class Marksheet(val studentId: Long, val examId: Long?) : SubRoute
  data object SchoolSettings : SubRoute
  data object ManageClasses : SubRoute
  data object ManageExams : SubRoute
  data object ManageTeachers : SubRoute
}

@Composable
fun SchoolResultApp(vm: SchoolViewModel = viewModel()) {
  val authState by vm.authState.collectAsStateWithLifecycle()
  val data by vm.dataState.collectAsStateWithLifecycle()
  val isBusy by vm.isBusy.collectAsStateWithLifecycle()

  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()
  var lastFeedbackIsError by remember { mutableStateOf(false) }

  LaunchedEffect(vm) {
    vm.feedback.collect { event ->
      when (event) {
        is UiFeedback.Success -> {
          lastFeedbackIsError = false
          snackbarHostState.showSnackbar(event.message)
        }
        is UiFeedback.Error -> {
          lastFeedbackIsError = true
          snackbarHostState.showSnackbar(event.message)
        }
      }
    }
  }

  Scaffold(
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets.safeDrawing,
    snackbarHost = {
      SnackbarHost(hostState = snackbarHostState) { snackbarData ->
        Snackbar(
          snackbarData = snackbarData,
          containerColor = if (lastFeedbackIsError) StatusFail else MaterialTheme.colorScheme.primary,
          contentColor = MaterialTheme.colorScheme.onPrimary,
        )
      }
    },
  ) { innerPadding ->
    Box(
      modifier = Modifier
        .fillMaxSize()
        .padding(innerPadding),
    ) {
      when (val auth = authState) {
        AuthState.Loading -> {
          CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
        }
        AuthState.NeedsInitialSetup -> {
          InitialSetupScreen(
            isBusy = isBusy,
            onCreateAdmin = vm::setupInitialAdmin,
          )
        }
        AuthState.LoggedOut -> {
          LoginScreen(
            settings = data.settings,
            isBusy = isBusy,
            onLogin = vm::login,
          )
        }
        is AuthState.Authenticated -> {
          AuthenticatedShell(
            currentUser = auth.user,
            data = data,
            isBusy = isBusy,
            vm = vm,
            onMessage = { msg ->
              scope.launch {
                lastFeedbackIsError = false
                snackbarHostState.showSnackbar(msg)
              }
            },
          )
        }
      }
    }
  }
}

@Composable
private fun AuthenticatedShell(
  currentUser: UserEntity,
  data: SchoolDataSnapshot,
  isBusy: Boolean,
  vm: SchoolViewModel,
  onMessage: (String) -> Unit,
) {
  var currentTab by rememberSaveable { mutableStateOf(MainTab.HOME) }
  var subRoute by remember { mutableStateOf<SubRoute>(SubRoute.None) }
  var studentsFilterClassId by rememberSaveable { mutableStateOf<Long?>(null) }
  var openAddStudentOnTab by rememberSaveable { mutableStateOf(false) }

  // Full-screen secondary routes (each handles BackHandler internally)
  when (val route = subRoute) {
    SubRoute.Search -> {
      SearchScreen(
        data = data,
        onBack = { subRoute = SubRoute.None },
        onOpenStudentDetail = { id -> subRoute = SubRoute.StudentDetail(id) },
        onOpenMarksheet = { id -> subRoute = SubRoute.Marksheet(id, data.exams.firstOrNull()?.id) },
      )
      return
    }
    is SubRoute.StudentDetail -> {
      StudentDetailScreen(
        studentId = route.studentId,
        data = data,
        computeResult = { eid, sid -> vm.computeStudentResult(data, eid, sid) },
        onBack = { subRoute = SubRoute.None },
        onSaveStudent = vm::saveStudent,
        onDeleteStudent = vm::deleteStudent,
        onOpenMarksheet = { eid, sid -> subRoute = SubRoute.Marksheet(sid, eid) },
      )
      return
    }
    is SubRoute.Marksheet -> {
      MarksheetScreen(
        studentId = route.studentId,
        initialExamId = route.examId,
        data = data,
        computeResult = { eid, sid -> vm.computeStudentResult(data, eid, sid) },
        onBack = { subRoute = SubRoute.None },
        onMessage = onMessage,
      )
      return
    }
    SubRoute.SchoolSettings -> {
      SchoolSettingsScreen(
        settings = data.settings,
        canEdit = currentUser.isAdmin,
        onSave = vm::saveSettings,
        onBack = { subRoute = SubRoute.None },
      )
      return
    }
    SubRoute.ManageClasses -> {
      ManageClassesScreen(
        classes = data.classes,
        subjects = data.subjects,
        canEdit = currentUser.isAdmin,
        onSaveClass = vm::saveClass,
        onDeleteClass = vm::deleteClass,
        onSaveSubject = vm::saveSubject,
        onDeleteSubject = vm::deleteSubject,
        onBack = { subRoute = SubRoute.None },
      )
      return
    }
    SubRoute.ManageExams -> {
      ManageExamsScreen(
        exams = data.exams,
        defaultAcademicYear = data.settings.academicYear,
        canEdit = currentUser.isAdmin,
        onSaveExam = vm::saveExam,
        onTogglePublished = vm::toggleExamPublished,
        onDeleteExam = vm::deleteExam,
        onBack = { subRoute = SubRoute.None },
      )
      return
    }
    SubRoute.ManageTeachers -> {
      ManageTeachersScreen(
        users = data.users,
        currentUserId = currentUser.id,
        onCreateUser = vm::createUser,
        onToggleActive = { u -> vm.toggleUserActive(u, currentUser.id) },
        onResetPassword = vm::resetUserPassword,
        onDeleteUser = { u -> vm.deleteUser(u, currentUser.id) },
        onBack = { subRoute = SubRoute.None },
      )
      return
    }
    SubRoute.None -> Unit
  }

  // Adaptive NavigationBar (phone) vs NavigationRail (tablet/foldable)
  BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
    val useRail = maxWidth >= 600.dp

    if (useRail) {
      Row(modifier = Modifier.fillMaxSize()) {
        NavigationRail(
          containerColor = MaterialTheme.colorScheme.surface,
        ) {
          MainTab.entries.forEach { tab ->
            val selected = currentTab == tab
            NavigationRailItem(
              selected = selected,
              onClick = { currentTab = tab },
              icon = {
                Icon(
                  imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                  contentDescription = tab.label,
                )
              },
              label = { Text(tab.label) },
              modifier = Modifier.testTag(tab.tag),
            )
          }
        }
        Box(modifier = Modifier.weight(1f).fillMaxSize()) {
          TabHostContent(
            tab = currentTab,
            currentUser = currentUser,
            data = data,
            isBusy = isBusy,
            vm = vm,
            studentsFilterClassId = studentsFilterClassId,
            openAddStudentOnTab = openAddStudentOnTab,
            onClearAddStudentFlag = { openAddStudentOnTab = false },
            onNavigateToTab = { target -> currentTab = target },
            onNavigateToStudents = { cid ->
              studentsFilterClassId = cid
              currentTab = MainTab.STUDENTS
            },
            onOpenAddStudent = {
              openAddStudentOnTab = true
              currentTab = MainTab.STUDENTS
            },
            onOpenSubRoute = { route -> subRoute = route },
            onMessage = onMessage,
          )
        }
      }
    } else {
      Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
          NavigationBar(
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            windowInsets = WindowInsets(0, 0, 0, 0),
          ) {
            MainTab.entries.forEach { tab ->
              val selected = currentTab == tab
              NavigationBarItem(
                selected = selected,
                onClick = { currentTab = tab },
                icon = {
                  Icon(
                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                    contentDescription = tab.label,
                  )
                },
                label = { Text(tab.label, maxLines = 1) },
                modifier = Modifier.testTag(tab.tag),
              )
            }
          }
        },
      ) { innerPadding ->
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding),
        ) {
          TabHostContent(
            tab = currentTab,
            currentUser = currentUser,
            data = data,
            isBusy = isBusy,
            vm = vm,
            studentsFilterClassId = studentsFilterClassId,
            openAddStudentOnTab = openAddStudentOnTab,
            onClearAddStudentFlag = { openAddStudentOnTab = false },
            onNavigateToTab = { target -> currentTab = target },
            onNavigateToStudents = { cid ->
              studentsFilterClassId = cid
              currentTab = MainTab.STUDENTS
            },
            onOpenAddStudent = {
              openAddStudentOnTab = true
              currentTab = MainTab.STUDENTS
            },
            onOpenSubRoute = { route -> subRoute = route },
            onMessage = onMessage,
          )
        }
      }
    }
  }
}

@Composable
private fun TabHostContent(
  tab: MainTab,
  currentUser: UserEntity,
  data: SchoolDataSnapshot,
  isBusy: Boolean,
  vm: SchoolViewModel,
  studentsFilterClassId: Long?,
  openAddStudentOnTab: Boolean,
  onClearAddStudentFlag: () -> Unit,
  onNavigateToTab: (MainTab) -> Unit,
  onNavigateToStudents: (Long?) -> Unit,
  onOpenAddStudent: () -> Unit,
  onOpenSubRoute: (SubRoute) -> Unit,
  onMessage: (String) -> Unit,
) {
  when (tab) {
    MainTab.HOME -> DashboardScreen(
      currentUser = currentUser,
      data = data,
      onOpenSearch = { onOpenSubRoute(SubRoute.Search) },
      onNavigateToStudents = onNavigateToStudents,
      onOpenAddStudent = onOpenAddStudent,
      onNavigateToMarks = { onNavigateToTab(MainTab.MARKS) },
      onNavigateToResults = { onNavigateToTab(MainTab.RESULTS) },
      onOpenClassesAdmin = { onOpenSubRoute(SubRoute.ManageClasses) },
    )
    MainTab.STUDENTS -> StudentsScreen(
      data = data,
      initialClassId = studentsFilterClassId,
      openAddOnStart = openAddStudentOnTab,
      onAddStartConsumed = onClearAddStudentFlag,
      onSaveStudent = vm::saveStudent,
      onOpenStudentDetail = { id -> onOpenSubRoute(SubRoute.StudentDetail(id)) },
      onOpenMarksheet = { id -> onOpenSubRoute(SubRoute.Marksheet(id, data.exams.firstOrNull()?.id)) },
    )
    MainTab.MARKS -> MarksEntryScreen(
      currentUser = currentUser,
      data = data,
      isBusy = isBusy,
      onSaveMarksBatch = vm::saveMarksBatch,
    )
    MainTab.RESULTS -> ResultsScreen(
      currentUser = currentUser,
      data = data,
      computeSummary = { eid, cid, sec -> vm.computeClassSummary(data, eid, cid, sec) },
      onTogglePublished = vm::toggleExamPublished,
      onOpenMarksheet = { eid, sid -> onOpenSubRoute(SubRoute.Marksheet(sid, eid)) },
      onMessage = onMessage,
    )
    MainTab.PANEL -> AdminPanelScreen(
      currentUser = currentUser,
      data = data,
      onOpenSchoolSettings = { onOpenSubRoute(SubRoute.SchoolSettings) },
      onOpenManageClasses = { onOpenSubRoute(SubRoute.ManageClasses) },
      onOpenManageExams = { onOpenSubRoute(SubRoute.ManageExams) },
      onOpenManageTeachers = { onOpenSubRoute(SubRoute.ManageTeachers) },
      onChangePassword = { cur, next -> vm.changePassword(currentUser.id, cur, next) },
      onLoadSampleData = { vm.loadSampleData(currentUser.id) },
      onClearAcademicData = vm::clearAcademicData,
      onLogout = vm::logout,
    )
  }
}
