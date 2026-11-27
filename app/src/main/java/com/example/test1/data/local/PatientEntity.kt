package com.example.test1.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Une ligne = un patient. Les champs sont ceux du modèle Patient,
// pour que l'écran affiche exactement les mêmes informations hors ligne.
@Entity(tableName = "patients")
data class PatientEntity(
    @PrimaryKey val id: String, // l'_id MongoDB
    val nom: String,
    val prenom: String,
    val age: Int? = null,
    val telephone: String? = null,
    val medecin: String? = null,
    val statut: String = "Actif"
)
