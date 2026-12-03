package cl.tiendaartesanias.app.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert
import cl.tiendaartesanias.app.core.database.entity.CarritoItemLocalEntity
import cl.tiendaartesanias.app.core.database.entity.FavoritoEntity
import cl.tiendaartesanias.app.core.database.entity.ProductoCacheEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductoDao {

    @Query("SELECT * FROM productos_cache ORDER BY nombre ASC")
    fun observarTodos(): Flow<List<ProductoCacheEntity>>

    @Query("SELECT * FROM productos_cache WHERE id = :id")
    fun observarPorId(id: Long): Flow<ProductoCacheEntity?>

    @Query("SELECT * FROM productos_cache WHERE categoriaId = :categoriaId ORDER BY nombre ASC")
    fun observarPorCategoria(categoriaId: Long): Flow<List<ProductoCacheEntity>>

    @Upsert
    suspend fun upsertTodos(productos: List<ProductoCacheEntity>)

    @Query("DELETE FROM productos_cache")
    suspend fun limpiar()
}

@Dao
interface FavoritoDao {

    @Query("SELECT * FROM favoritos ORDER BY agregadoEn DESC")
    fun observarTodos(): Flow<List<FavoritoEntity>>

    @Query("SELECT productoId FROM favoritos")
    fun observarIds(): Flow<List<Long>>

    @Query("SELECT EXISTS(SELECT 1 FROM favoritos WHERE productoId = :productoId)")
    suspend fun existe(productoId: Long): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(favorito: FavoritoEntity)

    @Delete
    suspend fun eliminar(favorito: FavoritoEntity)

    @Query("DELETE FROM favoritos WHERE productoId = :productoId")
    suspend fun eliminarPorId(productoId: Long)

    @Query("DELETE FROM favoritos")
    suspend fun limpiar()
}

@Dao
interface CarritoLocalDao {

    @Query("SELECT * FROM carrito_local ORDER BY actualizadoEn DESC")
    fun observarTodos(): Flow<List<CarritoItemLocalEntity>>

    @Query("SELECT * FROM carrito_local WHERE productoId = :productoId")
    suspend fun porProducto(productoId: Long): CarritoItemLocalEntity?

    @Upsert
    suspend fun upsert(item: CarritoItemLocalEntity)

    @Query("DELETE FROM carrito_local WHERE productoId = :productoId")
    suspend fun eliminarPorId(productoId: Long)

    @Query("DELETE FROM carrito_local")
    suspend fun limpiar()
}
