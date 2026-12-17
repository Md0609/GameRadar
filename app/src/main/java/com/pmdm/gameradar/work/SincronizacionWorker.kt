package com.pmdm.gameradar.work

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.pmdm.gameradar.data.AppContainer
import java.io.IOException
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

class SincronizacionWorker(ctx: Context, params: WorkerParameters) :
    CoroutineWorker(ctx, params) {
    override suspend fun doWork(): Result = try {
        val juegos = AppContainer.repository.getJuegos()
        Log.d("GameRadarSync", "Sincronizados ${juegos.size} juegos")
        Result.success()
    } catch (_: IOException) {
        Result.retry()
    } catch (e: HttpException) {
        Log.e("GameRadarSync", "Error del servidor: ${e.code()}")
        Result.failure()
    } catch (e: SerializationException) {
        Log.e("GameRadarSync", "Formato inesperado", e)
        Result.failure()
    }
}
