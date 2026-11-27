package com.example.test1.data.repository

import com.example.test1.data.model.Patient
import com.example.test1.data.model.PatientRequest
import kotlinx.coroutines.flow.Flow

// Contrat du repository : la lecture vient toujours de Room (source unique de vérité)
interface PatientRepository {

    // Lecture : toujours Room, même hors ligne
    fun observePatients(): Flow<List<Patient>>

    // Écriture : appelle l'API et remplace le contenu de Room.
    // Lève IOException ou HttpException en cas d'échec (les données locales sont conservées).
    suspend fun refresh()

    suspend fun createPatient(request: PatientRequest): Result<Patient>

    suspend fun updatePatient(id: String, request: PatientRequest): Result<Patient>

    suspend fun deletePatient(id: String): Result<Unit>
}
