package com.example.test1.di

import android.content.Context
import androidx.room.Room
import com.example.test1.data.local.AppDatabase
import com.example.test1.data.local.ProfilRepository
import com.example.test1.data.local.UserPreferencesRepository
import com.example.test1.data.local.dataStore
import com.example.test1.data.local.profilDataStore
import com.example.test1.data.remote.ConsultationApi
import com.example.test1.data.remote.PatientApi
import com.example.test1.data.repository.ConsultationRepository
import com.example.test1.data.repository.NetworkPatientRepository
import com.example.test1.data.repository.OfflinePatientRepository
import com.example.test1.data.repository.PatientRepository
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

private const val BASE_URL = "http://10.0.2.2:5000/api/"

class AppContainer(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(
            HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            }
        )
        .connectTimeout(10, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(
            json.asConverterFactory(
                "application/json".toMediaType()
            )
        )
        .build()

    private val patientApi =
        retrofit.create(PatientApi::class.java)

    private val consultationApi =
        retrofit.create(ConsultationApi::class.java)

    // Base Room : créée une seule fois
    private val database: AppDatabase by lazy {
        Room.databaseBuilder(context, AppDatabase::class.java, "patients.db")
            .build()
    }

    // Préférences (Partie 2) et profil typé (Partie 3)
    val userPreferencesRepository by lazy {
        UserPreferencesRepository(context.dataStore)
    }

    val profilRepository by lazy {
        ProfilRepository(context.profilDataStore)
    }

    // Ch.4 : appels d'écriture réseau, inchangés
    private val networkPatientRepository by lazy {
        NetworkPatientRepository(patientApi, json)
    }

    // Partie 5 : offline first. Une seule ligne change par rapport au Ch.4 : c'est l'intérêt de la DI.
    val patientRepository: PatientRepository by lazy {
        OfflinePatientRepository(
            api = patientApi,
            dao = database.patientDao(),
            network = networkPatientRepository,
            prefs = userPreferencesRepository
        )
    }

    val consultationRepository =
        ConsultationRepository(consultationApi, json)
}
