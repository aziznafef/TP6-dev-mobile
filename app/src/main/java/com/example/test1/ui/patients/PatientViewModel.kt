package com.example.test1.ui.patients

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory

import com.example.test1.PatientsApplication
import com.example.test1.data.local.Tri
import com.example.test1.data.local.UserPreferencesRepository
import com.example.test1.data.model.Patient
import com.example.test1.data.model.PatientRequest
import com.example.test1.data.repository.PatientRepository

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class PatientViewModel(
    private val repository: PatientRepository,
    private val prefs: UserPreferencesRepository
) : ViewModel() {

    // Messages ponctuels (Snackbar)
    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    // Filtre par statut (Tous / Actif / Inactif)
    private val _selectedStatut = MutableStateFlow<String?>(null)
    val selectedStatut: StateFlow<String?> = _selectedStatut.asStateFlow()

    // Vrai quand le dernier rafraîchissement a échoué faute de réseau
    private val horsLigne = MutableStateFlow(false)

    // Room + préférences + indicateur hors ligne + filtre : recalcul dès qu'une source change
    val uiState: StateFlow<PatientsUiState> = combine(
        repository.observePatients(),
        prefs.parametres,
        horsLigne,
        _selectedStatut
    ) { patients, p, hl, statut ->

        val filtres = if (statut == null) patients
        else patients.filter { it.statut == statut }

        val tries = when (p.tri) {
            Tri.NOM -> filtres.sortedBy { it.nom }
            Tri.AGE -> filtres.sortedBy { it.age ?: Int.MAX_VALUE } // âge inconnu en fin de liste
        }

        PatientsUiState.Success(
            patients = tries,
            horsLigne = hl,
            derniereSynchro = p.derniereSynchro
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5_000),
        PatientsUiState.Loading
    )

    init {
        rafraichir()
    }

    // Appelle l'API et met Room à jour. L'écran ne change pas : il observe Room.
    fun rafraichir() {
        viewModelScope.launch {
            try {
                repository.refresh()
                horsLigne.value = false
            } catch (e: IOException) {
                // Pas de réseau : on garde les données locales et on affiche le bandeau
                horsLigne.value = true
            } catch (e: HttpException) {
                // Le serveur répond mais refuse : on n'est pas hors ligne
                horsLigne.value = false
                _messages.emit("Erreur serveur ${e.code()}")
            }
        }
    }

    // Changer le filtre
    fun filterByStatut(statut: String?) {
        _selectedStatut.value = statut
    }

    // Ajouter un patient
    fun addPatient(request: PatientRequest) {
        viewModelScope.launch {
            repository.createPatient(request)
                .onSuccess { patient ->
                    _messages.emit("${patient.prenom} ${patient.nom} ajouté")
                }
                .onFailure { e ->
                    _messages.emit(e.message ?: "Ajout impossible")
                }
        }
    }

    // Modifier un patient (PUT)
    fun updatePatient(patient: Patient, request: PatientRequest) {
        viewModelScope.launch {
            repository.updatePatient(patient.id, request)
                .onSuccess { updated ->
                    _messages.emit("${updated.prenom} ${updated.nom} modifié")
                }
                .onFailure { e ->
                    _messages.emit(e.message ?: "Modification impossible")
                }
        }
    }

    // Supprimer un patient (DELETE)
    fun deletePatient(patient: Patient) {
        viewModelScope.launch {
            repository.deletePatient(patient.id)
                .onSuccess {
                    _messages.emit("${patient.prenom} ${patient.nom} supprimé")
                }
                .onFailure { e ->
                    _messages.emit(e.message ?: "Suppression impossible")
                }
        }
    }

    // Factory : construction du ViewModel
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[
                    ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY
                ] as PatientsApplication

                PatientViewModel(
                    app.container.patientRepository,
                    app.container.userPreferencesRepository
                )
            }
        }
    }
}
