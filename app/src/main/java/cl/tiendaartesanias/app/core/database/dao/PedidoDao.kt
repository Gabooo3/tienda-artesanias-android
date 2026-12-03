package cl.tiendaartesanias.app.core.database.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import cl.tiendaartesanias.app.core.database.entity.PedidoConItems
import cl.tiendaartesanias.app.core.database.entity.PedidoEntity
import cl.tiendaartesanias.app.core.database.entity.PedidoItemEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface PedidoDao {

    @Transaction
    @Query("SELECT * FROM pedidos ORDER BY creadoEn DESC")
    fun observarTodos(): Flow<List<PedidoConItems>>

    @Transaction
    @Query("SELECT * FROM pedidos WHERE id = :id")
    fun observarPorId(id: Long): Flow<PedidoConItems?>

    @Upsert
    suspend fun upsertPedidos(pedidos: List<PedidoEntity>)

    @Upsert
    suspend fun upsertItems(items: List<PedidoItemEntity>)

    @Query("DELETE FROM pedido_items WHERE pedidoId = :pedidoId")
    suspend fun borrarItems(pedidoId: Long)

    @Query("DELETE FROM pedidos")
    suspend fun limpiar()
}
