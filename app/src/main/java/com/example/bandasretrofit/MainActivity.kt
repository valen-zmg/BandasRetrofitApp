package com.example.bandasretrofit

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.bandasretrofit.components.AppTopBar
import com.example.bandasretrofit.ui.screens.ArtistasScreen
import com.example.bandasretrofit.ui.screens.BandasScreen
import com.example.bandasretrofit.ui.theme.BandasRetrofitTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApp()
        }
    }
}

@Composable
fun MyApp() {

    val navController = rememberNavController()
    var isDarkTheme by rememberSaveable { mutableStateOf(false) }

    BandasRetrofitTheme(darkTheme = isDarkTheme) {

        Scaffold(
            topBar = {
                AppTopBar(
                    navController = navController,
                    isDarkTheme = isDarkTheme,
                    onToggleTheme = { isDarkTheme = !isDarkTheme }
                )
            }
        ) { padding ->
            NavHost(
                navController = navController,
                startDestination = "bandas",
                modifier = Modifier.padding(padding)
            ) {
                composable("bandas") {
                    BandasScreen()
                }

                composable("artistas") {
                    ArtistasScreen()
                }
            }
        }
    }
}
