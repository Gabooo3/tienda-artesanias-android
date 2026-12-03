package cl.tiendaartesanias.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import cl.tiendaartesanias.app.core.ui.theme.TiendaArtesaniasTheme
import cl.tiendaartesanias.app.navigation.AppNavHost
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val container = (application as TiendaArtesaniasApp).container

        setContent {
            val scope = rememberCoroutineScope()   // <-- moved inside setContent
            val modoSimplificado by container.sessionDataStore.modoSimplificado
                .collectAsState(initial = false)

            TiendaArtesaniasTheme(modoSimplificado = modoSimplificado) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppNavHost()
                }
            }
        }
    }
}
