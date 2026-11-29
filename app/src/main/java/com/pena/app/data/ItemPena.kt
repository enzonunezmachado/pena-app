package com.pena.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class StatusItem {
    PENDENTE,
    CONCLUIDO
}

@Entity(tableName = "itens_pena")
data class ItemPena(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val conteudo: String,
    val criadoEm: Long = System.currentTimeMillis(),
    val dataAgendada: Long = System.currentTimeMillis(), // Dia da virada (millis) em que aparece
    val concluidoEm: Long? = null,
    val recorrenteDiario: Boolean = false,
    val adiamentosCount: Int = 0,
    val status: StatusItem = StatusItem.PENDENTE
)
