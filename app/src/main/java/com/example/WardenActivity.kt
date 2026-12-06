package com.example

import android.content.Intent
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
import com.example.data.model.WardenDirectoryEntry
import com.example.data.preferences.AppThemeMode
import com.example.data.preferences.ThemePreferenceManager
import com.example.data.seed.CampusCatalog
import com.example.domain.HostelAiService
import com.example.ui.screens.LoadingTransitionScreen
import com.example.ui.theme.HostelSmartMatchTheme
import com.example.ui.viewmodel.WardenViewModel
import com.example.ui.warden.WardenAccessDeniedScreen
import com.example.ui.warden.WardenAuthScreen
import com.example.ui.warden.WardenPortalScreen
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class WardenActivity : ComponentActivity() {
    companion object {
        const val EXTRA_WARDEN_ID = "extra_warden_id"
    }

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

            val initialWarden = remember(intent) {
                intent?.getStringExtra(EXTRA_WARDEN_ID)?.let { CampusCatalog.findWarden(it) }
            }

            HostelSmartMatchTheme(darkTheme = isDarkTheme) {
                WardenAppNavigation(
                    isDarkTheme = isDarkTheme,
                    initialWarden = initialWarden,
                    onToggleTheme = onToggleTheme,
                    onOpenStudentApp = {
                        val studentIntent = Intent(this, MainActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
                            intent?.getStringExtra("FIREBASE_APPCHECK_DEBUG_TOKEN")?.let { token ->
                                putExtra("FIREBASE_APPCHECK_DEBUG_TOKEN", token)
                            }
                        }
                        startActivity(studentIntent)
                    }
                )
            }
        }
    }
}

@Composable
fun WardenAppNavigation(
    isDarkTheme: Boolean,
    initialWarden: WardenDirectoryEntry? = null,
    onToggleTheme: () -> Unit,
    onOpenStudentApp: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val auth = Firebase.auth
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var selectedWarden by remember(initialWarden) { mutableStateOf(initialWarden) }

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
        WardenAuthScreen(
            isDarkTheme = isDarkTheme,
            onToggleTheme = onToggleTheme,
            onOpenStudentApp = onOpenStudentApp,
            onWardenSelected = { selectedWarden = it },
            onAuthSuccess = {}
        )
    } else {
        val uid = user.uid
        key(uid) {
            var showSplash by remember(uid) { mutableStateOf(true) }

            val viewModel: WardenViewModel = viewModel(
                key = "warden_$uid",
                factory = viewModelFactory {
                    initializer {
                        val app = checkNotNull(this[APPLICATION_KEY]) {
                            "APPLICATION_KEY missing from CreationExtras"
                        }
                        val databaseId = app.getString(R.string.firestore_database_id)
                        val db = FirebaseFirestore.getInstance(databaseId)
                        WardenViewModel(
                            repository = HostelRepository(db, auth),
                            aiService = HostelAiService(),
                            currentUserId = uid,
                            currentUserEmail = user.email.orEmpty(),
                            currentUserName = selectedWarden?.name ?: user.displayName.orEmpty()
                        )
                    }
                }
            )

            if (showSplash) {
                LoadingTransitionScreen(
                    userName = selectedWarden?.name
                        ?: user.displayName.orEmpty().ifBlank { "Hostel Warden" },
                    onFinished = { showSplash = false }
                )
            } else if (!viewModel.isAdmin) {
                WardenAccessDeniedScreen(
                    signedInEmail = user.email.orEmpty(),
                    onSwitchAccount = {
                        selectedWarden = null
                        signOut(credentialManager = credentialManager, scope = scope)
                    },
                    onOpenStudentApp = onOpenStudentApp
                )
            } else {
                WardenPortalScreen(
                    viewModel = viewModel,
                    activeWarden = selectedWarden,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = onToggleTheme,
                    onOpenStudentApp = onOpenStudentApp,
                    onSignOutClick = {
                        selectedWarden = null
                        signOut(credentialManager = credentialManager, scope = scope)
                    }
                )
            }
        }
    }
}
