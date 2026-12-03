package cl.tiendaartesanias.app.core.di

import android.content.Context
import cl.tiendaartesanias.app.core.database.AppDatabase
import cl.tiendaartesanias.app.core.datastore.SessionDataStore
import cl.tiendaartesanias.app.core.network.ApiService
import cl.tiendaartesanias.app.core.network.AuthRepository
import cl.tiendaartesanias.app.core.network.CarritoRepository
import cl.tiendaartesanias.app.core.network.CatalogoRepository
import cl.tiendaartesanias.app.core.network.FavoritosRepository
import cl.tiendaartesanias.app.core.network.PedidosRepository
import cl.tiendaartesanias.app.core.network.RetrofitClient

class AppContainer(context: Context) {

    private val appContext = context.applicationContext

    val sessionDataStore: SessionDataStore by lazy { SessionDataStore(appContext) }
    val database: AppDatabase by lazy { AppDatabase.crear(appContext) }
    val api: ApiService by lazy { RetrofitClient.crear(sessionDataStore) }

    val authRepository: AuthRepository by lazy { AuthRepository(api, sessionDataStore) }
    val catalogoRepository: CatalogoRepository by lazy { CatalogoRepository(api, database.productoDao()) }
    val favoritosRepository: FavoritosRepository by lazy { FavoritosRepository(api, database.favoritoDao()) }
    val carritoRepository: CarritoRepository by lazy { CarritoRepository(api, database.carritoLocalDao()) }
    val pedidosRepository: PedidosRepository by lazy { PedidosRepository(api, database.pedidoDao()) }
}
