package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GeneratedReelPackage
import com.example.data.model.ReelCatalog
import com.example.ui.GeneratorFormState
import com.example.ui.GeneratorUiState
import com.example.ui.components.AiNoticeBanner
import com.example.ui.components.ErrorBanner
import com.example.ui.components.GoldGradientButton
import com.example.ui.components.ObsidianGoldCard
import com.example.ui.components.ObsidianOutlineButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.SelectableGoldChip
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioTopBar
import com.example.ui.components.studioTextFieldColors
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldTintContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.SandText

@Composable
fun ScriptGeneratorScreen(
    form: GeneratorFormState,
    uiState: GeneratorUiState,
    onTopicChange: (String) -> Unit,
    onLanguageChange: (String) -> Unit,
    onNicheChange: (String) -> Unit,
    onToneChange: (String) -> Unit,
    onDurationChange: (Int) -> Unit,
    onCustomAngleChange: (String) -> Unit,
    onGenerateClick: () -> Unit,
    onDismissError: () -> Unit,
    onCreateOfflineDraft: () -> Unit,
    onOpenPreview: (Long) -> Unit,
    onOpenEditor: (Long) -> Unit,
    onOpenPublishReview: (Long) -> Unit,
    onSpeakVoiceover: (String, String) -> Unit,
    onCopyToast: (String) -> Unit,
    onBackClick: (() -> Unit)? = null
) {
    val clipboardManager = LocalClipboardManager.current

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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                StudioTopBar(
                    title = "AI Reel Generator",
                    subtitle = "Hindi & Hinglish scripts • 9:16 scene plans",
                    onBackClick = onBackClick,
                    actions = {
                        StatusPill(
                            text = "9:16",
                            containerColor = GoldTintContainer,
                            contentColor = GoldChampagne
                        )
                    }
                )
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    AiNoticeBanner()
                }
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ObsidianGoldCard(highlightBorder = true) {
                        Text(
                            text = "Reel Concept",
                            style = MaterialTheme.typography.titleMedium,
                            color = GoldChampagne
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = form.topic,
                            onValueChange = onTopicChange,
                            label = { Text("What is your Reel about?") },
                            placeholder = { Text("e.g., Dark truth about discipline & consistency") },
                            minLines = 2,
                            maxLines = 4,
                            colors = studioTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("generator_topic_input")
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "QUICK IDEAS",
                            style = MaterialTheme.typography.labelSmall,
                            color = SandText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ReelCatalog.quickTopicPrompts) { idea ->
                                SelectableGoldChip(
                                    label = idea,
                                    selected = form.topic == idea,
                                    onClick = { onTopicChange(idea) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "LANGUAGE",
                            style = MaterialTheme.typography.labelSmall,
                            color = SandText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ReelCatalog.languages.forEach { lang ->
                                SelectableGoldChip(
                                    label = if (lang == "Hindi") "Hindi (देवनागरी)" else "Hinglish",
                                    selected = form.language == lang,
                                    onClick = { onLanguageChange(lang) },
                                    testTag = "lang_chip_${lang.lowercase()}",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "NICHE",
                            style = MaterialTheme.typography.labelSmall,
                            color = SandText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ReelCatalog.niches) { niche ->
                                SelectableGoldChip(
                                    label = niche,
                                    selected = form.niche == niche,
                                    onClick = { onNicheChange(niche) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "VOICE & DELIVERY TONE",
                            style = MaterialTheme.typography.labelSmall,
                            color = SandText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ReelCatalog.tones) { tone ->
                                SelectableGoldChip(
                                    label = tone,
                                    selected = form.tone == tone,
                                    onClick = { onToneChange(tone) }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "DURATION (9:16 REEL)",
                            style = MaterialTheme.typography.labelSmall,
                            color = SandText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ReelCatalog.durations.forEach { sec ->
                                SelectableGoldChip(
                                    label = "${sec}s",
                                    selected = form.durationSeconds == sec,
                                    onClick = { onDurationChange(sec) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))
                        OutlinedTextField(
                            value = form.customAngle,
                            onValueChange = onCustomAngleChange,
                            label = { Text("Optional twist or audience note") },
                            placeholder = { Text("e.g., Target college students, dramatic ending") },
                            singleLine = true,
                            colors = studioTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(18.dp))
                        GoldGradientButton(
                            text = if (uiState is GeneratorUiState.Loading) "Generating..." else "Generate Viral Reel Package",
                            icon = Icons.Outlined.AutoAwesome,
                            enabled = uiState !is GeneratorUiState.Loading,
                            onClick = onGenerateClick,
                            testTag = "generate_reel_button",
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        ObsidianOutlineButton(
                            text = "Create Blank Offline Draft",
                            icon = Icons.Outlined.NoteAdd,
                            onClick = onCreateOfflineDraft,
                            testTag = "create_offline_draft_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Loading State
            item {
                AnimatedVisibility(visible = uiState is GeneratorUiState.Loading) {
                    if (uiState is GeneratorUiState.Loading) {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            ObsidianGoldCard(highlightBorder = true) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    CircularProgressIndicator(
                                        color = GoldChampagne,
                                        trackColor = ObsidianElevated,
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column {
                                        Text(
                                            text = "Directing your Reel...",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = GoldChampagne
                                        )
                                        Text(
                                            text = uiState.stepMessage,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = SandText
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Error State
            if (uiState is GeneratorUiState.Error) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        ErrorBanner(
                            message = uiState.message,
                            onRetry = onGenerateClick,
                            onDismiss = onDismissError
                        )
                    }
                }
            }

            // Generated Output
            if (uiState is GeneratorUiState.Success) {
                item {
                    GeneratedReelResultSection(
                        pkg = uiState.generated,
                        savedProjectId = uiState.savedProjectId,
                        onCopy = { label, text ->
                            clipboardManager.setText(AnnotatedString(text))
                            onCopyToast("$label copied")
                        },
                        onSpeakVoiceover = {
                            onSpeakVoiceover(uiState.generated.voiceoverText, uiState.generated.language)
                        },
                        onOpenPreview = { uiState.savedProjectId?.let(onOpenPreview) },
                        onOpenEditor = { uiState.savedProjectId?.let(onOpenEditor) },
                        onOpenPublishReview = { uiState.savedProjectId?.let(onOpenPublishReview) }
                    )
                }
            }
        }
    }
}

@Composable
private fun GeneratedReelResultSection(
    pkg: GeneratedReelPackage,
    savedProjectId: Long?,
    onCopy: (String, String) -> Unit,
    onSpeakVoiceover: () -> Unit,
    onOpenPreview: () -> Unit,
    onOpenEditor: () -> Unit,
    onOpenPublishReview: () -> Unit
) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SectionHeader(
            title = pkg.title,
            subtitle = "${pkg.language} • ${pkg.niche} • ${pkg.durationSeconds}s • 9:16"
        )

        StatusPill(
            text = "AUTO-SAVED TO MY REEL LIBRARY",
            containerColor = EmeraldDark,
            contentColor = EmeraldReady,
            borderColor = EmeraldReady.copy(alpha = 0.4f)
        )

        if (savedProjectId != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GoldGradientButton(
                    text = "Preview 9:16",
                    icon = Icons.Outlined.PlayArrow,
                    onClick = onOpenPreview,
                    testTag = "open_generated_preview_button",
                    modifier = Modifier.weight(1f)
                )
                ObsidianOutlineButton(
                    text = "Edit Scenes",
                    icon = Icons.Outlined.EditNote,
                    onClick = onOpenEditor,
                    testTag = "open_generated_editor_button",
                    modifier = Modifier.weight(1f)
                )
            }
            ObsidianOutlineButton(
                text = "Send to Instagram Review Checklist",
                icon = Icons.Outlined.Public,
                onClick = onOpenPublishReview,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Hook Card
        CopyableSectionCard(
            badge = "VIRAL HOOK (0-2s)",
            content = pkg.hook,
            onCopy = { onCopy("Hook", pkg.hook) }
        )

        // Deep Male Voiceover Card
        ObsidianGoldCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StatusPill(text = "DEEP MALE VOICEOVER")
                Row {
                    IconButton(onClick = onSpeakVoiceover) {
                        Icon(
                            imageVector = Icons.Outlined.VolumeUp,
                            contentDescription = "Listen to voiceover",
                            tint = GoldChampagne,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(onClick = { onCopy("Voiceover", pkg.voiceoverText) }) {
                        Icon(
                            imageVector = Icons.Outlined.ContentCopy,
                            contentDescription = stringResource(R.string.cd_copy_text),
                            tint = SandText,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = pkg.voiceoverText,
                style = MaterialTheme.typography.bodyLarge,
                color = IvoryText
            )
        }

        // Scene-by-Scene Plan
        Text(
            text = "Scene-by-Scene Plan (${pkg.scenes.size} Scenes)",
            style = MaterialTheme.typography.titleMedium,
            color = GoldChampagne
        )
        pkg.scenes.forEach { scene ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = ObsidianCard,
                border = BorderStroke(1.dp, ObsidianBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SCENE ${scene.sceneNumber}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = GoldChampagne
                        )
                        StatusPill(
                            text = scene.timeRange,
                            containerColor = ObsidianElevated,
                            contentColor = SandText,
                            borderColor = ObsidianBorder
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = scene.visualDirection,
                        style = MaterialTheme.typography.bodyMedium,
                        color = IvoryText
                    )
                    if (scene.onScreenText.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "On-Screen: \"${scene.onScreenText}\"",
                            style = MaterialTheme.typography.titleSmall,
                            color = GoldPrimary
                        )
                    }
                    if (scene.voiceLine.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "VO: ${scene.voiceLine}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SandText
                        )
                    }
                    if (scene.editCue.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Edit/SFX: ${scene.editCue}",
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldChampagne.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        // Caption + Hashtags Card
        CopyableSectionCard(
            badge = "CAPTION & HASHTAGS",
            content = "${pkg.caption}\n\n${pkg.hashtags}",
            onCopy = { onCopy("Caption & Hashtags", "${pkg.caption}\n\n${pkg.hashtags}") }
        )
    }
}

@Composable
private fun CopyableSectionCard(
    badge: String,
    content: String,
    onCopy: () -> Unit
) {
    ObsidianGoldCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            StatusPill(text = badge)
            IconButton(
                onClick = onCopy,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.ContentCopy,
                    contentDescription = stringResource(R.string.cd_copy_text),
                    tint = GoldChampagne,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = content,
            style = MaterialTheme.typography.bodyLarge,
            color = IvoryText
        )
    }
}
