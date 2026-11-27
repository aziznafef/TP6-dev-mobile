package com.example.test1.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore

// Une seule instance Preferences DataStore, déclarée au niveau top-level.
// Ne jamais la redéclarer ailleurs : deux instances sur le même fichier font planter l'appli.
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(
    name = "user_preferences"
)

// Ordre de tri des patients
enum class Tri { NOM, AGE }

// Clés typées des préférences
object Cles {
    val TRI = stringPreferencesKey("tri")
    val THEME_SOMBRE = booleanPreferencesKey("theme_sombre")
    val DERNIERE_SYNCHRO = longPreferencesKey("derniere_synchro")
}

// Modèle lu par l'écran Paramètres et par la liste des patients
data class Parametres(
    val tri: Tri = Tri.NOM,
    val themeSombre: Boolean = false,
    val derniereSynchro: Long? = null
)
