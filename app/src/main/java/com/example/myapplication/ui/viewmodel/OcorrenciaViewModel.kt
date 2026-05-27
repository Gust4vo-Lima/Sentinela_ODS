package com.example.myapplication.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.repository.OcorrenciaRepository
import com.example.myapplication.model.Ocorrencia
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class OcorrenciaViewModel(private val repository: OcorrenciaRepository) : ViewModel() {

    val allOcorrencias: StateFlow<List<Ocorrencia>> = repository.allOcorrencias
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun salvarOcorrencia(
        titulo: String,
        descricao: String,
        imagePath: String?,
        lat: Double,
        lon: Double
    ) {
        viewModelScope.launch {
            val novaOcorrencia = Ocorrencia(
                titulo = titulo,
                descricao = descricao,
                imagePath = imagePath,
                latitude = lat,
                longitude = lon
            )
            repository.insert(novaOcorrencia)
        }
    }

    fun deletarOcorrencia(ocorrencia: Ocorrencia) {
        viewModelScope.launch {
            repository.delete(ocorrencia)
        }
    }

    fun popularDadosMock(lat: Double, lon: Double) {
        viewModelScope.launch {
            for (i in 1..10) {
                val novaOcorrencia = Ocorrencia(
                    titulo = "Denúncia $i",
                    descricao = "Esta é uma denúncia gerada automaticamente para teste $i.",
                    imagePath = null,
                    latitude = lat + (Math.random() - 0.5) * 0.05,
                    longitude = lon + (Math.random() - 0.5) * 0.05
                )
                repository.insert(novaOcorrencia)
            }
        }
    }
}
