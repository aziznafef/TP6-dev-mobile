package com.example.test1.data.local

import android.content.Context
import androidx.datastore.core.CorruptionException
import androidx.datastore.core.DataStore
import androidx.datastore.core.Serializer
import androidx.datastore.dataStore
import com.example.test1.data.model.ProfilSoignant
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import java.io.InputStream
import java.io.OutputStream

// Explique à DataStore comment transformer le profil en octets (JSON) et inversement
object ProfilSerializer : Serializer<ProfilSoignant> {

    override val defaultValue = ProfilSoignant()

    override suspend fun readFrom(input: InputStream): ProfilSoignant =
        try {
            Json.decodeFromString(
                ProfilSoignant.serializer(),
                input.readBytes().decodeToString()
            )
        } catch (e: SerializationException) {
            throw CorruptionException("Profil illisible", e)
        }

    override suspend fun writeTo(t: ProfilSoignant, output: OutputStream) {
        output.write(
            Json.encodeToString(ProfilSoignant.serializer(), t).encodeToByteArray()
        )
    }
}

// Déclaré une seule fois, au niveau top-level
val Context.profilDataStore: DataStore<ProfilSoignant> by dataStore(
    fileName = "profil.json",
    serializer = ProfilSerializer
)
