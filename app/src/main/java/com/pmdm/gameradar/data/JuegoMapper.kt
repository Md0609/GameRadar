package com.pmdm.gameradar.data

import com.pmdm.gameradar.domain.Juego
import java.time.LocalDate
import java.time.format.DateTimeParseException

fun JuegoDto.toDomain() = Juego(
    id = id,
    titulo = title.trim(),
    imagenUrl = thumbnail,
    resumen = shortDescription.trim(),
    genero = genre,
    plataforma = platform,
    anio = try {
        LocalDate.parse(releaseDate).year
    } catch (_: DateTimeParseException) {
        null
    }
)
