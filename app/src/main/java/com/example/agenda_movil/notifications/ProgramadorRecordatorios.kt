package com.example.agenda_movil.notifications

import android.content.Context
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.agenda_movil.data.model.Tarea
import java.util.concurrent.TimeUnit

class ProgramadorRecordatorios(private val context: Context) {

    private val workManager = WorkManager.getInstance(context)

    fun programarRecordatorios(tarea: Tarea) {
        val fechaVencimiento = tarea.fechaVencimiento?.toDate()?.time ?: return
        val ahora = System.currentTimeMillis()

        val horasAntes = listOf(24L, 12L, 8L, 5L, 3L, 1L)

        horasAntes.forEach { horas ->
            val tiempoNotificacion = fechaVencimiento - (horas * 60 * 60 * 1000)
            val demora = tiempoNotificacion - ahora

            if (demora > 0) {
                val datos = Data.Builder()
                    .putString("titulo", tarea.titulo)
                    .putLong("horasAntes", horas)
                    .build()

                val trabajo = OneTimeWorkRequestBuilder<RecordatorioWorker>()
                    .setInitialDelay(demora, TimeUnit.MILLISECONDS)
                    .setInputData(datos)
                    .addTag("tarea_${tarea.id}_${horas}h")
                    .build()

                workManager.enqueue(trabajo)
            }
        }
    }

    fun cancelarRecordatorios(tareaId: String) {
        val horasAntes = listOf(24L, 12L, 8L, 5L, 3L, 1L)
        horasAntes.forEach { horas ->
            workManager.cancelAllWorkByTag("tarea_${tareaId}_${horas}h")
        }
    }
}