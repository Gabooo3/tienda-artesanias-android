package cl.tiendaartesanias.app.feature.splash

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import cl.tiendaartesanias.app.core.di.rememberAppContainer
import cl.tiendaartesanias.app.core.ui.components.ErrorVista

@Composable
fun SplashScreen(
    onIrAHome: () -> Unit,
    onIrALogin: () -> Unit
) {
    val container = rememberAppContainer()
    val viewModel: SplashViewModel = viewModel(
        factory = viewModelFactory {
            initializer { SplashViewModel(container.api, container.authRepository) }
        }
    )
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    LaunchedEffect(estado) {
        when (estado) {
            EstadoSplash.IrAHome -> onIrAHome()
            EstadoSplash.IrALogin -> onIrALogin()
            else -> Unit
        }
    }

    val actual = estado
    if (actual is EstadoSplash.SinServidor) {
        ErrorVista(mensaje = actual.mensaje, onReintentar = viewModel::verificar)
    } else {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Ale y Leo",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary
            )
            Text(text = "Artesanías únicas", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(24.dp))
            CircularProgressIndicator()
        }
    }
}
