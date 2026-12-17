package com.pmdm.gameradar.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.work.WorkInfo
import androidx.work.WorkManager
import com.pmdm.gameradar.work.NOMBRE_SYNC
import com.pmdm.gameradar.work.encolarSincronizacion

private val categorias = listOf(null, "shooter", "mmorpg", "moba", "battle-royale", "anime")

@Composable
fun JuegosScreen(
    modifier: Modifier = Modifier,
    vm: JuegosViewModel = viewModel(factory = JuegosViewModel.Factory)
) {
    val estado by vm.uiState.collectAsStateWithLifecycle()
    val seleccion by vm.categoria.collectAsStateWithLifecycle()

    Column(modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("GameRadar", style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            val lista = estado as? JuegosState.Success
            if (lista != null) Text("${lista.juegos.size} juegos", color = MaterialTheme.colorScheme.primary)
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categorias) { cat ->
                FilterChip(
                    selected = seleccion == cat,
                    onClick = { vm.cargar(cat) },
                    label = { Text(cat ?: "Todos") }
                )
            }
        }
        Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
            when (val e = estado) {
                JuegosState.Loading -> CircularProgressIndicator()
                is JuegosState.Error -> ErrorView(e.mensaje) { vm.cargar(seleccion) }
                is JuegosState.Success -> if (e.juegos.isEmpty()) {
                    Text("No hay juegos para este género.")
                } else {
                    LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(e.juegos, key = { it.id }) { JuegoCard(it) }
                    }
                }
            }
        }
        PanelSincronizacion()
        Text("Datos de FreeToGame.com", style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.align(Alignment.CenterHorizontally))
    }
}

@Composable
private fun PanelSincronizacion() {
    val contexto = LocalContext.current
    val flujo = remember(contexto) {
        WorkManager.getInstance(contexto).getWorkInfosForUniqueWorkFlow(NOMBRE_SYNC)
    }
    val trabajos by flujo.collectAsStateWithLifecycle(initialValue = emptyList())
    val mensaje = when (trabajos.firstOrNull()?.state) {
        WorkInfo.State.ENQUEUED -> "En cola · Requiere red sin coste y cargador"
        WorkInfo.State.RUNNING -> "Sincronizando…"
        WorkInfo.State.SUCCEEDED -> "Catálogo sincronizado"
        WorkInfo.State.FAILED -> "No se pudo sincronizar"
        else -> null
    }
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        if (mensaje != null) Text(mensaje, style = MaterialTheme.typography.bodySmall)
        Button(onClick = { encolarSincronizacion(contexto) }, modifier = Modifier.fillMaxWidth()) {
            Text("Sincronizar ahora")
        }
    }
}

@Composable
fun ErrorView(mensaje: String, onRetry: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(mensaje)
        Button(onClick = onRetry) { Text("Reintentar") }
    }
}
