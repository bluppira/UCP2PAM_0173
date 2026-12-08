package com.example.ucp2.uicontroller

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2.repositori.AplikasiTernak
import com.example.ucp2.uicontroller.route.*
import com.example.ucp2.view.*

@Composable
fun TernakKUApp(navController: NavHostController = rememberNavController()) {
    HostNavigasi(navController)
}

@Composable
fun HostNavigasi(navController: NavHostController) {
    val session = (LocalContext.current.applicationContext as AplikasiTernak).container.session
    val token by session.token.collectAsStateWithLifecycle()
    val start = remember {
        if (session.token.value == null) DestinasiLogin.route else DestinasiHome.route
    }

    NavHost(navController = navController, startDestination = start) {
        composable(DestinasiLogin.route) {
            HalamanLogin(onRegister = { navController.navigate(DestinasiRegister.route) })
        }
        composable(DestinasiRegister.route) {
            HalamanRegister(onDone = { navController.popBackStack() })
        }
        composable(DestinasiHome.route) {
            HalamanHome(
                onAdd = { navController.navigate(DestinasiEntry.route) },
                onDetail = { navController.navigate("${DestinasiDetail.route}/$it") }
            )
        }
        composable(DestinasiEntry.route) {
            HalamanEntry(onBack = { navController.popBackStack() })
        }
        composable(
            DestinasiDetail.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetail.itemIdArg) { type = NavType.IntType })
        ) {
            HalamanDetail(
                onEdit = { navController.navigate("${DestinasiEdit.route}/$it") },
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            DestinasiEdit.routeWithArgs,
            arguments = listOf(navArgument(DestinasiEdit.itemIdArg) { type = NavType.IntType })
        ) {
            HalamanEdit(onBack = { navController.popBackStack() })
        }
    }

    // Auth guard: tanpa token kembali ke login, setelah login masuk ke katalog
    LaunchedEffect(token) {
        val current = navController.currentDestination?.route
        val onAuthScreen = current == DestinasiLogin.route || current == DestinasiRegister.route
        val target = when {
            token == null && !onAuthScreen -> DestinasiLogin.route
            token != null && onAuthScreen -> DestinasiHome.route
            else -> return@LaunchedEffect
        }
        navController.navigate(target) { popUpTo(0) { inclusive = true } }
    }
}