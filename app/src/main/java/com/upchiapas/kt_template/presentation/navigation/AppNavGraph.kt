package com.upchiapas.kt_template.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.upchiapas.kt_template.domain.model.UserRole
import com.upchiapas.kt_template.domain.repository.SessionManager
import com.upchiapas.kt_template.domain.model.PetStatus
import com.upchiapas.kt_template.presentation.features.adoptions.AdoptionCatalogScreen
import com.upchiapas.kt_template.presentation.features.adoptions.AdoptionRequestsScreen
import com.upchiapas.kt_template.presentation.features.auth.LoginScreen
import com.upchiapas.kt_template.presentation.features.auth.RegisterScreen
import com.upchiapas.kt_template.presentation.features.contact.ContactScreen
import com.upchiapas.kt_template.presentation.features.home.HomeOwnerScreen
import com.upchiapas.kt_template.presentation.features.home.HomeVetScreen
import com.upchiapas.kt_template.presentation.features.medical.MedicalCardScreen
import com.upchiapas.kt_template.presentation.features.pets.CreatePetScreen
import com.upchiapas.kt_template.presentation.features.pets.MyPetsScreen
import com.upchiapas.kt_template.presentation.features.radar.AlertDetailScreen
import com.upchiapas.kt_template.presentation.features.radar.RadarListScreen

@Composable
fun AppNavGraph(
    sessionManager: SessionManager,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    targetRoute: String? = null,
    resourceId: String? = null,
) {
    val session by sessionManager.sessionFlow.collectAsStateWithLifecycle(initialValue = null)
    var deepLinkProcessed by remember { mutableStateOf(false) }

    // Escucha de unauthorizedEvents
    LaunchedEffect(Unit) {
        sessionManager.unauthorizedEvents.collect {
            navController.navigate(Screen.Login) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    // Redirección por sesión / DeepLink de notificaciones FCM
    LaunchedEffect(session, targetRoute, resourceId) {
        val currentSession = session
        if (currentSession != null && !deepLinkProcessed) {
            if (!targetRoute.isNullOrBlank()) {
                when (targetRoute) {
                    "adoptions_list" -> {
                        navController.navigate(Screen.AdoptionsList(resourceId))
                        deepLinkProcessed = true
                    }
                    "medical_card" -> {
                        if (resourceId != null) {
                            navController.navigate(Screen.MedicalCard(resourceId))
                            deepLinkProcessed = true
                        }
                    }
                    "lost_alert_detail" -> {
                        if (resourceId != null) {
                            navController.navigate(Screen.LostAlertDetail(resourceId))
                            deepLinkProcessed = true
                        }
                    }
                }
            } else {
                val startScreen = when (currentSession.user.role) {
                    UserRole.VETERINARIO_REFUGIO -> Screen.HomeVet
                    UserRole.DUENO_ADOPTANTE -> Screen.HomeOwner
                }
                navController.navigate(startScreen) {
                    popUpTo(Screen.Login) { inclusive = true }
                }
            }
        }
    }

    val startDestination: Screen = if (session != null) {
        when (session?.user?.role) {
            UserRole.VETERINARIO_REFUGIO -> Screen.HomeVet
            else -> Screen.HomeOwner
        }
    } else {
        Screen.Login
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
    ) {
        composable<Screen.Login> {
            LoginScreen(
                onNavigateToRegister = {
                    navController.navigate(Screen.Register)
                },
                onLoginSuccess = {
                    val target = when (session?.user?.role) {
                        UserRole.VETERINARIO_REFUGIO -> Screen.HomeVet
                        else -> Screen.HomeOwner
                    }
                    navController.navigate(target) {
                        popUpTo(Screen.Login) { inclusive = true }
                    }
                },
            )
        }

        composable<Screen.Register> {
            RegisterScreen(
                onNavigateToLogin = {
                    navController.popBackStack()
                },
                onRegisterSuccess = {
                    val target = when (session?.user?.role) {
                        UserRole.VETERINARIO_REFUGIO -> Screen.HomeVet
                        else -> Screen.HomeOwner
                    }
                    navController.navigate(target) {
                        popUpTo(Screen.Login) { inclusive = true }
                    }
                },
            )
        }

        composable<Screen.HomeVet> {
            HomeVetScreen(
                onNavigateToPets = { navController.navigate(Screen.PetsList) },
                onNavigateToAdoptions = { navController.navigate(Screen.AdoptionsList()) },
                onNavigateToRadar = { navController.navigate(Screen.RadarList) },
                onNavigateToContact = { navController.navigate(Screen.Contact) },
                onLogout = {
                    navController.navigate(Screen.Login) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }

        composable<Screen.HomeOwner> {
            HomeOwnerScreen(
                onNavigateToPets = { navController.navigate(Screen.PetsList) },
                onNavigateToAdoptions = { navController.navigate(Screen.AdoptionsList()) },
                onNavigateToRadar = { navController.navigate(Screen.RadarList) },
                onNavigateToContact = { navController.navigate(Screen.Contact) },
                onLogout = {
                    navController.navigate(Screen.Login) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }

        composable<Screen.Contact> {
            ContactScreen(
                onNavigateBack = { navController.popBackStack() },
            )
        }

        // Módulo de Mascotas
        composable<Screen.PetsList> {
            MyPetsScreen(
                onNavigateToCreatePet = { navController.navigate(Screen.CreatePet()) },
                onNavigateToMedicalCard = { petId -> navController.navigate(Screen.MedicalCard(petId)) },
                onNavigateToReportLost = { _ -> navController.navigate(Screen.RadarList) },
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable<Screen.CreatePet> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.CreatePet>()
            CreatePetScreen(
                initialStatus = args.initialStatus,
                onPetCreated = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() },
            )
        }

        // Cartilla Médica Online
        composable<Screen.MedicalCard> { backStackEntry ->
            val args = runCatching { backStackEntry.toRoute<Screen.MedicalCard>() }.getOrNull()
            MedicalCardScreen(
                petId = args?.petId.orEmpty(),
                onNavigateBack = { navController.popBackStack() },
            )
        }

        // Radar de Extravíos SOS
        composable<Screen.RadarList> {
            RadarListScreen(
                onNavigateToAlertDetail = { alertId -> navController.navigate(Screen.LostAlertDetail(alertId)) },
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable<Screen.LostAlertDetail> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.LostAlertDetail>()
            AlertDetailScreen(
                alertId = args.alertId,
                onNavigateBack = { navController.popBackStack() },
            )
        }

        composable<Screen.AdoptionsList> { backStackEntry ->
            val args = backStackEntry.toRoute<Screen.AdoptionsList>()
            val isShelter = session?.user?.role == UserRole.VETERINARIO_REFUGIO
            if (isShelter) {
                AdoptionRequestsScreen(
                    highlightedAdoptionId = args.adoptionId,
                    onNavigateToPublishPet = {
                        navController.navigate(
                            Screen.CreatePet(initialStatus = PetStatus.DISPONIBLE_ADOPCION.name),
                        )
                    },
                    onNavigateBack = { navController.popBackStack() },
                )
            } else {
                AdoptionCatalogScreen(
                    highlightedAdoptionId = args.adoptionId,
                    onNavigateBack = { navController.popBackStack() },
                )
            }
        }
    }
}
