
package com.example.gameradar

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.BottomNavigation
import androidx.compose.material.BottomNavigationItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.gameradar.ui.theme.GameRadarTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            GameRadarTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    ProgramaPrincipal()
                }
            }
        }
    }
}

@Composable
fun ProgramaPrincipal() {

    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                navController = navController,
                appItems = Destino.toList
            )
        }
    ) { padding ->

        Box(modifier = Modifier.padding(padding)) {
            AppNavigation(navController = navController)
        }
    }
}

@Composable
fun AppNavigation(navController: NavHostController) {

    NavHost(
        navController = navController,
        startDestination = Destino.Noticias.route
    ) {

        composable(Destino.Noticias.route) {
            Ecra01()
        }

        composable(Destino.Biblioteca.route) {
            Ecra02()
        }

        composable(Destino.Promocoes.route) {
            Ecra03()
        }

        composable(Destino.Definicoes.route) {
            Ecra04()
        }
    }
}

@Composable
fun BottomNavigationBar(
    navController: NavController,
    appItems: List<Destino>
) {

    BottomNavigation(
        backgroundColor = Color(0xFF20232A),
        contentColor = Color.White
    ) {

        val navBackStackEntry by
        navController.currentBackStackEntryAsState()

        val currentRoute = navBackStackEntry?.destination?.route

        appItems.forEach { item ->

            BottomNavigationItem(

                icon = {
                    Icon(
                        painter = painterResource(id = item.icon),
                        contentDescription = item.title,
                        tint = if (currentRoute == item.route) {
                            Color.White
                        } else {
                            Color.White.copy(alpha = 0.4f)
                        }
                    )
                },

                label = {
                    Text(
                        text = item.title,
                        fontSize = 12.sp,
                        color = if (currentRoute == item.route) {
                            Color.White
                        } else {
                            Color.White.copy(alpha = 0.4f)
                        }
                    )
                },

                selected = currentRoute == item.route,

                selectedContentColor = Color.White,

                unselectedContentColor = Color.White.copy(alpha = 0.4f),

                alwaysShowLabel = true,

                onClick = {
                    navController.navigate(item.route) {

                        popUpTo(
                            navController.graph.startDestinationRoute
                                ?: Destino.Noticias.route
                        ) {
                            saveState = true
                        }

                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}