package com.example.agenda_movil

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.agenda_movil.sensors.SensorGiroscopio
import com.example.agenda_movil.sensors.SensorHuella
import com.example.agenda_movil.sensors.SensorLuz
import com.example.agenda_movil.ui.ConfiguracionScreen
import com.example.agenda_movil.ui.auth.AuthViewModel
import com.example.agenda_movil.ui.auth.LoginScreen
import com.example.agenda_movil.ui.auth.PantallaDesbloqueo
import com.example.agenda_movil.ui.tasks.TareasCategoriasScreen
import com.example.agenda_movil.ui.theme.AgendaMovilTheme

class MainActivity : FragmentActivity() {

    private lateinit var sensorLuz: SensorLuz
    private lateinit var sensorGiroscopio: SensorGiroscopio
    lateinit var sensorHuella: SensorHuella

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(
                    this,
                    android.Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                ActivityCompat.requestPermissions(
                    this,
                    arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                    1001
                )
            }
        }

        sensorLuz = SensorLuz(this)
        sensorGiroscopio = SensorGiroscopio(this)
        sensorHuella = SensorHuella(this)

        sensorLuz.iniciar()
        sensorGiroscopio.iniciar()

        setContent {
            val esModoOscuroSensor by sensorLuz.esModoOscuro.collectAsState()
            val agitado by sensorGiroscopio.agitado.collectAsState()

            var modoManual by remember { mutableStateOf<Boolean?>(true) }
            val esModoOscuro = modoManual ?: esModoOscuroSensor

            AgendaMovilTheme(darkTheme = esModoOscuro) {
                AppNavegacion(
                    activity = this,
                    sensorHuella = sensorHuella,
                    agitado = agitado,
                    esModoOscuro = esModoOscuro,
                    onCambiarModo = { oscuro -> modoManual = oscuro },
                    onModoAutomatico = {
                        modoManual = null
                        sensorLuz.activarModoAutomatico()
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        sensorLuz.iniciar()
        sensorGiroscopio.iniciar()
    }

    override fun onPause() {
        super.onPause()
        sensorLuz.detener()
        sensorGiroscopio.detener()
    }
}

@Composable
fun AppNavegacion(
    activity: MainActivity,
    sensorHuella: SensorHuella,
    agitado: Boolean,
    esModoOscuro: Boolean,
    onCambiarModo: (Boolean) -> Unit,
    onModoAutomatico: () -> Unit
) {
    val authViewModel: AuthViewModel = viewModel()
    val usuario by authViewModel.usuario.collectAsState()
    val usuarioPerfil by authViewModel.usuarioPerfil.collectAsState()
    var autenticado by remember { mutableStateOf(false) }
    var mostrarConfiguracion by remember { mutableStateOf(false) }

    LaunchedEffect(usuario) {
        if (usuario == null) {
            autenticado = false
            mostrarConfiguracion = false
        }
    }

    when {
        usuario == null -> {
            LoginScreen(onLoginExitoso = {})
        }
        !autenticado -> {
            PantallaDesbloqueo(
                sensorHuella = sensorHuella,
                activity = activity,
                onDesbloqueado = { autenticado = true },
                onUsarContrasena = { autenticado = true }
            )
        }
        mostrarConfiguracion -> {
            ConfiguracionScreen(
                usuario = usuarioPerfil,
                esModoOscuro = esModoOscuro,
                onCambiarModo = onCambiarModo,
                onModoAutomatico = onModoAutomatico,
                onCerrarSesion = { authViewModel.cerrarSesion() },
                onRegresar = { mostrarConfiguracion = false },
                onActualizarNombre = { nombre -> authViewModel.actualizarNombre(nombre) }
            )
        }
        else -> {
            TareasCategoriasScreen(
                onCerrarSesion = { authViewModel.cerrarSesion() },
                agitado = agitado,
                esModoOscuro = esModoOscuro,
                onCambiarModo = onCambiarModo,
                onModoAutomatico = onModoAutomatico,
                onConfiguracion = { mostrarConfiguracion = true }
            )
        }
    }
}