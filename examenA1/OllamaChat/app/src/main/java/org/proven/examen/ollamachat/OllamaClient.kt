package org.proven.examen.ollamachat

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

// Emulador Android (el servidor és el mateix PC): 10.0.2.2
// Mòbil físic a la mateixa wifi: http://IP_DEL_TEU_ORDINADOR:11434
private const val BASE_URL = "http://10.0.2.2:11434"

// Model descarregat al servidor (comprovar amb: ollama list)
private const val MODEL = "llama3.2:latest"

private const val CONNECT_TIMEOUT_MS = 10_000
private const val READ_TIMEOUT_MS = 120_000

object OllamaClient {

    /**
     * Envia una pregunta a Ollama amb POST /api/generate i retorna el text
     * del camp "response" del JSON. La xarxa sempre s'executa a Dispatchers.IO.
     */
    suspend fun preguntar(prompt: String): String = withContext(Dispatchers.IO) {
        val connexio = (URL("$BASE_URL/api/generate").openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            doOutput = true
            useCaches = false
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
        }

        try {
            val cos = JSONObject().apply {
                put("model", MODEL)
                put("prompt", prompt)
                put("stream", false)
            }

            connexio.outputStream.use { sortida ->
                sortida.write(cos.toString().toByteArray(Charsets.UTF_8))
            }

            val codi = connexio.responseCode
            if (codi !in 200..299) {
                val detall = connexio.errorStream
                    ?.bufferedReader(Charsets.UTF_8)
                    ?.use { it.readText() }
                    .orEmpty()
                    .take(200)
                throw IOException(
                    if (detall.isBlank()) "HTTP $codi" else "HTTP $codi: $detall"
                )
            }

            val respostaText = connexio.inputStream
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }

            val respostaJson = JSONObject(respostaText)
            respostaJson.optString("response").ifBlank {
                throw IOException("La resposta d'Ollama és buida")
            }
        } finally {
            connexio.disconnect()
        }
    }
}
