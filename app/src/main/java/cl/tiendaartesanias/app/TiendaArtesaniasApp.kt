package cl.tiendaartesanias.app

import android.app.Application
import cl.tiendaartesanias.app.core.di.AppContainer

class TiendaArtesaniasApp : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
