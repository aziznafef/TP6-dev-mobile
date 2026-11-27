package com.example.test1.data.local

import com.example.test1.data.model.Patient

// Patient.id est un String non nul dans ce projet : pas de cas « id null » à gérer.
fun Patient.toEntity(): PatientEntity =
    PatientEntity(
        id = id,
        nom = nom,
        prenom = prenom,
        age = age,
        telephone = telephone,
        medecin = medecin,
        statut = statut
    )

fun PatientEntity.toPatient(): Patient =
    Patient(
        id = id,
        nom = nom,
        prenom = prenom,
        age = age,
        telephone = telephone,
        medecin = medecin,
        statut = statut
    )
