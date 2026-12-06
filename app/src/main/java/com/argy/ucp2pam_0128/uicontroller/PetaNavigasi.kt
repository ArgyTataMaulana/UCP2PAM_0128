package com.argy.ucp2pam_0128.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.argy.ucp2pam_0128.repositori.AplikasiTernakKU
import com.argy.ucp2pam_0128.uicontroller.route.DestinasiDetail
import com.argy.ucp2pam_0128.uicontroller.route.DestinasiEdit
import com.argy.ucp2pam_0128.uicontroller.route.DestinasiEntry
import com.argy.ucp2pam_0128.uicontroller.route.DestinasiHome
import com.argy.ucp2pam_0128.uicontroller.route.DestinasiLogin
import com.argy.ucp2pam_0128.uicontroller.route.DestinasiRegister
import com.argy.ucp2pam_0128.view.DetailHewanScreen
import com.argy.ucp2pam_0128.view.EditHewanScreen
import com.argy.ucp2pam_0128.view.EntryHewanScreen
import com.argy.ucp2pam_0128.view.HomeScreen
import com.argy.ucp2pam_0128.view.LoginScreen
import com.argy.ucp2pam_0128.view.RegisterScreen

@Composable
fun TernakKUApp(
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val startDestination = remember {
        val app = context.applicationContext as AplikasiTernakKU
        if (app.container.tokenManager.isLoggedIn()) {
            DestinasiHome.route
        } else {
            DestinasiLogin.route
        }
    }

    HostNavigasi(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    )
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    startDestination: String,
    modifier: Modifier = Modifier
) {
    val redirectToLogin: () -> Unit = {
        navController.navigate(DestinasiLogin.route) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
    ) {
        composable(DestinasiLogin.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(DestinasiHome.route) {
                        popUpTo(DestinasiLogin.route) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                navigateToRegister = {
                    navController.navigate(DestinasiRegister.route)
                }
            )
        }

        composable(DestinasiRegister.route) {
            RegisterScreen(
                onRegisterSuccess = {
                    navController.popBackStack()
                },
                navigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(DestinasiHome.route) {
            HomeScreen(
                navigateToItemEntry = {
                    navController.navigate(DestinasiEntry.route)
                },
                navigateToItemDetail = { id ->
                    navController.navigate("${DestinasiDetail.route}/$id")
                },
                onLogout = redirectToLogin
            )
        }

        composable(DestinasiEntry.route) {
            EntryHewanScreen(
                navigateBack = {
                    navController.popBackStack()
                },
                onSessionExpired = redirectToLogin
            )
        }

        composable(
            route = DestinasiDetail.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiDetail.itemIdArg) {
                    type = NavType.IntType
                }
            )
        ) {
            DetailHewanScreen(
                navigateToEditItem = { id ->
                    navController.navigate("${DestinasiEdit.route}/$id")
                },
                navigateBack = {
                    navController.popBackStack()
                },
                onSessionExpired = redirectToLogin
            )
        }

        composable(
            route = DestinasiEdit.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiEdit.itemIdArg) {
                    type = NavType.IntType
                }
            )
        ) {
            EditHewanScreen(
                navigateBack = {
                    navController.popBackStack()
                },
                onNavigateUp = {
                    navController.navigateUp()
                },
                onSessionExpired = redirectToLogin
            )
        }
    }
}
