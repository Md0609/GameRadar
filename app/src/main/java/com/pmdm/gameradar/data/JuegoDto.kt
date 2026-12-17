package com.pmdm.gameradar.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class JuegoDto(
    val id: Int,
    val title: String,
    val thumbnail: String,
    @SerialName("short_description") val shortDescription: String,
    val genre: String,
    val platform: String,
    @SerialName("release_date") val releaseDate: String
)
