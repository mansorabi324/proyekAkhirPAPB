package com.example.satuhati.presentation.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.satuhati.domain.model.CoupleStatus
import com.example.satuhati.domain.model.UserRole
import com.example.satuhati.presentation.auth.AuthViewModel
import com.example.satuhati.presentation.auth.EnterPairingCodeScreen
import com.example.satuhati.presentation.auth.LandingScreen
import com.example.satuhati.presentation.auth.LoginScreen
import com.example.satuhati.presentation.auth.PregnancyDateSetupScreen
import com.example.satuhati.presentation.auth.RegisterScreen
import com.example.satuhati.presentation.auth.ShowPairingCodeScreen
import com.example.satuhati.presentation.home.HomeScreen
import com.example.satuhati.presentation.learning.LearningCatalogScreen
import com.example.satuhati.presentation.learning.LearningViewModel
import com.example.satuhati.presentation.learning.ModuleDetailScreen
import com.example.satuhati.presentation.learning.QuizResultScreen
import com.example.satuhati.presentation.learning.QuizScreen
import com.example.satuhati.presentation.notes.AddNoteScreen
import com.example.satuhati.presentation.notes.HusbandNotesScreen
import com.example.satuhati.presentation.notes.NotesViewModel
import com.example.satuhati.presentation.notes.WifeNotesScreen
import com.example.satuhati.presentation.profile.AccountProfileScreen
import com.example.satuhati.presentation.schedule.AddScheduleScreen
import com.example.satuhati.presentation.schedule.AncTimelineScreen
import com.example.satuhati.presentation.schedule.HusbandScheduleScreen
import com.example.satuhati.presentation.schedule.ScheduleViewModel
import com.example.satuhati.ui.theme.PrimaryBlue
import com.example.satuhati.ui.theme.ScreenBackground

sealed class Screen(val route: String) {
    object Landing : Screen("landing")
    object Login : Screen("login")
    object Register : Screen("register")
    object ShowCode : Screen("show_code")
    object EnterCode : Screen("enter_code")
    object PregnancyDateSetup : Screen("pregnancy_date_setup")
    object MainDashboard : Screen("main_dashboard")
    object WifeNotes : Screen("wife_notes")
    object AddNote : Screen("add_note")
    object HusbandNotes : Screen("husband_notes")
    object LearningCatalog : Screen("learning_catalog")
    object ModuleDetail : Screen("module_detail")
    object Quiz : Screen("quiz")
    object QuizResult : Screen("quiz_result")
    object AncTimeline : Screen("anc_timeline")
    object AddSchedule : Screen("add_schedule")
    object HusbandSchedule : Screen("husband_schedule")
    object AccountProfile : Screen("account_profile")
}

@Composable
fun SatuHatiNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    notesViewModel: NotesViewModel,
    learningViewModel: LearningViewModel,
    scheduleViewModel: ScheduleViewModel,
    modifier: Modifier = Modifier,
    onDashboardScreen: (@Composable () -> Unit)? = null
) {
    val uiState by authViewModel.uiState.collectAsState()
    val notesUiState by notesViewModel.uiState.collectAsState()
    val learningUiState by learningViewModel.uiState.collectAsState()
    val scheduleUiState by scheduleViewModel.uiState.collectAsState()

    if (uiState.isSessionInitializing) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(ScreenBackground),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = PrimaryBlue)
        }
        return
    }

    val initialStartDestination = remember {
        when {
            uiState.currentUser == null -> Screen.Landing.route
            uiState.currentCouple?.status == CoupleStatus.CONNECTED -> {
                if (uiState.currentUser?.role == UserRole.ISTRI &&
                    uiState.currentCouple?.pregnancyStartDate == null
                ) {
                    Screen.PregnancyDateSetup.route
                } else {
                    Screen.MainDashboard.route
                }
            }
            uiState.currentUser?.role == UserRole.ISTRI -> Screen.ShowCode.route
            else -> Screen.EnterCode.route
        }
    }

    LaunchedEffect(
        uiState.currentUser?.id,
        uiState.currentUser?.role,
        uiState.currentCouple?.status,
        uiState.currentCouple?.pregnancyStartDate
    ) {
        val currentRoute = navController.currentBackStackEntry?.destination?.route
        val user = uiState.currentUser
        val couple = uiState.currentCouple
        val authAndPairingRoutes = setOf(
            Screen.Landing.route,
            Screen.Login.route,
            Screen.Register.route,
            Screen.ShowCode.route,
            Screen.EnterCode.route
        )

        if (user == null) {
            if (currentRoute != null && currentRoute !in setOf(
                    Screen.Landing.route,
                    Screen.Login.route,
                    Screen.Register.route
                )
            ) {
                navController.navigate(Screen.Landing.route) {
                    popUpTo(0) { inclusive = true }
                }
            }
        } else if (couple?.status == CoupleStatus.CONNECTED) {
            if (currentRoute in authAndPairingRoutes) {
                val targetRoute = if (user.role == UserRole.ISTRI && couple.pregnancyStartDate == null) {
                    Screen.PregnancyDateSetup.route
                } else {
                    Screen.MainDashboard.route
                }
                navController.navigate(targetRoute) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        } else {
            val targetPairingRoute = if (user.role == UserRole.ISTRI) {
                Screen.ShowCode.route
            } else {
                Screen.EnterCode.route
            }
            if ((currentRoute in authAndPairingRoutes || currentRoute == Screen.PregnancyDateSetup.route) &&
                currentRoute != targetPairingRoute
            ) {
                navController.navigate(targetPairingRoute) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = initialStartDestination,
        modifier = modifier.fillMaxSize()
    ) {
        composable(Screen.Landing.route) {
            LandingScreen(
                onNavigateToLogin = {
                    authViewModel.clearMessages()
                    navController.navigate(Screen.Login.route)
                },
                onNavigateToRegister = {
                    authViewModel.clearMessages()
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Login.route) {
            LoginScreen(
                uiState = uiState,
                onLoginClick = { email, password ->
                    authViewModel.login(email, password)
                },
                onSendEmailLinkClick = { email ->
                    authViewModel.sendEmailLink(email)
                },
                onNavigateToRegister = {
                    authViewModel.clearMessages()
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                uiState = uiState,
                onRegisterClick = { name, email, pass, confirm, role ->
                    authViewModel.register(name, email, pass, confirm, role)
                },
                onNavigateToLogin = {
                    authViewModel.clearMessages()
                    navController.navigate(Screen.Login.route)
                }
            )
        }

        composable(Screen.ShowCode.route) {
            ShowPairingCodeScreen(
                uiState = uiState,
                onGenerateNewCode = { authViewModel.generatePairingCode() },
                onAcceptRequest = { authViewModel.acceptRequest() },
                onRejectRequest = { authViewModel.rejectRequest() },
                onLogoutClick = {
                    authViewModel.logout()
                    navController.navigate(Screen.Landing.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onConnectedNavigate = {
                    val target = if (uiState.currentCouple?.pregnancyStartDate == null) {
                        Screen.PregnancyDateSetup.route
                    } else {
                        Screen.MainDashboard.route
                    }
                    navController.navigate(target) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Screen.PregnancyDateSetup.route) {
            PregnancyDateSetupScreen(
                uiState = uiState,
                onSavePregnancyDate = { dateMillis ->
                    authViewModel.updatePregnancyStartDate(dateMillis)
                },
                onSkipForNow = {
                    authViewModel.clearMessages()
                    navController.navigate(Screen.MainDashboard.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                onLogoutClick = {
                    authViewModel.logout()
                    navController.navigate(Screen.Landing.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onCompletedNavigate = {
                    authViewModel.resetPregnancyDateSavedFlag()
                    authViewModel.clearMessages()
                    navController.navigate(Screen.MainDashboard.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Screen.EnterCode.route) {
            EnterPairingCodeScreen(
                uiState = uiState,
                onSubmitCode = { code ->
                    authViewModel.submitPairingCode(code)
                },
                onLogoutClick = {
                    authViewModel.logout()
                    navController.navigate(Screen.Landing.route) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onConnectedNavigate = {
                    navController.navigate(Screen.MainDashboard.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Screen.MainDashboard.route) {
            HomeScreen(
                currentUser = uiState.currentUser,
                currentCouple = uiState.currentCouple,
                onNavigateToNotes = {
                    val isWife = uiState.currentUser?.role == UserRole.ISTRI
                    if (isWife) {
                        navController.navigate(Screen.WifeNotes.route)
                    } else {
                        navController.navigate(Screen.HusbandNotes.route)
                    }
                },
                onNavigateToLearning = {
                    navController.navigate(Screen.LearningCatalog.route)
                },
                onNavigateToSchedule = {
                    navController.navigate(Screen.AncTimeline.route)
                },
                onNavigateToHusbandPrep = {
                    val nextSchedule = scheduleUiState.schedules.firstOrNull()
                    if (nextSchedule != null) {
                        scheduleViewModel.selectSchedule(nextSchedule)
                        navController.navigate(Screen.HusbandSchedule.route)
                    } else {
                        navController.navigate(Screen.AncTimeline.route)
                    }
                },
                onNavigateToProfile = {
                    navController.navigate(Screen.AccountProfile.route) {
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(Screen.AccountProfile.route) {
            AccountProfileScreen(
                user = uiState.currentUser,
                couple = uiState.currentCouple,
                isUpdatingPregnancyDate = uiState.isUpdatingPregnancyDate,
                errorMessage = uiState.errorMessage,
                successMessage = uiState.successMessage,
                onSavePregnancyDate = { dateMillis ->
                    authViewModel.updatePregnancyStartDate(dateMillis)
                },
                onClearMessages = {
                    authViewModel.clearMessages()
                    authViewModel.resetPregnancyDateSavedFlag()
                },
                onLogoutClick = {
                    authViewModel.logout()
                    navController.navigate(Screen.Landing.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.WifeNotes.route) {
            WifeNotesScreen(
                notes = notesUiState.notes,
                pregnancyStartDate = uiState.currentCouple?.pregnancyStartDate,
                onNavigateToAddNote = {
                    notesViewModel.resetSavingState()
                    navController.navigate(Screen.AddNote.route)
                }
            )
        }

        composable(Screen.AddNote.route) {
            AddNoteScreen(
                uiState = notesUiState,
                currentUser = uiState.currentUser,
                coupleId = uiState.currentUser?.coupleId,
                onSaveClick = { mood, content ->
                    val user = uiState.currentUser
                    val coupleId = user?.coupleId ?: ""
                    if (user != null) {
                        notesViewModel.addNote(coupleId, user, mood, content)
                    }
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.HusbandNotes.route) {
            HusbandNotesScreen(
                notes = notesUiState.notes,
                coupleId = uiState.currentUser?.coupleId,
                pregnancyStartDate = uiState.currentCouple?.pregnancyStartDate,
                onMarkAllAsRead = {
                    uiState.currentUser?.coupleId?.let { cId ->
                        notesViewModel.markAllAsRead(cId)
                    }
                },
                onSendResponse = { noteId, response ->
                    uiState.currentUser?.coupleId?.let { cId ->
                        notesViewModel.respondToNote(cId, noteId, response)
                    }
                }
            )
        }

        composable(Screen.LearningCatalog.route) {
            LearningCatalogScreen(
                uiState = learningUiState,
                userRole = uiState.currentUser?.role ?: UserRole.ISTRI,
                pregnancyStartDate = uiState.currentCouple?.pregnancyStartDate,
                onSelectTrimester = { trimester ->
                    learningViewModel.selectTrimester(trimester)
                },
                onSelectModule = { module ->
                    learningViewModel.selectModule(module)
                    navController.navigate(Screen.ModuleDetail.route)
                },
                onOpenHphtDialog = {
                    learningViewModel.openHphtDialog()
                },
                onCloseHphtDialog = {
                    learningViewModel.closeHphtDialog()
                },
                onSaveHpht = { hphtMillis ->
                    learningViewModel.saveHpht(hphtMillis)
                }
            )
        }

        composable(Screen.ModuleDetail.route) {
            ModuleDetailScreen(
                module = learningUiState.selectedModule,
                onMarkCompleted = {
                    learningViewModel.markCurrentModuleAsRead()
                },
                onStartQuiz = {
                    navController.navigate(Screen.Quiz.route)
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.Quiz.route) {
            QuizScreen(
                uiState = learningUiState,
                onSelectOption = { optIdx ->
                    learningViewModel.selectQuizOption(optIdx)
                },
                onNextQuestion = {
                    learningViewModel.nextQuestion()
                },
                onQuizCompleted = {
                    navController.navigate(Screen.QuizResult.route) {
                        popUpTo(Screen.Quiz.route) { inclusive = true }
                    }
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.QuizResult.route) {
            QuizResultScreen(
                quizResult = learningUiState.quizResult,
                onFinishClick = {
                    navController.navigate(Screen.LearningCatalog.route) {
                        popUpTo(Screen.LearningCatalog.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.AncTimeline.route) {
            AncTimelineScreen(
                schedules = scheduleUiState.schedules,
                userRole = uiState.currentUser?.role ?: UserRole.ISTRI,
                onNavigateToAddSchedule = {
                    scheduleViewModel.resetSavedState()
                    navController.navigate(Screen.AddSchedule.route)
                },
                onNavigateToHusbandSchedule = { schedule ->
                    scheduleViewModel.selectSchedule(schedule)
                    navController.navigate(Screen.HusbandSchedule.route)
                },
                onToggleCompletion = { schedule ->
                    scheduleViewModel.toggleCompletion(schedule)
                }
            )
        }

        composable(Screen.AddSchedule.route) {
            AddScheduleScreen(
                uiState = scheduleUiState,
                coupleId = uiState.currentUser?.coupleId,
                onSaveClick = { visitType, title, dateEpoch, location, doctor, notes ->
                    val cId = uiState.currentUser?.coupleId ?: ""
                    scheduleViewModel.addSchedule(cId, visitType, title, dateEpoch, location, doctor, notes)
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.HusbandSchedule.route) {
            HusbandScheduleScreen(
                schedule = scheduleUiState.selectedSchedule,
                onToggleItem = { scheduleId, itemId, isChecked ->
                    scheduleViewModel.toggleHusbandChecklist(scheduleId, itemId, isChecked)
                },
                onBackClick = {
                    navController.popBackStack()
                }
            )
        }
    }
}
