package com.rainai.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.rainai.app.model.Zona
import com.rainai.app.screens.*

sealed class PantallaNav(
    val ruta: String,
    val titulo: String,
    val icono: ImageVector
) {
    object Home : PantallaNav("home", "Inicio", Icons.Default.Home)
    object Perfil : PantallaNav("perfil", "Perfil", Icons.Default.Person)
}

@Composable
fun NavGraph() {
    val navController = rememberNavController()
    val pantallasConBarra = listOf("home", "perfil")
    val entrada by navController.currentBackStackEntryAsState()
    val rutaActual = entrada?.destination?.route

    Scaffold(
        bottomBar = {
            if (rutaActual in pantallasConBarra) {
                NavigationBar {
                    listOf(PantallaNav.Home, PantallaNav.Perfil).forEach { pantalla ->
                        NavigationBarItem(
                            icon = { Icon(pantalla.icono, contentDescription = pantalla.titulo) },
                            label = { Text(pantalla.titulo) },
                            selected = rutaActual == pantalla.ruta,
                            onClick = {
                                navController.navigate(pantalla.ruta) {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "login",
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("login") {
                LoginScreen(
                    onLoginSuccess = {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate("register")
                    }
                )
            }
            composable("register") {
                RegisterScreen(
                    onRegisterSuccess = {
                        navController.navigate("home") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    onNavigateToLogin = {
                        navController.popBackStack()
                    }
                )
            }
            composable("home") {
                HomeScreen(
                    navController = navController,
                    onCrearZona = { jardinId ->
                        navController.navigate("crear_zona/$jardinId")
                    }
                )
            }
            composable("perfil") {
                PerfilScreen(
                    onLogout = {
                        navController.navigate("login") {
                            popUpTo("home") { inclusive = true }
                        }
                    },
                    onCrearJardin = {
                        navController.navigate("crear_jardin")
                    }
                )
            }
            composable("crear_jardin") {
                CrearJardinScreen(
                    onBack = { navController.popBackStack() },
                    onJardinCreado = { navController.popBackStack() }
                )
            }
            composable(
                route = "horarios/{zonaId}/{zonaNombre}/{humedadActual}",
                arguments = listOf(
                    navArgument("zonaId") { type = NavType.StringType },
                    navArgument("zonaNombre") { type = NavType.StringType },
                    navArgument("humedadActual") { type = NavType.IntType }
                )
            ) { backStackEntry ->
                val zona = Zona(
                    id = backStackEntry.arguments?.getString("zonaId") ?: "",
                    nombre = backStackEntry.arguments?.getString("zonaNombre") ?: "",
                    humedadActual = backStackEntry.arguments?.getInt("humedadActual") ?: 0
                )
                HorariosScreen(
                    zona = zona,
                    onBack = { navController.popBackStack() }
                )
            }
            composable(
                route = "crear_zona/{jardinId}",
                arguments = listOf(
                    navArgument("jardinId") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                CrearZonaScreen(
                    jardinId = backStackEntry.arguments?.getString("jardinId") ?: "",
                    onBack = { navController.popBackStack() },
                    onZonaCreada = { navController.popBackStack() }
                )
            }
        }
    }
}