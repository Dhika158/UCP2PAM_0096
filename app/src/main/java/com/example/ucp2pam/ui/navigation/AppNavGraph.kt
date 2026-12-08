package com.example.ucp2pam.ui.navigation

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.TernakApp
import com.example.ternakku.ui.screens.HewanFormScreen
import com.example.ternakku.ui.screens.HewanListScreen
import com.example.ternakku.ui.screens.LoginScreen
import com.example.ternakku.ui.screens.RegisterScreen
import com.example.ternakku.ui.viewmodel.AuthViewModel
import com.example.ternakku.ui.viewmodel.HewanViewModel

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val LIST = "list"
    const val FORM = "form/{id}"
    fun form(id: Int = -1) = "form/$id"
}

@Composable
fun AppNavGraph(app: TernakApp) {
    val navController = rememberNavController()
    val authVm: AuthViewModel = viewModel(factory = app.viewModelFactory)
    val hewanVm: HewanViewModel = viewModel(factory = app.viewModelFactory)

    val token by app.tokenManager.token.collectAsState()
    val startDestination = remember { if (app.tokenManager.getToken() != null) Routes.LIST else Routes.LOGIN }

    // Guard navigasi: token ada -> masuk list; token hilang (logout / kadaluarsa) -> kembali ke login
    LaunchedEffect(token) {
        val route = navController.currentDestination?.route
        val onAuthScreen = route == Routes.LOGIN || route == Routes.REGISTER
        if (token != null && onAuthScreen) {
            navController.navigate(Routes.LIST) { popUpTo(0) { inclusive = true } }
        } else if (token == null && route != null && !onAuthScreen) {
            navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.LOGIN) {
            LoginScreen(authVm, onGoRegister = { navController.navigate(Routes.REGISTER) })
        }
        composable(Routes.REGISTER) {
            RegisterScreen(authVm, onBack = { navController.popBackStack() })
        }
        composable(Routes.LIST) {
            HewanListScreen(
                vm = hewanVm,
                username = app.tokenManager.getUsername(),
                onAdd = { navController.navigate(Routes.form()) },
                onEdit = { id -> navController.navigate(Routes.form(id)) },
                onLogout = { authVm.logout() }
            )
        }
        composable(
            route = Routes.FORM,
            arguments = listOf(navArgument("id") { type = NavType.IntType; defaultValue = -1 })
        ) { entry ->
            val id = entry.arguments?.getInt("id") ?: -1
            HewanFormScreen(
                vm = hewanVm,
                id = if (id == -1) null else id,
                onBack = { navController.popBackStack() }
            )
        }
    }
}