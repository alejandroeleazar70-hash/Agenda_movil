package com.example.agenda_movil.ui.tasks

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.agenda_movil.data.model.Tarea
import com.example.agenda_movil.ui.theme.*
import com.google.firebase.Timestamp
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TareasCategoriasScreen(
    onCerrarSesion: () -> Unit,
    agitado: Boolean = false,
    esModoOscuro: Boolean = true,
    onCambiarModo: (Boolean) -> Unit = {},
    onModoAutomatico: () -> Unit = {},
    onConfiguracion: () -> Unit = {},
    viewModel: TareasViewModel = viewModel()
) {
    val tareas by viewModel.tareas.collectAsState()
    var tabSeleccionado by remember { mutableStateOf(0) }
    var mostrarDialogo by remember { mutableStateOf(false) }
    var tareaEditando by remember { mutableStateOf<Tarea?>(null) }

    val ahora = Timestamp.now()

    val tareasPendientes = tareas.filter { !it.completada && (it.fechaVencimiento == null || it.fechaVencimiento > ahora) }
    val tareasVencidas = tareas.filter { !it.completada && it.fechaVencimiento != null && it.fechaVencimiento <= ahora }
    val tareasRealizadas = tareas.filter { it.completada }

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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            TabRow(
                selectedTabIndex = tabSeleccionado,
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.primary
            ) {
                Tab(
                    selected = tabSeleccionado == 0,
                    onClick = { tabSeleccionado = 0 },
                    text = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Pendientes", fontSize = 12.sp)
                            Text(
                                "${tareasPendientes.size}",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                )
                Tab(
                    selected = tabSeleccionado == 1,
                    onClick = { tabSeleccionado = 1 },
                    text = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Vencidas", fontSize = 12.sp)
                            Text(
                                "${tareasVencidas.size}",
                                fontSize = 10.sp,
                                color = RojoSangre
                            )
                        }
                    }
                )
                Tab(
                    selected = tabSeleccionado == 2,
                    onClick = { tabSeleccionado = 2 },
                    text = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Realizadas", fontSize = 12.sp)
                            Text(
                                "${tareasRealizadas.size}",
                                fontSize = 10.sp,
                                color = Verde
                            )
                        }
                    }
                )
            }

            val listaActual = when (tabSeleccionado) {
                0 -> tareasPendientes
                1 -> tareasVencidas
                else -> tareasRealizadas
            }

            if (listaActual.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            when (tabSeleccionado) {
                                0 -> Icons.Default.CheckCircle
                                1 -> Icons.Default.Warning
                                else -> Icons.Default.Star
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = when (tabSeleccionado) {
                                0 -> "No hay tareas pendientes"
                                1 -> "No hay tareas vencidas"
                                else -> "No hay tareas realizadas"
                            },
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                            fontSize = 16.sp
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 16.dp)
                ) {
                    items(listaActual) { tarea ->
                        TareaCardCategoria(
                            tarea = tarea,
                            esVencida = tabSeleccionado == 1,
                            onCompletar = { viewModel.marcarCompletada(tarea.id, !tarea.completada) },
                            onEditar = { tareaEditando = tarea; mostrarDialogo = true },
                            onEliminar = { viewModel.eliminarTarea(tarea.id) }
                        )
                    }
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
fun TareaCardCategoria(
    tarea: Tarea,
    esVencida: Boolean = false,
    onCompletar: () -> Unit,
    onEditar: () -> Unit,
    onEliminar: () -> Unit
) {
    val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = when {
                tarea.completada -> MaterialTheme.colorScheme.surfaceVariant
                esVencida -> MaterialTheme.colorScheme.errorContainer
                else -> MaterialTheme.colorScheme.surface
            }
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
                    uncheckedColor = if (esVencida) RojoSangre
                    else MaterialTheme.colorScheme.secondary
                )
            )
            Column(modifier = Modifier.weight(1f).padding(horizontal = 8.dp)) {
                Text(
                    text = tarea.titulo,
                    color = when {
                        tarea.completada -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        esVencida -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.onSurface
                    },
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
                        text = if (esVencida) "🔴 Venció: ${formato.format(fecha.toDate())}"
                        else "⏰ ${formato.format(fecha.toDate())}",
                        color = if (esVencida) RojoSangre
                        else MaterialTheme.colorScheme.primary,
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