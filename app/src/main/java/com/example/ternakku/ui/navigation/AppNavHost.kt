package com.example.ternakku.ui.navigation

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ternakku.TernakApp
import com.example.ternakku.ui.screen.DetailScreen
import com.example.ternakku.ui.screen.FormScreen
import com.example.ternakku.ui.screen.ListScreen
import com.example.ternakku.ui.screen.LoginScreen
import com.example.ternakku.ui.viewmodel.AppViewModelFactory
import com.example.ternakku.ui.viewmodel.AuthViewModel
import com.example.ternakku.ui.viewmodel.KatalogViewModel

object Routes {
    const val LOGIN = "login"
    const val LIST = "list"
    const val DETAIL = "detail/{id}"
    const val FORM = "form?id={id}"
    fun detail(id: Int) = "detail/$id"
    fun form(id: Int? = null) = if (id == null) "form" else "form?id=$id"
}

@Composable
fun AppNavHost() {
    val app = LocalContext.current.applicationContext as TernakApp
    val factory = remember { AppViewModelFactory(app.authRepo, app.katalogRepo) }
    val nav = rememberNavController()
    val authVm: AuthViewModel = viewModel(factory = factory)
    val katalogVm: KatalogViewModel = viewModel(factory = factory)

    // Tentukan layar awal: sudah punya token -> katalog, belum -> login
    var start by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        start = if (app.authRepo.hasToken()) Routes.LIST else Routes.LOGIN
    }
    val startDestination = start ?: return

    val goLogin: () -> Unit = {
        authVm.logout {
            katalogVm.reset()
            nav.navigate(Routes.LOGIN) { popUpTo(0) }
        }
    }

    NavHost(navController = nav, startDestination = startDestination) {
        composable(Routes.LOGIN) {
            LoginScreen(authVm) {
                authVm.consumeSuccess()
                nav.navigate(Routes.LIST) { popUpTo(Routes.LOGIN) { inclusive = true } }
            }
        }
        composable(Routes.LIST) {
            ListScreen(
                vm = katalogVm,
                onAdd = { nav.navigate(Routes.form()) },
                onOpen = { nav.navigate(Routes.detail(it)) },
                onLogout = goLogin,
                onUnauthorized = goLogin
            )
        }
        composable(
            Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entry ->
            DetailScreen(
                vm = katalogVm,
                id = entry.arguments!!.getInt("id"),
                onEdit = { nav.navigate(Routes.form(it)) },
                onBack = { nav.popBackStack() }
            )
        }
        composable(
            Routes.FORM,
            arguments = listOf(navArgument("id") { type = NavType.IntType; defaultValue = -1 })
        ) { entry ->
            val id = entry.arguments!!.getInt("id").takeIf { it != -1 }
            FormScreen(vm = katalogVm, id = id, onBack = { nav.popBackStack() })
        }
    }
}
