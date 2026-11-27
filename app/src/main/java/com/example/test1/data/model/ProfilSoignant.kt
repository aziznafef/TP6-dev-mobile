package com.example.test1.data.model

import kotlinx.serialization.Serializable

// Profil du soignant connecté, stocké en un seul objet JSON (DataStore typé)
@Serializable
data class ProfilSoignant(
    val nom: String = "",
    val specialite: String = "",
    val numeroOrdre: String = ""
)
