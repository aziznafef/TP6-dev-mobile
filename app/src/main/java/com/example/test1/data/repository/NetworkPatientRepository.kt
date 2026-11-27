package com.example.test1.data.repository

import com.example.test1.data.model.ApiError
import com.example.test1.data.model.Patient
import com.example.test1.data.model.PatientRequest
import com.example.test1.data.remote.PatientApi
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException

// Ancien PatientRepository (Ch.4) : appels réseau d'écriture qui renvoient Result.
// Son comportement est conservé à l'identique.
class NetworkPatientRepository(
    private val api: PatientApi,
    private val json: Json
) {

    // Ajouter un patient (POST)
    suspend fun createPatient(request: PatientRequest): Result<Patient> =
        safeCall {
            api.createPatient(request)
        }

    // Modifier un patient (PUT)
    suspend fun updatePatient(
        id: String,
        request: PatientRequest
    ): Result<Patient> =
        safeCall {
            api.updatePatient(id, request)
        }

    // Supprimer un patient (DELETE)
    suspend fun deletePatient(id: String): Result<Unit> =
        safeCall {
            val response = api.deletePatient(id)

            if (!response.isSuccessful) {
                throw HttpException(response)
            }
        }

    // Exécute un appel réseau et transforme toute erreur
    private suspend fun <T> safeCall(
        call: suspend () -> T
    ): Result<T> =
        try {
            Result.success(call())

        } catch (e: HttpException) {
            Result.failure(
                Exception(messageFrom(e))
            )

        } catch (e: IOException) {
            Result.failure(
                Exception(
                    "Serveur injoignable. Vérifiez l'adresse et le réseau."
                )
            )

        } catch (e: SerializationException) {
            Result.failure(
                Exception("Réponse inattendue du serveur.")
            )
        }

    // Lit le corps JSON de l'erreur renvoyé par notre API Node
    private fun messageFrom(e: HttpException): String {

        val body = e.response()?.errorBody()?.string()

        val apiError = body?.let {
            runCatching {
                json.decodeFromString(
                    ApiError.serializer(),
                    it
                )
            }.getOrNull()
        }

        return when {
            apiError == null ->
                "Erreur ${e.code()}"

            apiError.erreurs.isNotEmpty() ->
                apiError.erreurs.joinToString("\n")

            else ->
                apiError.message
        }
    }
}
