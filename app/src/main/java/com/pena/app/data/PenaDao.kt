package com.pena.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PenaDao {

    @Query("SELECT * FROM itens_pena WHERE status = 'PENDENTE' AND dataAgendada <= :limiteData ORDER BY id DESC")
    fun listarParaHoje(limiteData: Long): Flow<List<ItemPena>>

    @Query("SELECT * FROM itens_pena WHERE status = 'CONCLUIDO' ORDER BY concluidoEm DESC LIMIT 50")
    fun listarConcluidos(): Flow<List<ItemPena>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserir(item: ItemPena): Long

    @Update
    suspend fun atualizar(item: ItemPena)

    @Delete
    suspend fun deletar(item: ItemPena)

    @Query("UPDATE itens_pena SET status = 'CONCLUIDO', concluidoEm = :timestamp WHERE id = :id")
    suspend fun marcarConcluido(id: Long, timestamp: Long = System.currentTimeMillis())

    @Query("UPDATE itens_pena SET dataAgendada = :novaData, adiamentosCount = adiamentosCount + 1 WHERE id = :id")
    suspend fun adiar(id: Long, novaData: Long)

    @Query("UPDATE itens_pena SET dataAgendada = :novaData, recorrenteDiario = :recorrente WHERE id = :id")
    suspend fun reagendar(id: Long, novaData: Long, recorrente: Boolean)
}
