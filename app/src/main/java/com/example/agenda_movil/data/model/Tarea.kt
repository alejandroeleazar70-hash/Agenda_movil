package com.example.agenda_movil.data.model

import com.google.firebase.Timestamp

data class Tarea(
    val id: String = "",
    val titulo: String = "",
    val descripcion: String = "",
    val fechaVencimiento: Timestamp? = null,
    val completada: Boolean = false,
    val usuarioId: String = "",
    val fechaCreacion: Timestamp? = null
)