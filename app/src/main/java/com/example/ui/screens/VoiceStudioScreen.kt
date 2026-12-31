package com.example.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.VoiceEngineState
import com.example.data.model.ReelCatalog
import com.example.data.model.ReelProject
import com.example.ui.VoicePolishUiState
import com.example.ui.components.ErrorBanner
import com.example.ui.components.GoldGradientButton
import com.example.ui.components.ObsidianGoldCard
import com.example.ui.components.ObsidianOutlineButton
import com.example.ui.components.SelectableGoldChip
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioBannerImage
import com.example.ui.components.StudioTopBar
import com.example.ui.components.studioTextFieldColors
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldRich
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.SandText
import kotlin.math.abs
import kotlin.math.sin

@Composable
fun VoiceStudioScreen(
    projects: List<ReelProject>,
    voiceEngineState: VoiceEngineState,
    polishState: VoicePolishUiState,
    onSpeak: (text: String, language: String, pitch: Float, rate: Float) -> Unit,
    onStop: () -> Unit,
    onPolish: (draftText: String, language: String, style: String) -> Unit,
    onClearPolish: () -> Unit,
    onClearVoiceError: () -> Unit,
    onSaveToProject: (ReelProject, String, Float, Float) -> Unit,
    onBackClick: () -> Unit
) {
    var selectedProjectId by remember { mutableStateOf(projects.firstOrNull()?.id) }
    var voiceText by remember { mutableStateOf(projects.firstOrNull()?.voiceoverText.orEmpty()) }
    var language by remember { mutableStateOf(projects.firstOrNull()?.language ?: "Hinglish") }
    var pitch by remember { mutableFloatStateOf(projects.firstOrNull()?.voicePitch ?: 0.72f) }
    var rate by remember { mutableFloatStateOf(projects.firstOrNull()?.voiceRate ?: 0.94f) }
    var deliveryStyle by remember { mutableStateOf("Deep Cinematic Male") }

    val selectedProject = projects.find { it.id == selectedProjectId }

    LaunchedEffect(polishState) {
        if (polishState is VoicePolishUiState.Success) {
            voiceText = polishState.polishedText
            onClearPolish()
        }
    }

    val waveformTransition = rememberInfiniteTransition(label = "voice_wave")
    val phase by waveformTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28318f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_phase"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                StudioTopBar(
                    title = "AI Voice Studio",
                    subtitle = "Deep male voiceover • Free on-device TTS",
                    onBackClick = onBackClick
                )
            }

            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    StudioBannerImage(
                        imageRes = R.drawable.img_voice_studio,
                        contentDescription = stringResource(R.string.cd_voice_banner),
                        aspectRatio = 16f / 7.8f
                    ) {
                        StatusPill(
                            text = if (voiceEngineState.isSpeaking) "PLAYING NOW" else "FREE DEVICE TTS",
                            containerColor = if (voiceEngineState.isSpeaking) EmeraldDark else ObsidianElevated,
                            contentColor = if (voiceEngineState.isSpeaking) EmeraldReady else GoldChampagne
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Deep Male\nNarration Booth",
                            style = MaterialTheme.typography.headlineMedium,
                            color = IvoryText
                        )
                    }
                }
            }

            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    ObsidianGoldCard {
                        Text(
                            text = voiceEngineState.statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = SandText
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        // Animated Waveform Canvas
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(ObsidianBlack)
                        ) {
                            val bars = 32
                            val spacing = size.width / bars
                            val barWidth = (spacing * 0.5f).coerceAtLeast(3f)
                            val midY = size.height / 2f
                            for (i in 0 until bars) {
                                val normalized = if (voiceEngineState.isSpeaking) {
                                    0.25f + 0.7f * abs(sin(phase + i * 0.45f))
                                } else {
                                    0.14f + 0.12f * abs(sin(i * 0.65f))
                                }
                                val barHeight = (size.height * 0.78f * normalized).coerceAtLeast(4f)
                                drawRoundRect(
                                    color = if (voiceEngineState.isSpeaking) GoldChampagne else GoldRich.copy(alpha = 0.45f),
                                    topLeft = Offset(x = i * spacing + (spacing - barWidth) / 2f, y = midY - barHeight / 2f),
                                    size = Size(width = barWidth, height = barHeight),
                                    cornerRadius = CornerRadius(4f, 4f)
                                )
                            }
                        }
                    }
                }
            }

            if (voiceEngineState.errorMessage != null) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        ErrorBanner(
                            message = voiceEngineState.errorMessage,
                            onDismiss = onClearVoiceError
                        )
                    }
                }
            }

            if (polishState is VoicePolishUiState.Error) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        ErrorBanner(
                            message = polishState.message,
                            onDismiss = onClearPolish
                        )
                    }
                }
            }

            if (projects.isNotEmpty()) {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "LOAD FROM MY REEL LIBRARY",
                            style = MaterialTheme.typography.labelSmall,
                            color = SandText
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(projects, key = { it.id }) { proj ->
                                SelectableGoldChip(
                                    label = proj.title.take(24),
                                    selected = proj.id == selectedProjectId,
                                    onClick = {
                                        selectedProjectId = proj.id
                                        voiceText = proj.voiceoverText
                                        language = proj.language
                                        pitch = proj.voicePitch
                                        rate = proj.voiceRate
                                    }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    ObsidianGoldCard(highlightBorder = true) {
                        Text(
                            text = "Voiceover Script",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldChampagne
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = voiceText,
                            onValueChange = { voiceText = it },
                            label = { Text("Paste or edit Hindi/Hinglish voiceover text") },
                            minLines = 5,
                            maxLines = 10,
                            colors = studioTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("voice_studio_input")
                        )

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "LANGUAGE",
                            style = MaterialTheme.typography.labelSmall,
                            color = SandText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ReelCatalog.languages.forEach { lang ->
                                SelectableGoldChip(
                                    label = lang,
                                    selected = language == lang,
                                    onClick = { language = lang },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "PITCH (DEEP MALE): ${"%.2f".format(pitch)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldChampagne
                        )
                        Slider(
                            value = pitch,
                            onValueChange = { pitch = it },
                            valueRange = 0.58f..1.15f,
                            colors = SliderDefaults.colors(
                                thumbColor = GoldChampagne,
                                activeTrackColor = GoldPrimary,
                                inactiveTrackColor = ObsidianElevated
                            )
                        )

                        Text(
                            text = "SPEECH PACE: ${"%.2f".format(rate)}x",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldChampagne
                        )
                        Slider(
                            value = rate,
                            onValueChange = { rate = it },
                            valueRange = 0.70f..1.30f,
                            colors = SliderDefaults.colors(
                                thumbColor = GoldChampagne,
                                activeTrackColor = GoldPrimary,
                                inactiveTrackColor = ObsidianElevated
                            )
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            GoldGradientButton(
                                text = if (voiceEngineState.isSpeaking) "Playing..." else "Play Voiceover",
                                icon = Icons.Outlined.PlayArrow,
                                onClick = { onSpeak(voiceText, language, pitch, rate) },
                                enabled = voiceEngineState.isReady && voiceText.isNotBlank(),
                                testTag = "voice_play_button",
                                modifier = Modifier.weight(1f)
                            )
                            ObsidianOutlineButton(
                                text = "Stop",
                                icon = Icons.Outlined.Stop,
                                onClick = onStop,
                                enabled = voiceEngineState.isSpeaking,
                                testTag = "voice_stop_button"
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "AI CADENCE STYLE",
                            style = MaterialTheme.typography.labelSmall,
                            color = SandText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(
                                listOf(
                                    "Deep Cinematic Male",
                                    "Ruthless Attitude",
                                    "Slow Emotional Bass",
                                    "Fast Viral Hook"
                                )
                            ) { style ->
                                SelectableGoldChip(
                                    label = style,
                                    selected = deliveryStyle == style,
                                    onClick = { deliveryStyle = style }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        ObsidianOutlineButton(
                            text = if (polishState is VoicePolishUiState.Loading) "Polishing Script..." else "Polish for Deep Male Delivery (AI)",
                            icon = Icons.Outlined.AutoAwesome,
                            enabled = polishState !is VoicePolishUiState.Loading && voiceText.isNotBlank(),
                            onClick = { onPolish(voiceText, language, deliveryStyle) },
                            testTag = "voice_polish_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (polishState is VoicePolishUiState.Loading) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    color = GoldChampagne,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Adding dramatic pauses with Gemini AI...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SandText
                                )
                            }
                        }

                        if (selectedProject != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            ObsidianOutlineButton(
                                text = "Save Settings to \"${selectedProject.title.take(18)}\"",
                                icon = Icons.Outlined.Save,
                                onClick = { onSaveToProject(selectedProject, voiceText, pitch, rate) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
