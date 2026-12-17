package com.pmdm.gameradar.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.pmdm.gameradar.domain.Juego

@Composable
fun JuegoCard(juego: Juego) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AsyncImage(
                model = juego.imagenUrl,
                contentDescription = juego.titulo,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth(.33f).aspectRatio(16f / 9)
                    .clip(MaterialTheme.shapes.small)
            )
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(juego.titulo, style = MaterialTheme.typography.titleMedium)
                Text(
                    "${juego.genero} · ${juego.anio ?: "s/f"} · ${juego.plataforma}",
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelMedium
                )
                Text(juego.resumen, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
