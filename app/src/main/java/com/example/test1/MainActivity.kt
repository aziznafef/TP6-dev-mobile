package com.example.test1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.compose.collectAsStateWithLifecycle

import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

import com.example.test1.data.local.Parametres
import com.example.test1.ui.parametres.ParametresScreen
import com.example.test1.ui.patients.PatientsScreen
import com.example.test1.ui.patients.ConsultationsScreen
import com.example.test1.ui.theme.Test1Theme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        val app = application as PatientsApplication

        setContent {

            // Le thème sombre est lu depuis DataStore : le Switch agit sur toute l'appli
            val parametres by app.container.userPreferencesRepository.parametres
                .collectAsStateWithLifecycle(initialValue = Parametres())

            Test1Theme(darkTheme = parametres.themeSombre) {

                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = "patients"
                ) {

                    // Écran des patients
                    composable("patients") {

                        PatientsScreen(
                            onConsultations = { patientId, patientName ->

                                navController.navigate(
                                    "consultations/$patientId/${android.net.Uri.encode(patientName)}"
                                )
                            },
                            onParametres = {
                                navController.navigate("parametres")
                            }
                        )
                    }

                    // Écran des paramètres
                    composable("parametres") {

                        ParametresScreen(
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }

                    // Écran des consultations
                    composable(
                        route = "consultations/{patientId}/{patientName}",
                        arguments = listOf(
                            navArgument("patientId") {
                                type = NavType.StringType
                            },
                            navArgument("patientName") {
                                type = NavType.StringType
                            }
                        )
                    ) { backStackEntry ->

                        val patientId =
                            backStackEntry.arguments?.getString("patientId") ?: ""

                        val patientName =
                            backStackEntry.arguments?.getString("patientName") ?: ""

                        ConsultationsScreen(
                            patientId = patientId,
                            patientName = patientName,
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}
