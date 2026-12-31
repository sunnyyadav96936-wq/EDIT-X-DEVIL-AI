package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ModeComment
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ReelProject
import com.example.data.model.ReelScene
import com.example.data.model.buildShareablePackText
import com.example.ui.components.GoldGradientButton
import com.example.ui.components.ObsidianGoldCard
import com.example.ui.components.ObsidianOutlineButton
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldRich
import com.example.ui.theme.GoldTintContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianGoldBorderBrush
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SandText
import kotlinx.coroutines.delay

@Composable
fun ReelPreviewScreen(
    project: ReelProject,
    onSpeakText: (text: String, language: String, pitch: Float, rate: Float) -> Unit,
    onStopVoice: () -> Unit,
    onEditProject: () -> Unit,
    onOpenInstagramReview: () -> Unit,
    onCopyToast: (String) -> Unit,
    onBackClick: () -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val sceneList = remember(project.scenes) {
        project.scenes.ifEmpty {
            listOf(
                ReelScene(
                    sceneNumber = 1,
                    timeRange = "0-5s",
                    durationSec = 5,
                    visualDirection = "Full-screen vertical 9:16 video background",
                    onScreenText = project.hook,
                    voiceLine = project.voiceoverText,
                    editCue = "Dramatic gold title reveal"
                )
            )
        }
    }

    var currentIndex by remember(project.id) { mutableIntStateOf(0) }
    var isPlaying by remember(project.id) { mutableStateOf(false) }
    var showSafeZone by remember { mutableStateOf(true) }

    val activeScene = sceneList[currentIndex.coerceIn(0, sceneList.lastIndex)]

    LaunchedEffect(isPlaying, currentIndex, sceneList.size) {
        if (isPlaying) {
            val waitMs = (activeScene.durationSec.coerceIn(2, 10) * 1000L)
            delay(waitMs)
            if (currentIndex < sceneList.lastIndex) {
                currentIndex += 1
            } else {
                isPlaying = false
                currentIndex = 0
            }
        }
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
                    title = "9:16 Reel Preview",
                    subtitle = project.title,
                    onBackClick = {
                        onStopVoice()
                        onBackClick()
                    },
                    actions = {
                        IconButton(onClick = onEditProject) {
                            Icon(
                                imageVector = Icons.Outlined.EditNote,
                                contentDescription = stringResource(R.string.cd_edit_reel),
                                tint = GoldChampagne,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                )
            }

            // Authentic Vertical 9:16 Phone Preview Frame
            item {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .widthIn(max = 310.dp)
                            .fillMaxWidth(0.82f)
                            .aspectRatio(9f / 16f)
                            .clip(RoundedCornerShape(28.dp))
                            .border(1.5.dp, ObsidianGoldBorderBrush, RoundedCornerShape(28.dp))
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        ObsidianElevated,
                                        ObsidianVoid,
                                        ObsidianBlack
                                    )
                                )
                            )
                            .clickable { isPlaying = !isPlaying }
                            .testTag("reel_preview_canvas")
                    ) {
                        // Ambient radial gold glow behind active scene
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            GoldRich.copy(alpha = if (isPlaying) 0.24f else 0.14f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )

                        // Top Progress Bars across scenes
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 12.dp)
                                .align(Alignment.TopCenter),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            sceneList.forEachIndexed { idx, _ ->
                                val progress = when {
                                    idx < currentIndex -> 1f
                                    idx == currentIndex && isPlaying -> 0.55f
                                    idx == currentIndex -> 0.35f
                                    else -> 0f
                                }
                                LinearProgressIndicator(
                                    progress = { progress },
                                    color = GoldChampagne,
                                    trackColor = IvoryText.copy(alpha = 0.22f),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            }
                        }

                        // Scene badge top-left
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(top = 26.dp, start = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StatusPill(
                                text = "SCENE ${activeScene.sceneNumber}/${sceneList.size}",
                                containerColor = ObsidianVoid.copy(alpha = 0.8f),
                                contentColor = GoldChampagne
                            )
                            StatusPill(
                                text = activeScene.timeRange,
                                containerColor = ObsidianVoid.copy(alpha = 0.72f),
                                contentColor = SandText,
                                borderColor = ObsidianBorder
                            )
                        }

                        // Main Kinetic Subtitle & Visual Cue
                        AnimatedContent(
                            targetState = activeScene,
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(horizontal = 24.dp),
                            label = "scene_transition"
                        ) { scene ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = scene.onScreenText.ifBlank { project.hook },
                                    style = when (project.captionStyle) {
                                        "Bold Viral" -> MaterialTheme.typography.headlineMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 0.4.sp
                                        )
                                        "Minimal Ivory" -> MaterialTheme.typography.titleLarge.copy(
                                            color = IvoryText,
                                            fontWeight = FontWeight.Medium
                                        )
                                        else -> MaterialTheme.typography.headlineMedium.copy(
                                            color = GoldChampagne
                                        )
                                    },
                                    color = if (project.captionStyle == "Minimal Ivory") IvoryText else GoldChampagne,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = ObsidianVoid.copy(alpha = 0.68f),
                                    border = BorderStroke(1.dp, ObsidianBorder)
                                ) {
                                    Text(
                                        text = scene.visualDirection,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SandText,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                                if (scene.editCue.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "SFX / EDIT: ${scene.editCue}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = GoldPrimary.copy(alpha = 0.9f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        // Optional Instagram Reels Safe-Zone Overlay
                        if (showSafeZone) {
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(end = 12.dp, bottom = 74.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Outlined.FavoriteBorder, contentDescription = null, tint = IvoryText.copy(alpha = 0.45f), modifier = Modifier.size(22.dp))
                                Icon(Icons.Outlined.ModeComment, contentDescription = null, tint = IvoryText.copy(alpha = 0.45f), modifier = Modifier.size(22.dp))
                                Icon(Icons.Outlined.Share, contentDescription = null, tint = IvoryText.copy(alpha = 0.45f), modifier = Modifier.size(22.dp))
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(start = 14.dp, end = 64.dp, bottom = 16.dp)
                            ) {
                                Text(
                                    text = "@editxdevil",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = IvoryText.copy(alpha = 0.65f)
                                )
                                Text(
                                    text = project.caption.take(70),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SandText.copy(alpha = 0.55f),
                                    maxLines = 2
                                )
                            }
                        }

                        // Center tap hint indicator when paused
                        if (!isPlaying) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(14.dp)
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(GoldTintContainer.copy(alpha = 0.9f))
                                    .border(1.dp, GoldPrimary, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.PlayArrow,
                                    contentDescription = stringResource(R.string.cd_play_pause),
                                    tint = GoldChampagne,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Playback Controls
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        GoldGradientButton(
                            text = if (isPlaying) "Pause Preview" else "Play Storyboard",
                            icon = if (isPlaying) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                            onClick = { isPlaying = !isPlaying },
                            testTag = "preview_play_toggle_button",
                            modifier = Modifier.weight(1f)
                        )
                        ObsidianOutlineButton(
                            text = "Speak VO",
                            icon = Icons.Outlined.VolumeUp,
                            onClick = {
                                val textToSpeak = activeScene.voiceLine.ifBlank { project.voiceoverText }
                                onSpeakText(textToSpeak, project.language, project.voicePitch, project.voiceRate)
                            },
                            testTag = "preview_speak_vo_button"
                        )
                    }
                }
            }

            // Scene Scrubber Pills + Safe Zone toggle
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    ObsidianGoldCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Visibility, contentDescription = null, tint = GoldChampagne, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "9:16 Safe-Zone Guide",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = IvoryText
                                )
                            }
                            Switch(
                                checked = showSafeZone,
                                onCheckedChange = { showSafeZone = it },
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = ObsidianVoid,
                                    checkedTrackColor = GoldPrimary
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            sceneList.forEachIndexed { idx, s ->
                                val selected = idx == currentIndex
                                Surface(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            currentIndex = idx
                                            isPlaying = false
                                        },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) GoldTintContainer else ObsidianElevated,
                                    border = BorderStroke(
                                        1.dp,
                                        if (selected) GoldPrimary else ObsidianBorder
                                    )
                                ) {
                                    Text(
                                        text = "S${s.sceneNumber}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (selected) GoldChampagne else SandText,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.padding(vertical = 12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Copy & Share Actions
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ObsidianOutlineButton(
                            text = "Copy Full Script",
                            icon = Icons.Outlined.ContentCopy,
                            onClick = {
                                clipboard.setText(AnnotatedString(buildShareablePackText(project)))
                                onCopyToast("Full Reel script copied")
                            },
                            modifier = Modifier.weight(1f)
                        )
                        ObsidianOutlineButton(
                            text = "Copy Caption",
                            icon = Icons.Outlined.ContentCopy,
                            onClick = {
                                clipboard.setText(AnnotatedString("${project.caption}\n\n${project.hashtags}"))
                                onCopyToast("Caption & hashtags copied")
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    ObsidianOutlineButton(
                        text = "Share Reel Pack (Android Share Sheet)",
                        icon = Icons.Outlined.Share,
                        onClick = {
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, project.title)
                                putExtra(Intent.EXTRA_TEXT, buildShareablePackText(project))
                            }
                            context.startActivity(Intent.createChooser(sendIntent, "Share Reel Pack"))
                        },
                        testTag = "preview_share_pack_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                    GoldGradientButton(
                        text = "Review Before Instagram Posting",
                        icon = Icons.Outlined.Public,
                        onClick = onOpenInstagramReview,
                        testTag = "preview_send_to_ig_review_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
