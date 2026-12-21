package org.proven.examen.ollamachat

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import org.proven.examen.ollamachat.ui.theme.Accent
import org.proven.examen.ollamachat.ui.theme.AppBackground
import org.proven.examen.ollamachat.ui.theme.CardBackground
import org.proven.examen.ollamachat.ui.theme.DisabledContainer
import org.proven.examen.ollamachat.ui.theme.DisabledContent
import org.proven.examen.ollamachat.ui.theme.DisabledFieldContent
import org.proven.examen.ollamachat.ui.theme.ErrorRed
import org.proven.examen.ollamachat.ui.theme.OllamaChatTheme
import org.proven.examen.ollamachat.ui.theme.OutlineColor
import org.proven.examen.ollamachat.ui.theme.TextPrimary
import org.proven.examen.ollamachat.ui.theme.TextSecondary

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        setContent {
            OllamaChatTheme {
                val viewModel: OllamaViewModel = viewModel()
                val state by viewModel.uiState.collectAsState()

                PantallaPregunta(
                    state = state,
                    onPreguntaChange = viewModel::actualitzarPregunta,
                    onPreguntar = viewModel::preguntar
                )
            }
        }
    }
}

@Composable
fun PantallaPregunta(
    state: UiState,
    onPreguntaChange: (String) -> Unit,
    onPreguntar: () -> Unit
) {
    val listState = rememberLazyListState()
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current

    LaunchedEffect(state.historial.size) {
        if (state.historial.isNotEmpty()) {
            listState.animateScrollToItem(state.historial.lastIndex)
        }
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = AppBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(AppBackground)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .imePadding()
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(47.dp))

            Text(
                text = stringResource(R.string.app_name),
                color = Color.Black,
                fontSize = 28.sp,
                lineHeight = 34.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.sp
            )
            Spacer(modifier = Modifier.height(2.5.dp))
            Text(
                text = stringResource(R.string.subtitle),
                color = TextSecondary,
                fontSize = 16.sp,
                lineHeight = 22.sp
            )
            Spacer(modifier = Modifier.height(16.5.dp))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (state.historial.isEmpty()) {
                    Text(
                        text = stringResource(R.string.empty_state),
                        color = TextSecondary,
                        fontSize = 16.sp,
                        lineHeight = 24.sp
                    )
                } else {
                    LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        itemsIndexed(state.historial) { _, missatge ->
                            TargetaMissatge(missatge = missatge)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            state.error?.let { error ->
                Text(
                    text = error,
                    color = ErrorRed,
                    fontSize = 16.sp,
                    lineHeight = 24.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 14.dp)
                )
            }

            if (state.carregant) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, bottom = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "•",
                        color = Accent,
                        fontSize = 16.sp,
                        lineHeight = 24.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.thinking),
                        color = Color.Black,
                        fontSize = 16.sp,
                        lineHeight = 24.sp
                    )
                }
            }

            OutlinedTextField(
                value = state.pregunta,
                onValueChange = onPreguntaChange,
                modifier = Modifier.fillMaxWidth(),
                enabled = !state.carregant,
                label = { Text(text = stringResource(R.string.input_label)) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    disabledTextColor = DisabledFieldContent,
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                    disabledContainerColor = Color.Transparent,
                    cursorColor = Accent,
                    focusedBorderColor = OutlineColor,
                    unfocusedBorderColor = OutlineColor,
                    disabledBorderColor = DisabledContainer,
                    focusedLabelColor = TextSecondary,
                    unfocusedLabelColor = TextSecondary,
                    disabledLabelColor = DisabledFieldContent
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                    onPreguntar()
                },
                enabled = state.pregunta.isNotBlank() && !state.carregant,
                modifier = Modifier.fillMaxWidth(),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Accent,
                    contentColor = Color.White,
                    disabledContainerColor = DisabledContainer,
                    disabledContentColor = DisabledContent
                )
            ) {
                Text(
                    text = stringResource(R.string.send_button),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun TargetaMissatge(missatge: Missatge) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(CardBackground)
            .padding(horizontal = 13.dp, vertical = 14.dp)
    ) {
        Text(
            text = stringResource(R.string.you),
            color = TextSecondary,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = missatge.pregunta,
            color = TextSecondary,
            fontSize = 16.sp,
            lineHeight = 24.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.ollama),
            color = Accent,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = missatge.resposta,
            color = TextSecondary,
            fontSize = 16.sp,
            lineHeight = 24.sp
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFAFAFA)
@Composable
private fun PreviewPantallaInicial() {
    OllamaChatTheme {
        PantallaPregunta(
            state = UiState(),
            onPreguntaChange = {},
            onPreguntar = {}
        )
    }
}
