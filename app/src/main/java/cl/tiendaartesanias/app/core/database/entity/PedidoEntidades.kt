package cl.tiendaartesanias.app.core.database.entity

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.Relation

@Entity(tableName = "pedidos")
data class PedidoEntity(
    @PrimaryKey val id: Long,
    val codigo: String,
    val estado: String,
    val subtotal: Double,
    val costoEnvio: Double,
    val total: Double,
    val nombreContacto: String,
    val telefonoContacto: String,
    val direccionEntrega: String,
    val creadoEn: String,
    val actualizadoEn: String
)

@Entity(
    tableName = "pedido_items",
    primaryKeys = ["pedidoId", "productoId"],
    foreignKeys = [
        ForeignKey(
            entity = PedidoEntity::class,
            parentColumns = ["id"],
            childColumns = ["pedidoId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("pedidoId")]
)
data class PedidoItemEntity(
    val pedidoId: Long,
    val productoId: Long,
    val nombre: String,
    val precioUnitario: Double,
    val cantidad: Int,
    val subtotal: Double
)

data class PedidoConItems(
    @Embedded val pedido: PedidoEntity,
    @Relation(parentColumn = "id", entityColumn = "pedidoId")
    val items: List<PedidoItemEntity>
)
