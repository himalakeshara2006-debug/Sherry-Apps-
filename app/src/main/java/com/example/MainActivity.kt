package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.attemptAutoSignIn
import com.example.data.JahutaChatRepository
import com.example.data.JahutaFirestoreRepository
import com.example.data.JahutaSoundAndShowcaseRepository
import com.example.data.PreferencesRepository
import com.example.localization.LocalAppLanguage
import com.example.localization.LocalJahutaStrings
import com.example.localization.stringsFor
import com.example.media.JahutaAmbienceEngine
import com.example.media.LocalAmbienceEngine
import com.example.media.TraditionalAudioEngine
import com.example.model.AppPreferences
import com.example.ui.components.LocalTouchEffects
import com.example.ui.screens.JahutaAppShell
import com.example.ui.screens.SplashOverlay
import com.example.ui.theme.JahutaTheme
import com.example.ui.theme.KandyanGold
import com.example.ui.theme.ObsidianBlack
import com.example.viewmodel.JahutaViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch

internal fun FirebaseAuth.authStateFlow(): Flow<FirebaseUser?> = callbackFlow {
    val listener = FirebaseAuth.AuthStateListener { auth ->
        trySend(auth.currentUser)
    }
    addAuthStateListener(listener)
    awaitClose { removeAuthStateListener(listener) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val darkScrim = ObsidianBlack.toArgb()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(darkScrim),
            navigationBarStyle = SystemBarStyle.dark(darkScrim)
        )
        setContent {
            JahutaRoot()
        }
    }
}

@Composable
fun JahutaRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val preferencesRepository = remember(context) { PreferencesRepository(context) }
    val ambienceEngine = remember(context) { JahutaAmbienceEngine(context) }
    val loadedPreferences by preferencesRepository.preferencesFlow
        .collectAsStateWithLifecycle(initialValue = null)
    val preferences = loadedPreferences ?: AppPreferences()

    val currentUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    var showSplash by remember { mutableStateOf(true) }
    var isRestoringSession by remember { mutableStateOf(Firebase.auth.currentUser == null) }
    var attemptedAutoSignInOnce by remember { mutableStateOf(false) }

    DisposableEffect(ambienceEngine) {
        onDispose { ambienceEngine.release() }
    }

    LaunchedEffect(currentUser?.uid) {
        val signedInUser = currentUser
        if (signedInUser != null) {
            isRestoringSession = false
            preferencesRepository.saveSignedInAccount(
                email = signedInUser.email,
                displayName = signedInUser.displayName
            )
        }
    }

    LaunchedEffect(loadedPreferences, currentUser?.uid) {
        val prefs = loadedPreferences ?: return@LaunchedEffect
        if (currentUser != null) {
            isRestoringSession = false
            return@LaunchedEffect
        }
        if (prefs.hasSignedOutManually || attemptedAutoSignInOnce) {
            isRestoringSession = false
            return@LaunchedEffect
        }
        attemptedAutoSignInOnce = true
        isRestoringSession = true
        val credentialManager = CredentialManager.create(context)
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { isRestoringSession = false },
            onUnauthenticated = { isRestoringSession = false },
            scope = scope
        )
    }

    val language = preferences.language
    val strings = stringsFor(language)

    JahutaTheme(language = language) {
        CompositionLocalProvider(
            LocalAppLanguage provides language,
            LocalJahutaStrings provides strings,
            LocalAmbienceEngine provides ambienceEngine,
            LocalTouchEffects provides { ambienceEngine.playTouchChime() }
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                val user = currentUser
                if (user == null) {
                    if (isRestoringSession) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(ObsidianBlack),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = KandyanGold)
                        }
                    } else {
                        AuthScreen(
                            onAuthSuccess = {},
                            onToggleLanguage = {
                                scope.launch {
                                    preferencesRepository.setLanguage(language.toggled())
                                }
                            },
                            savedEmail = preferences.savedUserEmail,
                            savedName = preferences.savedUserName,
                            onClearSavedAccount = {
                                scope.launch {
                                    preferencesRepository.clearSavedAccount()
                                }
                            }
                        )
                    }
                } else {
                    val uid = user.uid
                    key(uid) {
                        val jahutaViewModel: JahutaViewModel = viewModel(
                            key = uid,
                            factory = viewModelFactory {
                                initializer {
                                    val app = checkNotNull(this[APPLICATION_KEY]) {
                                        "APPLICATION_KEY missing from CreationExtras"
                                    }
                                    val databaseId = app.getString(R.string.firestore_database_id)
                                    val db = FirebaseFirestore.getInstance(databaseId)
                                    JahutaViewModel(
                                        repository = JahutaFirestoreRepository(db),
                                        soundAndShowcaseRepository = JahutaSoundAndShowcaseRepository(db),
                                        chatRepository = JahutaChatRepository(db),
                                        preferencesRepository = PreferencesRepository(app),
                                        audioEngine = TraditionalAudioEngine(),
                                        currentUserId = uid,
                                        firebaseUser = user
                                    )
                                }
                            }
                        )
                        JahutaAppShell(
                            currentUserId = uid,
                            userEmail = user.email,
                            viewModel = jahutaViewModel
                        )
                    }
                }

                AnimatedVisibility(
                    visible = showSplash,
                    exit = fadeOut()
                ) {
                    SplashOverlay(onFinished = { showSplash = false })
                }
            }
        }
    }
}
