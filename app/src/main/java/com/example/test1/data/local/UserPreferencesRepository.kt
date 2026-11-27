package com.example.test1.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

class UserPreferencesRepository(private val dataStore: DataStore<Preferences>) {

    // Lecture : un Flow qui réémet à chaque modification
    val parametres: Flow<Parametres> = dataStore.data
        .catch { e ->
            // Fichier illisible : on repart de préférences vides, les autres erreurs remontent
            if (e is IOException) emit(emptyPreferences()) else throw e
        }
        .map { prefs ->
            Parametres(
                tri = runCatching { Tri.valueOf(prefs[Cles.TRI] ?: Tri.NOM.name) }
                    .getOrDefault(Tri.NOM),
                themeSombre = prefs[Cles.THEME_SOMBRE] ?: false,
                derniereSynchro = prefs[Cles.DERNIERE_SYNCHRO]
            )
        }

    // Écriture : edit { } est une fonction suspend, appelée depuis une coroutine
    suspend fun setTri(tri: Tri) {
        dataStore.edit { prefs -> prefs[Cles.TRI] = tri.name }
    }

    suspend fun setThemeSombre(actif: Boolean) {
        dataStore.edit { prefs -> prefs[Cles.THEME_SOMBRE] = actif }
    }

    suspend fun setDerniereSynchro(millis: Long) {
        dataStore.edit { prefs -> prefs[Cles.DERNIERE_SYNCHRO] = millis }
    }
}
