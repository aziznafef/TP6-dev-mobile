package com.example.test1.ui.patients

import com.example.test1.data.model.Patient

// Les états possibles de l'écran Patients
sealed interface PatientsUiState {
    data object Loading : PatientsUiState

    // horsLigne : affiche le bandeau orange ; derniereSynchro : date affichée dans le bandeau
    data class Success(
        val patients: List<Patient>,
        val horsLigne: Boolean = false,
        val derniereSynchro: Long? = null
    ) : PatientsUiState

    data class Error(
        val message: String
    ) : PatientsUiState
}
