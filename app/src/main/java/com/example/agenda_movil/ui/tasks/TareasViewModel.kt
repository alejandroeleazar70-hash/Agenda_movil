package com.example.agenda_movil.ui.tasks

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.agenda_movil.data.model.Tarea
import com.example.agenda_movil.data.repository.TareaRepository
import com.example.agenda_movil.notifications.ProgramadorRecordatorios
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class TareasViewModel(application: Application) : AndroidViewModel(application) {

    private val repositorio = TareaRepository()
    private val programador = ProgramadorRecordatorios(application)
    private val auth = FirebaseAuth.getInstance()

    private val _tareas = MutableStateFlow<List<Tarea>>(emptyList())
    val tareas: StateFlow<List<Tarea>> = _tareas

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    init {
        auth.addAuthStateListener { firebaseAuth ->
            if (firebaseAuth.currentUser != null) {
                cargarTareas()
            } else {
                _tareas.value = emptyList()
            }
        }
    }

    fun cargarTareas() {
        viewModelScope.launch {
            _cargando.value = true
            _tareas.value = repositorio.obtenerTareas()
            _cargando.value = false
        }
    }

    fun agregarTarea(titulo: String, descripcion: String, fechaVencimiento: Timestamp?) {
        viewModelScope.launch {
            val tarea = Tarea(
                titulo = titulo,
                descripcion = descripcion,
                fechaVencimiento = fechaVencimiento,
                fechaCreacion = Timestamp.now()
            )
            val exito = repositorio.agregarTarea(tarea)
            if (exito) {
                if (fechaVencimiento != null) {
                    programador.programarRecordatorios(tarea)
                }
                cargarTareas()
            } else {
                _error.value = "Error al agregar tarea"
            }
        }
    }

    fun actualizarTarea(tarea: Tarea) {
        viewModelScope.launch {
            val exito = repositorio.actualizarTarea(tarea)
            if (exito) {
                programador.cancelarRecordatorios(tarea.id)
                if (tarea.fechaVencimiento != null) {
                    programador.programarRecordatorios(tarea)
                }
                cargarTareas()
            } else {
                _error.value = "Error al actualizar tarea"
            }
        }
    }

    fun eliminarTarea(id: String) {
        viewModelScope.launch {
            val exito = repositorio.eliminarTarea(id)
            if (exito) {
                programador.cancelarRecordatorios(id)
                cargarTareas()
            } else {
                _error.value = "Error al eliminar tarea"
            }
        }
    }

    fun marcarCompletada(id: String, completada: Boolean) {
        viewModelScope.launch {
            repositorio.marcarCompletada(id, completada)
            cargarTareas()
        }
    }
}