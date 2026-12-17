package com.pmdm.gameradar

import com.pmdm.gameradar.data.*
import kotlinx.serialization.SerializationException
import org.junit.Assert.*
import org.junit.Test

class CatalogoTest {
    private val entrada = """{"id":7,"title":" Demo ","thumbnail":"url","short_description":" Texto ",
        "genre":"Anime","platform":"PC","release_date":"2025-03-01","publisher":"Extra"}"""

    @Test fun traduceCamposEIgnoraExtras() {
        val juego = AppContainer.json.decodeFromString<JuegoDto>(entrada).toDomain()
        assertEquals("Demo", juego.titulo)
        assertEquals("Texto", juego.resumen)
        assertEquals(2025, juego.anio)
    }

    @Test fun fechaInvalida() {
        val dto = AppContainer.json.decodeFromString<JuegoDto>(entrada)
        assertNull(dto.copy(releaseDate = "2024-13-40").toDomain().anio)
    }

    @Test fun campoRenombrado() {
        val error = assertThrows(SerializationException::class.java) {
            AppContainer.json.decodeFromString<JuegoDto>(entrada.replace("short_description", "summary"))
        }
        assertEquals("MissingFieldException", error.javaClass.simpleName)
    }
}
