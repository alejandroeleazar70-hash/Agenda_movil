package com.example.agenda_movil.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.agenda_movil.sensors.SensorHuella
import com.example.agenda_movil.ui.theme.*
import androidx.fragment.app.FragmentActivity

@Composable
fun PantallaDesbloqueo(
    sensorHuella: SensorHuella,
    activity: FragmentActivity,
    onDesbloqueado: () -> Unit,
    onUsarContrasena: () -> Unit
) {
    var error by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        if (sensorHuella.estaDisponible()) {
            sensorHuella.autenticar(
                actividad = activity,
                onExito = onDesbloqueado,
                onError = { msg -> error = msg }
            )
        } else {
            onDesbloqueado()
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Negro),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = GrisMedio)
        ) {
            Column(
                modifier = Modifier.padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "🔒",
                    fontSize = 48.sp
                )
                Text(
                    text = "Agenda Móvil",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = RojoSangre
                )
                Text(
                    text = "Usa tu huella para desbloquear",
                    fontSize = 14.sp,
                    color = TextoSecundario
                )

                error?.let {
                    Text(text = it, color = RojoError, fontSize = 12.sp)
                }

                Button(
                    onClick = {
                        sensorHuella.autenticar(
                            actividad = activity,
                            onExito = onDesbloqueado,
                            onError = { msg -> error = msg }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = RojoSangre),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Usar huella", color = TextoClaro)
                }

                TextButton(onClick = onUsarContrasena) {
                    Text("Omitir", color = AzulBlumbago)
                }
            }
        }
    }
}