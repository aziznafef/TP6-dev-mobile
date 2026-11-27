package com.example.test1.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface PatientDao {

    // Pas de suspend : un Flow réémet la liste à chaque modification de la table
    @Query("SELECT * FROM patients")
    fun observerTous(): Flow<List<PatientEntity>>

    // Insère ou met à jour (selon la clé primaire)
    @Upsert
    suspend fun upsertTous(patients: List<PatientEntity>)

    @Query("DELETE FROM patients")
    suspend fun toutSupprimer()

    @Query("DELETE FROM patients WHERE id = :id")
    suspend fun supprimer(id: String)

    // @Transaction : les deux opérations réussissent ensemble ou échouent ensemble
    @Transaction
    suspend fun remplacerTout(patients: List<PatientEntity>) {
        toutSupprimer()
        upsertTous(patients)
    }
}
