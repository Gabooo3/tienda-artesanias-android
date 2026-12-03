package cl.tiendaartesanias.app.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "productos_cache")
data class ProductoCacheEntity(
    @PrimaryKey val id: Long,
    val nombre: String,
    val descripcion: String?,
    val materiales: String?,
    val precio: Double,
    val stock: Int,
    val categoriaId: Long,
    val categoriaNombre: String?,
    val imagenUrl: String?,
    val actualizadoEn: Long
)

@Entity(tableName = "favoritos")
data class FavoritoEntity(
    @PrimaryKey val productoId: Long,
    val nombre: String,
    val precio: Double,
    val imagenUrl: String?,
    val categoriaNombre: String?,
    val agregadoEn: Long,
    val pendienteSync: Boolean = false
)

@Entity(tableName = "carrito_local")
data class CarritoItemLocalEntity(
    @PrimaryKey val productoId: Long,
    val nombre: String,
    val precioUnitario: Double,
    val cantidad: Int,
    val imagenUrl: String?,
    val stockDisponible: Int,
    val actualizadoEn: Long,
    val pendienteSync: Boolean = false
)
