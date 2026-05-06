package com.flash.starkhouse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import com.flash.starkhouse.data.local.datastore.TokenManager
import com.flash.starkhouse.data.local.datastore.ThemeManager
import com.flash.starkhouse.presentation.navigation.MainNavigation
import com.flash.starkhouse.ui.theme.StarkHouseTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var tokenManager: TokenManager

    @Inject
    lateinit var themeManager: ThemeManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            var isDarkMode by remember { mutableStateOf(false) }

            LaunchedEffect(Unit) {
                themeManager.isDarkMode().collect { isDarkMode = it }
            }

            StarkHouseTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    var isLoggedIn by remember { mutableStateOf(false) }
                    var isLoading by remember { mutableStateOf(true) }

                    LaunchedEffect(Unit) {
                        try {
                            isLoggedIn = tokenManager.isLoggedIn()
                        } catch (e: Exception) {
                            isLoggedIn = false
                        }
                        isLoading = false
                    }

                    if (isLoading) {
                        androidx.compose.material3.CircularProgressIndicator(
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        MainNavigation(
                            isLoggedIn = isLoggedIn,
                            onLogout = {
                                isLoggedIn = false
                            }
                        )
                    }
                }
            }
        }
    }
}