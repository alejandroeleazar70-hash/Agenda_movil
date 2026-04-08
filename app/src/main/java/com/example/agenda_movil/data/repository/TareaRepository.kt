package com.example.agenda_movil.data.repository

import com.example.agenda_movil.data.model.Tarea
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class TareaRepository {

    private val db = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private fun coleccion() = db.collection("usuarios")
        .document(auth.currentUser?.uid ?: "")
        .collection("tareas")

    suspend fun obtenerTareas(): List<Tarea> {
        return try {
            coleccion().get().await().documents.mapNotNull { doc ->
                doc.toObject(Tarea::class.java)?.copy(id = doc.id)
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    suspend fun agregarTarea(tarea: Tarea): Boolean {
        return try {
            coleccion().add(tarea).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun actualizarTarea(tarea: Tarea): Boolean {
        return try {
            coleccion().document(tarea.id).set(tarea).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun eliminarTarea(id: String): Boolean {
        return try {
            coleccion().document(id).delete().await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun marcarCompletada(id: String, completada: Boolean): Boolean {
        return try {
            coleccion().document(id)
                .update("completada", completada).await()
            true
        } catch (e: Exception) {
            false
        }
    }
}