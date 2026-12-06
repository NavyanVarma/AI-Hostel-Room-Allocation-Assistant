package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.HostelRepository
import com.example.data.firebase.attemptAutoSignIn
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.configureAppCheck
import com.example.data.firebase.signOut
import com.example.data.model.UiState
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.ThemePreferenceManager
import com.example.domain.HostelAiService
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.LoadingTransitionScreen
import com.example.ui.screens.MainPortalScreen
import com.example.ui.screens.RegistrationDraft
import com.example.ui.screens.RegistrationScreen
import com.example.ui.theme.HostelSmartMatchTheme
import com.example.ui.viewmodel.HostelViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Configure App Check with launch Intent before any UI, ViewModels, or Firebase operations
        configureAppCheck(this, intent)

        setContent {
            val context = LocalContext.current
            val themeManager = remember(context) { ThemePreferenceManager(context.applicationContext) }
            val themeMode by themeManager.themeModeFlow.collectAsStateWithLifecycle(initialValue = AppThemeMode.SYSTEM)
            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (themeMode) {
                AppThemeMode.DARK -> true
                AppThemeMode.LIGHT -> false
                AppThemeMode.SYSTEM -> systemDark
            }
            val scope = rememberCoroutineScope()
            val onToggleTheme: () -> Unit = {
                val nextMode = if (isDarkTheme) AppThemeMode.LIGHT else AppThemeMode.DARK
                scope.launch { themeManager.setThemeMode(nextMode) }
            }

            HostelSmartMatchTheme(darkTheme = isDarkTheme) {
                AppNavigation(
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme
                )
            }
        }
    }
}

@Composable
fun AppNavigation(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var pendingDraft by remember { mutableStateOf<RegistrationDraft?>(null) }

    LaunchedEffect(Unit) {
        withFrameNanos { }
        delay(120L)
        if (auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(
            isDarkTheme = isDarkTheme,
            onToggleTheme = onToggleTheme,
            onRegistrationDraftReady = { draft -> pendingDraft = draft },
            onAuthSuccess = {}
        )
    } else {
        val uid = user.uid
        key(uid) {
            var showSplash by remember(uid) { mutableStateOf(true) }

            val viewModel: HostelViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        HostelViewModel(
                            repository = HostelRepository(db, auth),
                            aiService = HostelAiService(),
                            currentUserId = uid,
                            currentUserEmail = user.email.orEmpty(),
                            currentUserName = user.displayName.orEmpty()
                        )
                    }
                }
            )

            val profileState by viewModel.profileState.collectAsStateWithLifecycle()
            val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()
            val actionStatus by viewModel.actionStatus.collectAsStateWithLifecycle()

            if (showSplash) {
                LoadingTransitionScreen(
                    userName = user.displayName.orEmpty(),
                    onFinished = { showSplash = false }
                )
            } else {
                val profileLoaded = profileState is UiState.Success
                val profile = (profileState as? UiState.Success)?.data

                if (profileLoaded && profile == null && !viewModel.isAdmin) {
                    val initialDraft = remember(pendingDraft, user.displayName) {
                        val base = pendingDraft ?: RegistrationDraft()
                        base.copy(
                            fullName = base.fullName.ifBlank { user.displayName.orEmpty() }
                        )
                    }
                    RegistrationScreen(
                        email = user.email.orEmpty(),
                        isEmailVerified = user.isEmailVerified,
                        initialDraft = initialDraft,
                        isSubmitting = isSubmitting,
                        errorMessage = actionStatus,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = onToggleTheme,
                        onCompleteRegistration = { draft ->
                            viewModel.saveStudentProfile(
                                fullName = draft.fullName,
                                phone = draft.phone,
                                registrationId = draft.registrationId,
                                gender = draft.gender,
                                program = draft.program,
                                studyEnvironment = draft.studyEnvironment,
                                sleepSchedule = draft.sleepSchedule,
                                cleanlinessLevel = draft.cleanlinessLevel
                            )
                            pendingDraft = null
                        },
                        onSignOut = {
                            pendingDraft = null
                            signOut(credentialManager = credentialManager, scope = scope)
                        }
                    )
                } else {
                    MainPortalScreen(
                        viewModel = viewModel,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = onToggleTheme,
                        onSignOutClick = {
                            pendingDraft = null
                            signOut(credentialManager = credentialManager, scope = scope)
                        }
                    )
                }
            }
        }
    }
}
