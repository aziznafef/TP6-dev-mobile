package com.example.test1.ui.parametres

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.test1.PatientsApplication
import com.example.test1.data.local.Parametres
import com.example.test1.data.local.ProfilRepository
import com.example.test1.data.local.Tri
import com.example.test1.data.local.UserPreferencesRepository
import com.example.test1.data.model.ProfilSoignant
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ParametresViewModel(
    private val prefs: UserPreferencesRepository,
    private val profilRepo: ProfilRepository
) : ViewModel() {

    val parametres: StateFlow<Parametres> = prefs.parametres.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = Parametres()
    )

    val profil: StateFlow<ProfilSoignant> = profilRepo.profil.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ProfilSoignant()
    )

    fun choisirTri(tri: Tri) {
        viewModelScope.launch { prefs.setTri(tri) }
    }

    fun basculerTheme(actif: Boolean) {
        viewModelScope.launch { prefs.setThemeSombre(actif) }
    }

    fun changerSpecialite(specialite: String) {
        viewModelScope.launch { profilRepo.changerSpecialite(specialite) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[
                    ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY
                ] as PatientsApplication

                ParametresViewModel(
                    app.container.userPreferencesRepository,
                    app.container.profilRepository
                )
            }
        }
    }
}
