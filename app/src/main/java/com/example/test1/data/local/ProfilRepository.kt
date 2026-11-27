package com.example.test1.data.local

import androidx.datastore.core.DataStore
import com.example.test1.data.model.ProfilSoignant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import java.io.IOException

class ProfilRepository(private val dataStore: DataStore<ProfilSoignant>) {

    val profil: Flow<ProfilSoignant> = dataStore.data
        .catch { e ->
            if (e is IOException) emit(ProfilSoignant()) else throw e
        }

    // updateData reçoit l'objet actuel et renvoie une copie modifiée
    suspend fun changerSpecialite(s: String) {
        dataStore.updateData { it.copy(specialite = s) }
    }
}
