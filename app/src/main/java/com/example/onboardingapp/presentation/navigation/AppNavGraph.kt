package com.example.onboardingapp.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.onboardingapp.presentation.dashboard.DashboardScreen
import com.example.onboardingapp.presentation.login.LoginScreen
import com.example.onboardingapp.presentation.profile.ProfileScreen
import com.example.onboardingapp.presentation.register.RegisterScreen
import com.example.onboardingapp.presentation.updatedetails.UpdateDetailsScreen

object ScreenRoutes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val DASHBOARD = "dashboard"
    const val PROFILE = "profile"
    const val UPDATE_DETAILS = "update_details"
}

@Composable
fun AppNavGraph(
    startDestination: String = ScreenRoutes.LOGIN,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(ScreenRoutes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(ScreenRoutes.DASHBOARD) {
                        popUpTo(ScreenRoutes.LOGIN) { inclusive = true }
                    }
                },
                onGoToRegister = {
                    navController.navigate(ScreenRoutes.REGISTER)
                }
            )
        }

        composable(ScreenRoutes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.navigate(ScreenRoutes.DASHBOARD) {
                        popUpTo(ScreenRoutes.REGISTER) { inclusive = true }
                    }
                },
                onGoToLogin = {
                    navController.popBackStack()
                }
            )
        }

        composable(ScreenRoutes.DASHBOARD) {
            DashboardScreen(
                onProfileClick = {
                    navController.navigate(ScreenRoutes.PROFILE)
                }
            )
        }

        composable(ScreenRoutes.PROFILE) {
            ProfileScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onNavigateToUpdateDetails = {
                    navController.navigate(ScreenRoutes.UPDATE_DETAILS)
                },
                onLoggedOut = {
                    navController.navigate(ScreenRoutes.LOGIN) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable(ScreenRoutes.UPDATE_DETAILS) {
            UpdateDetailsScreen(
                onNavigateBack = {
                    navController.popBackStack()
                },
                onUpdateSuccess = {
                    navController.popBackStack()
                }
            )
        }
    }
}
