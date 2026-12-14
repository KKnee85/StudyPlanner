package com.swe.studyplanner

import androidx.compose.runtime.*
import com.swe.studyplanner.ui.LoginView
import com.swe.studyplanner.ui.RegistrationView
import com.swe.studyplanner.resources.openResource
import com.swe.studyplanner.resources.chooseFile
import com.swe.studyplanner.theme.StudyPlannerTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import kotlinx.coroutines.delay
import java.awt.Desktop
import java.awt.Dimension
import java.awt.Toolkit
import java.io.File
import java.net.URI

private val UI_SCALE = System.getenv("STUDYPLANNER_UI_SCALE")?.toFloatOrNull() ?: 1f

fun main() = application {
    val state = rememberWindowState(
        size = DpSize(1280.dp, 900.dp),
        position = WindowPosition(Alignment.Center),
    )
    Window(onCloseRequest = ::exitApplication, state = state, title = "StudyPlanner") {
        window.minimumSize = Dimension(520, 460)

        LaunchedEffect(Unit) {

            delay(700)
            val screen = Toolkit.getDefaultToolkit().screenSize
            window.setSize(
                Dimension(
                    (screen.width * 0.96).toInt(),
                    (screen.height * 0.94).toInt(),
                ),
            )
        }
        
         // Account management
        val accountManager = remember { AccountManager() }

        // Navigation state
        var isLoggedIn by remember { mutableStateOf(false) }
        var loggedInUsername by remember { mutableStateOf("") }
        var loggedInAccountId by remember { mutableStateOf<Int?>(null) }
        var showRegistration by remember { mutableStateOf(false) }

        // Error messages
        var loginError by remember { mutableStateOf<String?>(null) }
        var registrationError by remember { mutableStateOf<String?>(null) }

        CompositionLocalProvider(
            LocalDensity provides Density(UI_SCALE, fontScale = UI_SCALE)) {
                StudyPlannerTheme {
                    when {
                    // Successful login or registration
                    isLoggedIn -> {
                        App(
                            username = loggedInUsername,
                            accountId = loggedInAccountId ?: 1,
                            onLogout = {
                                isLoggedIn = false
                                loggedInUsername = ""
                                loggedInAccountId = null
                            },
                            onOpenResource = { resource ->
                                openResource(resource)
                            },
                            onChooseFile = {
                                chooseFile()
                            }
                        )
                    }

                    // Registration screen
                    showRegistration -> {
                        RegistrationView(
                            onRegister = { username, password ->
                                val result = accountManager.createAccount(
                                    username,
                                    password
                                )

                                if (result == null) {
                                    val account = accountManager.findAccount(username)

                                    if (account != null) {
                                        registrationError = null
                                        loggedInUsername = account.username
                                        loggedInAccountId = account.id
                                        isLoggedIn = true
                                    }
                                    
                                } else {
                                    registrationError = result
                                }
                            },
                            onBackToLogin = {
                                showRegistration = false
                                registrationError = null
                            },
                            errorMessage = registrationError
                        )
                    }

                    // Login screen
                    else -> {
                        LoginView(
                            onLogin = { username, password ->
                                val account = accountManager.login(username, password)

                                if (account != null) {
                                    loginError = null
                                    loggedInUsername = account.username
                                    loggedInAccountId = account.id
                                    isLoggedIn = true
                                } else {
                                    loginError = "Incorrect username or password."
                                }
                            },
                            onCreateAccount = {
                                loginError = null
                                showRegistration = true
                            },
                            errorMessage = loginError
                        )
                    }
                }
            }
        }
    }
}