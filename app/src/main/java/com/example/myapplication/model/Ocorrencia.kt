package com.example.myapplication.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "ocorrencias")
data class Ocorrencia(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val titulo: String,
    val descricao: String,
    val imagePath: String?,
    val latitude: Double,
    val longitude: Double,
    val dataHora: Long = System.currentTimeMillis(),
    val synced: Boolean = false
)
