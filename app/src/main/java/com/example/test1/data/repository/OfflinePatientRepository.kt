package com.example.test1.data.repository

import com.example.test1.data.local.PatientDao
import com.example.test1.data.local.UserPreferencesRepository
import com.example.test1.data.local.toEntity
import com.example.test1.data.local.toPatient
import com.example.test1.data.model.Patient
import com.example.test1.data.model.PatientRequest
import com.example.test1.data.remote.PatientApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// Offline first : l'écran lit Room. L'API ne sert qu'à mettre Room à jour.
class OfflinePatientRepository(
    private val api: PatientApi,
    private val dao: PatientDao,
    private val network: NetworkPatientRepository,
    private val prefs: UserPreferencesRepository
) : PatientRepository {

    // Lecture : toujours Room
    override fun observePatients(): Flow<List<Patient>> =
        dao.observerTous().map { liste -> liste.map { it.toPatient() } }

    // Écriture : API -> Room, puis date de synchro dans DataStore
    override suspend fun refresh() {
        // Si l'appel échoue, une exception remonte AVANT le remplacement :
        // les données locales restent intactes.
        val distants = api.getPatients()

        dao.remplacerTout(distants.map { it.toEntity() })
        prefs.setDerniereSynchro(System.currentTimeMillis())
    }

    // Les écritures passent par l'API, puis Room est mise à jour si l'API a réussi
    override suspend fun createPatient(request: PatientRequest): Result<Patient> =
        network.createPatient(request).onSuccess { patient ->
            dao.upsertTous(listOf(patient.toEntity()))
        }

    override suspend fun updatePatient(
        id: String,
        request: PatientRequest
    ): Result<Patient> =
        network.updatePatient(id, request).onSuccess { patient ->
            dao.upsertTous(listOf(patient.toEntity()))
        }

    override suspend fun deletePatient(id: String): Result<Unit> =
        network.deletePatient(id).onSuccess {
            dao.supprimer(id)
        }
}
