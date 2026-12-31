package com.example.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.ReelCatalog
import com.example.data.model.ReelProject
import com.example.data.model.ReelScene
import com.example.ui.components.GoldGradientButton
import com.example.ui.components.ObsidianGoldCard
import com.example.ui.components.ObsidianOutlineButton
import com.example.ui.components.SelectableGoldChip
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioTopBar
import com.example.ui.components.studioTextFieldColors
import com.example.ui.theme.DevilCrimson
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.SandText

@Composable
fun ReelEditorScreen(
    project: ReelProject,
    onSaveProject: (ReelProject) -> Unit,
    onSaveAndPreview: (ReelProject) -> Unit,
    onBackClick: () -> Unit
) {
    var title by remember(project.id) { mutableStateOf(project.title) }
    var language by remember(project.id) { mutableStateOf(project.language) }
    var hook by remember(project.id) { mutableStateOf(project.hook) }
    var voiceoverText by remember(project.id) { mutableStateOf(project.voiceoverText) }
    var caption by remember(project.id) { mutableStateOf(project.caption) }
    var hashtags by remember(project.id) { mutableStateOf(project.hashtags) }
    var captionStyle by remember(project.id) { mutableStateOf(project.captionStyle) }

    val scenes = remember(project.id) {
        mutableStateListOf<ReelScene>().apply { addAll(project.scenes) }
    }

    fun buildUpdatedProject(): ReelProject {
        var cursor = 0
        val normalizedScenes = scenes.mapIndexed { idx, s ->
            val dur = s.durationSec.coerceAtLeast(1)
            val range = "${cursor}-${cursor + dur}s"
            cursor += dur
            s.copy(sceneNumber = idx + 1, timeRange = range, durationSec = dur)
        }
        val totalDuration = normalizedScenes.sumOf { it.durationSec }.coerceAtLeast(project.durationSeconds)
        return project.copy(
            title = title.trim().ifBlank { project.title },
            language = language,
            hook = hook,
            voiceoverText = voiceoverText,
            caption = caption,
            hashtags = hashtags,
            captionStyle = captionStyle,
            scenes = normalizedScenes,
            durationSeconds = totalDuration
        )
    }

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
                    title = "Reel Editor",
                    subtitle = "9:16 storyboard & caption editor",
                    onBackClick = onBackClick,
                    actions = {
                        StatusPill(text = "${scenes.sumOf { it.durationSec }}S")
                    }
                )
            }

            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    ObsidianGoldCard(highlightBorder = true) {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text("Project Title") },
                            singleLine = true,
                            colors = studioTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("editor_title_input")
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("LANGUAGE", style = MaterialTheme.typography.labelSmall, color = SandText)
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
                        Spacer(modifier = Modifier.height(12.dp))
                        Text("9:16 CAPTION STYLE PRESET", style = MaterialTheme.typography.labelSmall, color = SandText)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ReelCatalog.captionStyles.forEach { style ->
                                SelectableGoldChip(
                                    label = style.substringBefore(" "),
                                    selected = captionStyle == style,
                                    onClick = { captionStyle = style },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    ObsidianGoldCard {
                        Text("Hook & Voiceover", style = MaterialTheme.typography.titleMedium, color = GoldChampagne)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = hook,
                            onValueChange = { hook = it },
                            label = { Text("Opening Hook (0-2s)") },
                            minLines = 2,
                            colors = studioTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = voiceoverText,
                            onValueChange = { voiceoverText = it },
                            label = { Text("Full Deep Male Voiceover") },
                            minLines = 3,
                            maxLines = 8,
                            colors = studioTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = caption,
                            onValueChange = { caption = it },
                            label = { Text("Instagram Caption") },
                            minLines = 2,
                            colors = studioTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = hashtags,
                            onValueChange = { hashtags = it },
                            label = { Text("Hashtags") },
                            minLines = 2,
                            colors = studioTextFieldColors(),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Scene-by-Scene Timeline (${scenes.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = IvoryText
                    )
                    ObsidianOutlineButton(
                        text = "Add Scene",
                        icon = Icons.Outlined.Add,
                        onClick = {
                            val nextIdx = scenes.size + 1
                            scenes.add(
                                ReelScene(
                                    sceneNumber = nextIdx,
                                    timeRange = "",
                                    durationSec = 4,
                                    visualDirection = "Describe your 9:16 shot or B-roll clip.",
                                    onScreenText = "Bold caption",
                                    voiceLine = "",
                                    editCue = "Quick cut + subtle gold flash"
                                )
                            )
                        },
                        testTag = "editor_add_scene_button"
                    )
                }
            }

            itemsIndexed(scenes) { index, scene ->
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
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
                                StatusPill(text = "SCENE ${index + 1} • ${scene.durationSec}S")
                                if (scenes.size > 1) {
                                    IconButton(
                                        onClick = { scenes.removeAt(index) }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.DeleteOutline,
                                            contentDescription = "Remove scene",
                                            tint = DevilCrimson,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            OutlinedTextField(
                                value = scene.visualDirection,
                                onValueChange = { scenes[index] = scene.copy(visualDirection = it) },
                                label = { Text("Visual Shot Direction (9:16)") },
                                minLines = 2,
                                colors = studioTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = scene.onScreenText,
                                onValueChange = { scenes[index] = scene.copy(onScreenText = it) },
                                label = { Text("On-Screen Subtitle Overlay") },
                                singleLine = true,
                                colors = studioTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = scene.voiceLine,
                                onValueChange = { scenes[index] = scene.copy(voiceLine = it) },
                                label = { Text("Spoken Line") },
                                colors = studioTextFieldColors(),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = scene.editCue,
                                    onValueChange = { scenes[index] = scene.copy(editCue = it) },
                                    label = { Text("Edit / SFX Cue") },
                                    singleLine = true,
                                    colors = studioTextFieldColors(),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = scene.durationSec.toString(),
                                    onValueChange = { raw ->
                                        val parsed = raw.filter { it.isDigit() }.toIntOrNull()
                                        if (parsed != null) {
                                            scenes[index] = scene.copy(durationSec = parsed.coerceIn(1, 30))
                                        }
                                    },
                                    label = { Text("Sec") },
                                    singleLine = true,
                                    colors = studioTextFieldColors(),
                                    modifier = Modifier.width(74.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ObsidianOutlineButton(
                        text = "Save Locally",
                        icon = Icons.Outlined.Save,
                        onClick = { onSaveProject(buildUpdatedProject()) },
                        testTag = "editor_save_button",
                        modifier = Modifier.weight(1f)
                    )
                    GoldGradientButton(
                        text = "Save & Preview",
                        icon = Icons.Outlined.PlayArrow,
                        onClick = { onSaveAndPreview(buildUpdatedProject()) },
                        testTag = "editor_save_preview_button",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}
