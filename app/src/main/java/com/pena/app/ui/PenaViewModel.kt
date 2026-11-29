package com.pena.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.pena.app.data.ItemPena
import com.pena.app.data.PenaDatabase
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class PenaViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = PenaDatabase.getDatabase(application).penaDao()

    // Fim do dia atual em milissegundos (23:59:59.999)
    private val fimDoDiaHoje: Long
        get() {
            val cal = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
                set(Calendar.MILLISECOND, 999)
            }
            return cal.timeInMillis
        }

    val itensParaHoje: StateFlow<List<ItemPena>> = dao.listarParaHoje(fimDoDiaHoje)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val itensConcluidos: StateFlow<List<ItemPena>> = dao.listarConcluidos()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun salvarItem(conteudo: String) {
        val limpo = conteudo.trim()
        if (limpo.isBlank()) return

        viewModelScope.launch {
            dao.inserir(ItemPena(conteudo = limpo))
        }
    }

    fun concluir(item: ItemPena) {
        viewModelScope.launch {
            dao.marcarConcluido(item.id)
            if (item.recorrenteDiario) {
                // Se for repetição diária, já agenda nova ocorrência para o dia seguinte
                val amanha = Calendar.getInstance().apply {
                    add(Calendar.DAY_OF_YEAR, 1)
                    set(Calendar.HOUR_OF_DAY, 8)
                    set(Calendar.MINUTE, 0)
                }.timeInMillis
                dao.inserir(
                    ItemPena(
                        conteudo = item.conteudo,
                        dataAgendada = amanha,
                        recorrenteDiario = true
                    )
                )
            }
        }
    }

    fun adiarParaAmanha(item: ItemPena) {
        viewModelScope.launch {
            val amanha = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, 1)
                set(Calendar.HOUR_OF_DAY, 8)
                set(Calendar.MINUTE, 0)
            }.timeInMillis
            dao.adiar(item.id, amanha)
        }
    }

    fun reagendar(item: ItemPena, novaData: Long, recorrente: Boolean) {
        viewModelScope.launch {
            dao.reagendar(item.id, novaData, recorrente)
        }
    }

    fun deletar(item: ItemPena) {
        viewModelScope.launch {
            dao.deletar(item)
        }
    }
}
