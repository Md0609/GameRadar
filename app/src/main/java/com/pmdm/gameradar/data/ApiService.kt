package com.pmdm.gameradar.data

import retrofit2.http.GET
import retrofit2.http.Query

interface ApiService {
    @GET("games")
    suspend fun obtenerJuegos(
        @Query("platform") plataforma: String? = null,
        @Query("category") categoria: String? = null
    ): List<JuegoDto>
}
