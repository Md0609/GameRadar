package com.pmdm.gameradar.data

import com.pmdm.gameradar.domain.Juego
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class JuegosRepository(private val api: ApiService) {
    private val turno = Mutex()
    private var siguiente = 0L

    suspend fun getJuegos(categoria: String? = null): List<Juego> {
        // Pantalla y worker comparten el límite de cuatro consultas por segundo.
        turno.withLock {
            delay(siguiente - System.nanoTime() / 1_000_000)
            siguiente = System.nanoTime() / 1_000_000 + 260
        }
        return api.obtenerJuegos(categoria = categoria).map { it.toDomain() }
    }
}
