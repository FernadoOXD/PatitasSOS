package com.upchiapas.kt_template

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.upchiapas.kt_template.data.fcm.PatitasFirebaseMessagingService
import com.upchiapas.kt_template.domain.repository.SessionManager
import com.upchiapas.kt_template.presentation.navigation.AppNavGraph
import com.upchiapas.kt_template.ui.theme.Kt_templateTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var sessionManager: SessionManager

    private var targetRouteState by mutableStateOf<String?>(null)
    private var resourceIdState by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        extractIntentExtras(intent)

        setContent {
            Kt_templateTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    AppNavGraph(
                        sessionManager = sessionManager,
                        targetRoute = targetRouteState,
                        resourceId = resourceIdState,
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        extractIntentExtras(intent)
    }

    private fun extractIntentExtras(intent: Intent?) {
        targetRouteState = intent?.getStringExtra(PatitasFirebaseMessagingService.EXTRA_TARGET_ROUTE)
        resourceIdState = intent?.getStringExtra(PatitasFirebaseMessagingService.EXTRA_RESOURCE_ID)
    }
}
