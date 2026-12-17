package com.pmdm.gameradar.work

import android.content.Context
import androidx.work.*

const val NOMBRE_SYNC = "catalogo"

fun encolarSincronizacion(context: Context) {
    val condiciones = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.UNMETERED)
        .setRequiresCharging(true)
        .build()
    val peticion = OneTimeWorkRequestBuilder<SincronizacionWorker>()
        .setConstraints(condiciones)
        .build()
    WorkManager.getInstance(context)
        .enqueueUniqueWork(NOMBRE_SYNC, ExistingWorkPolicy.KEEP, peticion)
}
