package org.proven.examen.ollamachat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class Missatge(
    val pregunta: String,
    val resposta: String
)

data class UiState(
    val pregunta: String = "",
    val resposta: String = "",
    val carregant: Boolean = false,
    val error: String? = null,
    val historial: List<Missatge> = emptyList()
)

class OllamaViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(UiState())
    val uiState: StateFlow<UiState> = _uiState.asStateFlow()

    fun actualitzarPregunta(text: String) {
        _uiState.value = _uiState.value.copy(
            pregunta = text,
            error = null
        )
    }

    fun preguntar() {
        val estat = _uiState.value
        val pregunta = estat.pregunta.trim()
        if (pregunta.isEmpty() || estat.carregant) return

        _uiState.value = estat.copy(
            pregunta = pregunta,
            resposta = "",
            carregant = true,
            error = null
        )

        viewModelScope.launch {
            try {
                val resposta = OllamaClient.preguntar(pregunta)
                _uiState.value = _uiState.value.copy(
                    pregunta = "",
                    resposta = resposta,
                    carregant = false,
                    error = null,
                    historial = _uiState.value.historial + Missatge(pregunta, resposta)
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    carregant = false,
                    error = missatgeError(e)
                )
            }
        }
    }

    private fun missatgeError(e: Exception): String {
        val detall = e.message?.takeIf { it.isNotBlank() } ?: e.javaClass.simpleName
        return "No se ha podido conectar con Ollama ($detall). " +
            "Comprueba que el servidor esta encendido en http://localhost:11434"
    }
}
