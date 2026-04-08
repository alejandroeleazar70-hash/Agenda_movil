package com.example.agenda_movil.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.AudioAttributes
import android.media.RingtoneManager
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

class RecordatorioWorker(
    private val context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val titulo = inputData.getString("titulo") ?: "Tarea pendiente"
        val horasAntes = inputData.getLong("horasAntes", 1)

        crearCanalNotificacion()
        mostrarNotificacion(titulo, horasAntes)

        return Result.success()
    }

    private fun crearCanalNotificacion() {
        val sonido = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val atributos = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        val canal = NotificationChannel(
            CANAL_ID,
            "Recordatorios de tareas",
            NotificationManager.IMPORTANCE_HIGH
        ).apply {
            description = "Notificaciones de tareas próximas a vencer"
            setSound(sonido, atributos)
            enableVibration(true)
            vibrationPattern = longArrayOf(0, 500, 200, 500)
            enableLights(true)
        }

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(canal)
    }

    private fun mostrarNotificacion(titulo: String, horasAntes: Long) {
        val sonido = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

        val mensaje = when (horasAntes) {
            24L -> "⚠️ Vence en 24 horas, no te hagas pato"
            12L -> "⚠️ Vence en 12 horas, estas a tiempo"
            8L  -> "⚠️ Vence en 8 horas, ya ??"
            5L  -> "🔴 Vence en 5 horas, estas muy justo de tiempo !!"
            3L  -> "🔴 Vence en 3 horas, ya casi"
            1L  -> "🔴 ¡Vence en 1 hora, apurate !!!"
            else -> "Vence pronto"
        }

        val notificacion = NotificationCompat.Builder(context, CANAL_ID)
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("📋 $titulo")
            .setContentText(mensaje)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setSound(sonido)
            .setVibrate(longArrayOf(0, 500, 200, 500))
            .setAutoCancel(true)
            .build()

        val manager = context.getSystemService(NotificationManager::class.java)
        manager.notify(System.currentTimeMillis().toInt(), notificacion)
    }

    companion object {
        const val CANAL_ID = "recordatorios_tareas"
    }
}