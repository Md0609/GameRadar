package com.pmdm.gameradar.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.pmdm.gameradar.data.AppContainer
import com.pmdm.gameradar.data.JuegosRepository
import com.pmdm.gameradar.domain.Juego
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException

sealed interface JuegosState {
    data object Loading : JuegosState
    data class Success(val juegos: List<Juego>) : JuegosState
    data class Error(val mensaje: String) : JuegosState
}

class JuegosViewModel(private val repo: JuegosRepository) : ViewModel() {
    private val _uiState = MutableStateFlow<JuegosState>(JuegosState.Loading)
    val uiState = _uiState.asStateFlow()
    private val filtro = MutableStateFlow<String?>(null)
    val categoria = filtro.asStateFlow()
    private var carga: Job? = null

    init { cargar() }

    fun cargar(categoria: String? = null) {
        carga?.cancel()
        filtro.value = categoria
        carga = viewModelScope.launch {
            _uiState.value = JuegosState.Loading
            _uiState.value = try {
                JuegosState.Success(repo.getJuegos(categoria))
            } catch (_: IOException) {
                JuegosState.Error("Sin conexión. Revisa tu red.")
            } catch (e: HttpException) {
                JuegosState.Error("El servidor respondió ${e.code()}.")
            } catch (_: SerializationException) {
                JuegosState.Error("El catálogo tiene un formato inesperado.")
            }
        }
    }

    companion object {
        val Factory = viewModelFactory {
            initializer { JuegosViewModel(AppContainer.repository) }
        }
    }
}
