# OllamaChat

Aplicació Android feta amb **Kotlin** i **Jetpack Compose** que envia una pregunta a un servidor
**Ollama** local (endpoint `POST /api/generate`) i mostra la resposta per pantalla.

Pràctica de l'assignatura **A1 · Programació de dispositius mòbils** (DAM2).

---

## Captures

| Pantalla inicial | Pensant... |
|:---:|:---:|
| <img src="docs/img/01-inicial.png" width="260"> | <img src="docs/img/02-pensant.png" width="260"> |
| En obrir l'app es veu la pantalla de càrrega (splash) amb la icona; tot seguit apareixen el camp de text, el botó «Pregunta» i la zona de resposta buida | Mentre espera: «Pensant...» i el botó i el camp deshabilitats |

| Resposta del model | Error de connexió |
|:---:|:---:|
| <img src="docs/img/03-resposta.png" width="260"> | <img src="docs/img/04-error.png" width="260"> |
| La pregunta i la resposta queden al historial | Si Ollama no respon, es mostra un missatge d'error i l'app no es tanca |

---

## Requisits complerts

| Apartat | Punts | On és al codi |
|---|:---:|---|
| **1. Projecte i permís** | 1 | `app/src/main/AndroidManifest.xml`: permís `INTERNET` (línia 6) i `android:usesCleartextTraffic="true"` (línia 17) perquè el servidor no fa servir HTTPS |
| **2. Pantalla** | 2 | `MainActivity.kt` → `PantallaPregunta()`: `OutlinedTextField`, `Button("Pregunta")` i la zona de resposta a les targetes de l'historial |
| **3. Connexió** | 3 | `OllamaClient.kt`: `POST` a `/api/generate` amb el cos JSON `{model, prompt, stream:false}`, dins de `withContext(Dispatchers.IO)` |
| **4. Resposta** | 1 | `OllamaClient.kt`: es llegeix el camp `response` del JSON i es mostra a la UI |
| **5. Estat amb ViewModel** | 2 | `OllamaViewModel.kt`: `UiState` + `MutableStateFlow` + `.copy()`; la pantalla només mostra l'estat amb `collectAsState()` |
| **6. Estats d'error i càrrega** | 1 | `MainActivity.kt`: «Pensant...», botó deshabilitat; `OllamaViewModel.kt`: `try/catch` que deixa l'error a l'estat en lloc de tancar l'app |
| *Opcional: historial* | — | `MainActivity.kt`: `LazyColumn` amb una targeta per cada pregunta/resposta |

---

## Estructura del projecte

```
OllamaChat/
├── app/src/main/
│   ├── AndroidManifest.xml          permís INTERNET + cleartext
│   ├── java/org/proven/examen/ollamachat/
│   │   ├── MainActivity.kt          pantalla Compose (només pinta l'estat)
│   │   ├── OllamaViewModel.kt       UiState + StateFlow + crida al client
│   │   ├── OllamaClient.kt          POST HTTP a Ollama (suspend + Dispatchers.IO)
│   │   └── ui/theme/                tema Material 3
│   └── res/                         strings, icones, backups
├── gradle/libs.versions.toml        versions de llibreries
└── docs/img/                        captures del README
```

Separació de responsabilitats (MVVM):

- **Model / Client** (`OllamaClient`): només sap fer la petició HTTP i tornar text.
- **ViewModel** (`OllamaViewModel`): guarda l'estat i decideix què passa quan hi ha èxit o error.
- **View** (`MainActivity` / `PantallaPregunta`): dibuixa `UiState` i envia events al ViewModel.

---

## Com funciona

1. L'usuari escriu la pregunta i prem **«Pregunta»** → la pantalla crida `viewModel.preguntar()`.
2. El ViewModel posa `carregant = true` creant un estat nou amb `.copy(...)`.
3. `OllamaClient.preguntar()` fa la petició dins de `Dispatchers.IO` (mai al fil principal):

   ```json
   { "model": "llama3.2:latest", "prompt": "Que es una abella reina", "stream": false }
   ```

4. Ollama respon un JSON i se n'agafa només el camp `response`:

   ```json
   { "model": "llama3.2:latest", "response": "Una abella reina és ...", "done": true }
   ```

5. El ViewModel actualitza l'estat amb la resposta, buida el camp i afegeix el missatge a l'historial.
6. La UI recull l'estat amb `collectAsState()` i Compose la redibuixa automàticament.

L'estat és immutable, així que cada canvi crea una instància nova de `UiState`:

```kotlin
data class UiState(
    val pregunta: String = "",
    val resposta: String = "",
    val carregant: Boolean = false,
    val error: String? = null,
    val historial: List<Missatge> = emptyList()
)
```

---

## Configuració

Tot el que es pot canviar és a dalt de `OllamaClient.kt`:

```kotlin
// Emulador Android (el servidor és el mateix PC): 10.0.2.2
// Mòbil físic a la mateixa wifi: http://IP_DEL_TEU_ORDINADOR:11434
private const val BASE_URL = "http://10.0.2.2:11434"

// Model descarregat al servidor (comprovar amb: ollama list)
private const val MODEL = "llama3.2:latest"
```

### Fer que Ollama accepti connexions de fora de localhost

Per defecte Ollama només escolta a `127.0.0.1`, i llavors l'emulador no hi pot arribar
(error *connection abort*). Cal engegar-lo escoltant a totes les interfícies:

```powershell
# Windows (PowerShell), persistent per a l'usuari:
[Environment]::SetEnvironmentVariable("OLLAMA_HOST", "0.0.0.0", "User")
# després reiniciar Ollama (o: ollama serve)
```

```bash
# Linux / macOS
OLLAMA_HOST=0.0.0.0 ollama serve
```

Comprovació: `netstat -ano | findstr 11434` ha de mostrar `0.0.0.0:11434` en lloc de `127.0.0.1:11434`.

---

## Com executar-ho

1. Engegar Ollama i comprovar el model:

   ```bash
   ollama list
   ollama serve
   ```

2. Prova prèvia sense Android: obrir <http://localhost:11434> al navegador; ha de respondre
   *«Ollama is running»*. També es pot provar l'API directament:

   ```bash
   curl http://localhost:11434/api/generate -d "{\"model\":\"llama3.2:latest\",\"prompt\":\"Hola\",\"stream\":false}"
   ```

3. Obrir la carpeta `OllamaChat` (no la carpeta pare `examenA1`, que només conté els PDFs) amb
   **Android Studio**, esperar la sincronització de Gradle i prémer **Run ▶** amb un emulador o un
   mòbil connectat.

4. Escriure una pregunta, prémer **«Pregunta»** i esperar la resposta.

---

## Problemes trobats i com s'han resolt

| Problema | Causa | Solució |
|---|---|---|
| `Software caused connection abort` des de l'emulador | Ollama només escoltava a `127.0.0.1:11434` | Variable `OLLAMA_HOST=0.0.0.0` i reiniciar el servidor |
| La resposta trigava molt la primera vegada | El model s'ha de carregar a memòria | `readTimeout` de 120 s al client i indicador «Pensant...» |
| La UI no s'actualitzava | Canviar camps dins del mateix objecte d'estat | Estat immutable amb `.copy(...)` + `StateFlow` |
| L'app es tancava si fallava la connexió | Excepció no controlada | `try/catch` al ViewModel que deixa el missatge a `UiState.error` |
| `response` buit | Amb `stream: true` el servidor retorna diversos JSON (NDJSON) | Enviar `"stream": false` per rebre una sola resposta |
| Connexió rebutjada a `10.0.2.2:11434` en un emulador amb Android 17 | Amb `targetSdk = 37`, Android 17 exigeix el permís runtime `ACCESS_LOCAL_NETWORK` per accedir a la xarxa local | Es compila amb `compileSdk = 37` però s'apunta a `targetSdk = 36`, on el permís `INTERNET` ja permet arribar a `10.0.2.2` |
| Android Studio no sincronitza: «The project is using an incompatible version (AGP 9.5.3)... Latest supported version is AGP 9.4.0» | Android Studio 2026.2.1 (AI-262) només admet fins a l'AGP 9.4.0; el projecte s'havia creat amb AGP 9.5.3 | Fixar `agp = "9.4.0"` a `gradle/libs.versions.toml` (amb Gradle 9.6.0) i obrir la carpeta `OllamaChat` amb Android Studio |

---

## Decisions tècniques

- **`HttpURLConnection` + `org.json.JSONObject`**: cap dependència extra, tot ve amb Android.
- **`ViewModel` + `StateFlow`**: l'estat sobreviu als canvis de configuració (per exemple, girar el mòbil).
- **`viewModel()`** de `lifecycle-viewmodel-compose` dins de `setContent` per obtenir el ViewModel.
- **`collectAsState()`** a la UI, tal com demana l'enunciat (l'alternativa seria `collectAsStateWithLifecycle()`).
- **`LazyColumn`** per a l'historial (part opcional de la pràctica).

---

**Autor:** Núria · **Assignatura:** A1 Programació de dispositius mòbils · **Curs:** DAM2 · **Data:** desembre 2026
