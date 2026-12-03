package cl.tiendaartesanias.app.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import cl.tiendaartesanias.app.core.database.dao.CarritoLocalDao
import cl.tiendaartesanias.app.core.database.dao.FavoritoDao
import cl.tiendaartesanias.app.core.database.dao.PedidoDao
import cl.tiendaartesanias.app.core.database.dao.ProductoDao
import cl.tiendaartesanias.app.core.database.entity.CarritoItemLocalEntity
import cl.tiendaartesanias.app.core.database.entity.FavoritoEntity
import cl.tiendaartesanias.app.core.database.entity.PedidoEntity
import cl.tiendaartesanias.app.core.database.entity.PedidoItemEntity
import cl.tiendaartesanias.app.core.database.entity.ProductoCacheEntity

@Database(
    entities = [
        ProductoCacheEntity::class,
        FavoritoEntity::class,
        CarritoItemLocalEntity::class,
        PedidoEntity::class,
        PedidoItemEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun productoDao(): ProductoDao
    abstract fun favoritoDao(): FavoritoDao
    abstract fun carritoLocalDao(): CarritoLocalDao
    abstract fun pedidoDao(): PedidoDao

    companion object {
        fun crear(context: Context): AppDatabase =
            Room.databaseBuilder(context, AppDatabase::class.java, "tienda_artesanias.db")
                .fallbackToDestructiveMigration()
                .build()
    }
}
