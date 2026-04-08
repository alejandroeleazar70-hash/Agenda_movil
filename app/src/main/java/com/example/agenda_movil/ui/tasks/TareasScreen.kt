package com.example.agenda_movil.ui.tasks

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.agenda_movil.data.model.Tarea
import com.example.agenda_movil.ui.theme.*
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TareasScreen(
    onCerrarSesion: () -> Unit,
    agitado: Boolean = false,
    esModoOscuro: Boolean = true,
    onCambiarModo: (Boolean) -> Unit = {},
    onModoAutomatico: () -> Unit = {},
    onConfiguracion: () -> Unit = {},
    viewModel: TareasViewModel = viewModel()
) {
    val tareas by viewModel.tareas.collectAsState()
    val cargando by viewModel.cargando.collectAsState()
    var mostrarDialogo by remember { mutableStateOf(false) }
    var tareaEditando by remember { mutableStateOf<Tarea?>(null) }

    LaunchedEffect(agitado) {
        if (agitado) {
            mostrarDialogo = true
            tareaEditando = null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Mis Tareas",
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                ),
                actions = {
                    IconButton(onClick = onConfiguracion) {
                        Icon(
                            Icons.Default.Settings,
                            contentDescription = "Configuración",
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { tareaEditando = null; mostrarDialogo = true },
                containerColor = MaterialTheme.colorScheme.primary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Agregar tarea", tint = Blanco)
            }
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (cargando) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
        } else if (tareas.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        "No tienes tareas aún",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                        fontSize = 16.sp
                    )
                    Text(
                        "Toca + o agita el teléfono",
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 16.dp)
            ) {
                items(tareas) { tarea ->
                    TareaCard(
                        tarea = tarea,
                        onCompletar = { viewModel.marcarCompletada(tarea.id, !tarea.completada) },
                        onEditar = { tareaEditando = tarea; mostrarDialogo = true },
                        onEliminar = { viewModel.eliminarTarea(tarea.id) }
                    )
                }
            }
        }
    }

    if (mostrarDialogo) {
        DialogoTarea(
            tarea = tareaEditando,
            onConfirmar = { titulo, descripcion, fecha ->
                if (tareaEditando != null) {
                    viewModel.actualizarTarea(
                        tareaEditando!!.copy(
                            titulo = titulo,
                            descripcion = descripcion,
                            fechaVencimiento = fecha
                        )
                    )
                } else {
                    viewModel.agregarTarea(titulo, descripcion, fecha)
                }
                mostrarDialogo = false
            },
            onCancelar = { mostrarDialogo = false }
        )
    }
}

@Composable
fun TareaCard(
    tarea: Tarea,
    onCompletar: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (tarea.completada)
                MaterialTheme.colorScheme.surfaceVariant
            else
                MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = tarea.completada,
                onCheckedChange = { onCompletar() },
                colors = CheckboxDefaults.colors(
                    checkedColor = Verde,
                    uncheckedColor = MaterialTheme.colorScheme.secondary
                )
            )
            Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                Text(
                    text = tarea.titulo,
                    color = if (tarea.completada)
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    else
                        MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                if (tarea.descripcion.isNotEmpty()) {
                    Text(
                        text = tarea.descripcion,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        fontSize = 13.sp
                    )
                }
                tarea.fechaVencimiento?.let { fecha ->
                    Text(
                        text = "⏰ ${formato.format(fecha.toDate())}",
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 12.sp
                    )
                }
            }
            IconButton(onClick = onEditar) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "Editar",
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
            IconButton(onClick = onEliminar) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Eliminar",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

fun mostrarSelectorFechaHora(
    context: Context,
    fechaActual: Calendar?,
    onFechaSeleccionada: (Timestamp) -> Unit
) {
    val calendario = fechaActual ?: Calendar.getInstance()

    DatePickerDialog(
        context,
        { _, anio, mes, dia ->
            TimePickerDialog(
                context,
                { _, hora, minuto ->
                    val cal = Calendar.getInstance()
                    cal.set(anio, mes, dia, hora, minuto, 0)
                    onFechaSeleccionada(Timestamp(cal.time))
                },
                calendario.get(Calendar.HOUR_OF_DAY),
                calendario.get(Calendar.MINUTE),
                true
            ).show()
        },
        calendario.get(Calendar.YEAR),
        calendario.get(Calendar.MONTH),
        calendario.get(Calendar.DAY_OF_MONTH)
    ).show()
}

fun iniciarReconocimientoVoz(
    context: Context,
    onResultado: (String) -> Unit,
    onError: (String) -> Unit
) {
    if (!SpeechRecognizer.isRecognitionAvailable(context)) {
        onError("Reconocimiento de voz no disponible")
        return
    }

    val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
    val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
        putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
        putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
        putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
    }

    recognizer.setRecognitionListener(object : RecognitionListener {
        override fun onResults(results: Bundle?) {
            val texto = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull() ?: ""
            onResultado(texto)
            recognizer.destroy()
        }
        override fun onError(error: Int) {
            val mensaje = when (error) {
                SpeechRecognizer.ERROR_NO_MATCH -> "No se entendió, intenta de nuevo"
                SpeechRecognizer.ERROR_NETWORK -> "Error de red"
                SpeechRecognizer.ERROR_AUDIO -> "Error de audio"
                SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> "Sin permiso de micrófono"
                else -> "Error al reconocer voz ($error)"
            }
            onError(mensaje)
            recognizer.destroy()
        }
        override fun onReadyForSpeech(params: Bundle?) {}
        override fun onBeginningOfSpeech() {}
        override fun onRmsChanged(rmsdB: Float) {}
        override fun onBufferReceived(buffer: ByteArray?) {}
        override fun onEndOfSpeech() {}
        override fun onPartialResults(partialResults: Bundle?) {}
        override fun onEvent(eventType: Int, params: Bundle?) {}
    })

    recognizer.startListening(intent)
}

@Composable
fun DialogoTarea(
    tarea: Tarea?,
    onConfirmar: (String, String, Timestamp?) -> Unit,
    onCancelar: () -> Unit
) {
    val contexto = LocalContext.current
    var titulo by remember { mutableStateOf(tarea?.titulo ?: "") }
    var descripcion by remember { mutableStateOf(tarea?.descripcion ?: "") }
    var fechaVencimiento by remember { mutableStateOf(tarea?.fechaVencimiento) }
    var campoActivo by remember { mutableStateOf("titulo") }
    var escuchando by remember { mutableStateOf(false) }
    val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    val lanzadorPermiso = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) {
            escuchando = true
            iniciarReconocimientoVoz(
                context = contexto,
                onResultado = { texto ->
                    if (campoActivo == "titulo") titulo = texto
                    else descripcion = texto
                    escuchando = false
                },
                onError = { error ->
                    Toast.makeText(contexto, error, Toast.LENGTH_SHORT).show()
                    escuchando = false
                }
            )
        } else {
            Toast.makeText(contexto, "Permiso de micrófono denegado", Toast.LENGTH_SHORT).show()
        }
    }

    fun iniciarVoz(campo: String) {
        campoActivo = campo
        val permiso = android.Manifest.permission.RECORD_AUDIO
        if (ContextCompat.checkSelfPermission(contexto, permiso) == PackageManager.PERMISSION_GRANTED) {
            escuchando = true
            iniciarReconocimientoVoz(
                context = contexto,
                onResultado = { texto ->
                    if (campo == "titulo") titulo = texto
                    else descripcion = texto
                    escuchando = false
                },
                onError = { error ->
                    Toast.makeText(contexto, error, Toast.LENGTH_SHORT).show()
                    escuchando = false
                }
            )
        } else {
            lanzadorPermiso.launch(permiso)
        }
    }

    AlertDialog(
        onDismissRequest = onCancelar,
        containerColor = Negro,
        title = {
            Text(
                text = if (tarea != null) "Editar tarea" else "Nueva tarea",
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (escuchando) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            color = MaterialTheme.colorScheme.primary,
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Escuchando...",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 13.sp
                        )
                    }
                }

                OutlinedTextField(
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = {
                        Text(
                            "Título",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.secondary,
                        focusedTextColor = TextoClaro,
                        unfocusedTextColor = TextoClaro
                    ),
                    trailingIcon = {
                        IconButton(onClick = { iniciarVoz("titulo") }) {
                            Icon(
                                Icons.Default.Call,
                                contentDescription = "Micrófono",
                                tint = if (escuchando && campoActivo == "titulo")
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                )

                OutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = {
                        Text(
                            "Descripción",
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                    maxLines = 3,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.secondary,
                        focusedTextColor = TextoClaro,
                        unfocusedTextColor = TextoClaro
                    ),
                    trailingIcon = {
                        IconButton(onClick = { iniciarVoz("descripcion") }) {
                            Icon(
                                Icons.Default.Call,
                                contentDescription = "Micrófono",
                                tint = if (escuchando && campoActivo == "descripcion")
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                )

                OutlinedButton(
                    onClick = {
                        val cal = fechaVencimiento?.toDate()?.let {
                            Calendar.getInstance().apply { time = it }
                        }
                        mostrarSelectorFechaHora(contexto, cal) { fecha ->
                            fechaVencimiento = fecha
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.secondary
                    )
                ) {
                    Icon(
                        Icons.Default.DateRange,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = fechaVencimiento?.let { "⏰ ${formato.format(it.toDate())}" }
                            ?: "Seleccionar fecha y hora",
                        fontSize = 14.sp
                    )
                }

                if (fechaVencimiento != null) {
                    TextButton(
                        onClick = { fechaVencimiento = null },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "Quitar fecha",
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (titulo.isNotEmpty()) onConfirmar(titulo, descripcion, fechaVencimiento) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Text("Guardar", color = Blanco)
            }
        },
        dismissButton = {
            TextButton(onClick = onCancelar) {
                Text("Cancelar", color = MaterialTheme.colorScheme.secondary)
            }
        }
    )
}