package com.example.myapplication.data.repository

import com.example.myapplication.data.local.OcorrenciaDao
import com.example.myapplication.model.Ocorrencia
import kotlinx.coroutines.flow.Flow

class OcorrenciaRepository(private val ocorrenciaDao: OcorrenciaDao) {
    val allOcorrencias: Flow<List<Ocorrencia>> = ocorrenciaDao.getAllOcorrencias()

    suspend fun insert(ocorrencia: Ocorrencia) {
        ocorrenciaDao.insertOcorrencia(ocorrencia)
    }

    suspend fun delete(ocorrencia: Ocorrencia) {
        ocorrenciaDao.deleteOcorrencia(ocorrencia)
    }

    suspend fun getUnsynced(): List<Ocorrencia> {
        return ocorrenciaDao.getUnsyncedOcorrencias()
    }

    suspend fun markAsSynced(ocorrencia: Ocorrencia) {
        ocorrenciaDao.updateOcorrencia(ocorrencia.copy(synced = true))
    }
}
