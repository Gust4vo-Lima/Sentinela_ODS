package com.example.myapplication.data.local

import androidx.room.*
import com.example.myapplication.model.Ocorrencia
import kotlinx.coroutines.flow.Flow

@Dao
interface OcorrenciaDao {
    @Query("SELECT * FROM ocorrencias ORDER BY dataHora DESC")
    fun getAllOcorrencias(): Flow<List<Ocorrencia>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOcorrencia(ocorrencia: Ocorrencia)

    @Query("SELECT * FROM ocorrencias WHERE synced = 0")
    suspend fun getUnsyncedOcorrencias(): List<Ocorrencia>

    @Update
    suspend fun updateOcorrencia(ocorrencia: Ocorrencia)

    @Delete
    suspend fun deleteOcorrencia(ocorrencia: Ocorrencia)
}
