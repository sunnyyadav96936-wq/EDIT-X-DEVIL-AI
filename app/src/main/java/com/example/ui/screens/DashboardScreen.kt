package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.MovieCreation
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ReelProject
import com.example.ui.components.GoldGradientButton
import com.example.ui.components.ObsidianGoldCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioBannerImage
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.AmberViral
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
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SandText

@Composable
fun DashboardScreen(
    projects: List<ReelProject>,
    onOpenReelGenerator: () -> Unit,
    onOpenTrendingTopics: () -> Unit,
    onOpenScriptGenerator: () -> Unit,
    onOpenVoiceStudio: () -> Unit,
    onOpenReelEditor: () -> Unit,
    onOpenLibrary: () -> Unit,
    onOpenInstagramPublish: () -> Unit,
    onPreviewProject: (Long) -> Unit
) {
    val approvedCount = projects.count { it.isApprovedForPublish }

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
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                StudioTopBar(
                    title = stringResource(R.string.brand_title),
                    subtitle = stringResource(R.string.brand_tagline),
                    showBrandLogo = true
                )
            }

            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    StudioBannerImage(
                        imageRes = R.drawable.img_studio_hero,
                        contentDescription = stringResource(R.string.cd_hero_banner),
                        aspectRatio = 16f / 9.2f
                    ) {
                        StatusPill(
                            text = "9:16 VERTICAL STUDIO",
                            containerColor = ObsidianVoid.copy(alpha = 0.72f),
                            contentColor = GoldChampagne,
                            borderColor = GoldPrimary.copy(alpha = 0.55f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Turn Ideas Into\nViral Reels.",
                            style = MaterialTheme.typography.headlineLarge,
                            color = IvoryText
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Hindi & Hinglish hooks, deep voiceover & scene plans — saved locally on your phone.",
                            style = MaterialTheme.typography.bodySmall,
                            color = SandText,
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        GoldGradientButton(
                            text = "Create Viral Reel",
                            icon = Icons.Outlined.AutoAwesome,
                            onClick = onOpenReelGenerator,
                            testTag = "hero_create_reel_button"
                        )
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
                    QuickStatPill(
                        label = "SAVED REELS",
                        value = "${projects.size}",
                        accentColor = GoldChampagne,
                        modifier = Modifier.weight(1f)
                    )
                    QuickStatPill(
                        label = "IG REVIEWED",
                        value = "$approvedCount",
                        accentColor = EmeraldReady,
                        modifier = Modifier.weight(1f)
                    )
                    QuickStatPill(
                        label = "FORMAT",
                        value = "9:16",
                        accentColor = AmberViral,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SectionHeader(
                        title = "Studio Modules",
                        subtitle = "Everything built for beginner-friendly Reel creation"
                    )
                }
            }

            // 1. Featured AI Reel Generator
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    ObsidianGoldCard(
                        highlightBorder = true,
                        onClick = onOpenReelGenerator,
                        modifier = Modifier.testTag("module_ai_reel_generator")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(GoldTintContainer)
                                    .border(1.dp, GoldPrimary.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MovieCreation,
                                    contentDescription = null,
                                    tint = GoldChampagne,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "1. AI Reel Generator",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = IvoryText
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    StatusPill(
                                        text = "CORE",
                                        containerColor = GoldTintContainer,
                                        contentColor = GoldChampagne
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "Full Hindi/Hinglish script, hook, 9:16 scene plan, caption, hashtags & deep voiceover.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SandText
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = GoldPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // 2 & 3: Trending Topics + Script Generator
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardTileCard(
                        numberLabel = "02",
                        title = "Trending Topics",
                        description = "Fresh viral Hindi & Hinglish Reel ideas by niche.",
                        icon = Icons.Outlined.TrendingUp,
                        badge = "HOT",
                        badgeColor = AmberViral,
                        onClick = onOpenTrendingTopics,
                        testTag = "module_trending_topics",
                        modifier = Modifier.weight(1f)
                    )
                    DashboardTileCard(
                        numberLabel = "03",
                        title = "Script Generator",
                        description = "Hooks, CTAs, captions & hashtags fast.",
                        icon = Icons.Outlined.Description,
                        badge = "HINDI+",
                        badgeColor = GoldChampagne,
                        onClick = onOpenScriptGenerator,
                        testTag = "module_script_generator",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 4 & 5: AI Voice Studio + Reel Editor
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardTileCard(
                        numberLabel = "04",
                        title = "AI Voice Studio",
                        description = "Deep male pitch, live TTS preview & AI polish.",
                        icon = Icons.Outlined.GraphicEq,
                        badge = "FREE TTS",
                        badgeColor = EmeraldReady,
                        onClick = onOpenVoiceStudio,
                        testTag = "module_voice_studio",
                        modifier = Modifier.weight(1f)
                    )
                    DashboardTileCard(
                        numberLabel = "05",
                        title = "Reel Editor",
                        description = "Edit scenes, captions & 9:16 safe-zone overlays.",
                        icon = Icons.Outlined.EditNote,
                        badge = "9:16",
                        badgeColor = GoldPrimary,
                        onClick = onOpenReelEditor,
                        testTag = "module_reel_editor",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 6 & 7: My Reel Library + Instagram Publishing
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DashboardTileCard(
                        numberLabel = "06",
                        title = "My Reel Library",
                        description = "Local storage with rename, delete & preview.",
                        icon = Icons.Outlined.VideoLibrary,
                        badge = "${projects.size} SAVED",
                        badgeColor = GoldChampagne,
                        onClick = onOpenLibrary,
                        testTag = "module_my_reel_library",
                        modifier = Modifier.weight(1f)
                    )
                    DashboardTileCard(
                        numberLabel = "07",
                        title = "Instagram Publish",
                        description = "Safe review checklist. Auto-post disabled.",
                        icon = Icons.Outlined.Public,
                        badge = "SAFE",
                        badgeColor = EmeraldReady,
                        onClick = onOpenInstagramPublish,
                        testTag = "module_instagram_publish",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Recent saved projects strip
            if (projects.isNotEmpty()) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        SectionHeader(
                            title = "Recent Projects",
                            subtitle = "Stored locally on this device",
                            actionLabel = "VIEW ALL",
                            onActionClick = onOpenLibrary
                        )
                    }
                }
                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(projects.take(6), key = { it.id }) { project ->
                            Surface(
                                modifier = Modifier
                                    .width(235.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable { onPreviewProject(project.id) }
                                    .testTag("recent_project_card_${project.id}"),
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
                                        StatusPill(
                                            text = "${project.language.uppercase()} • ${project.durationSeconds}S",
                                            containerColor = ObsidianElevated,
                                            contentColor = GoldChampagne,
                                            borderColor = ObsidianBorder
                                        )
                                        if (project.isApprovedForPublish) {
                                            StatusPill(
                                                text = "READY",
                                                containerColor = EmeraldDark,
                                                contentColor = EmeraldReady,
                                                borderColor = EmeraldReady.copy(alpha = 0.4f)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = project.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = IvoryText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = project.hook,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SandText,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(GoldTintContainer),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.PlayArrow,
                                                contentDescription = null,
                                                tint = GoldChampagne,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Preview 9:16 Reel",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = GoldPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickStatPill(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, ObsidianBorder)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = accentColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = SandText,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun DashboardTileCard(
    numberLabel: String,
    title: String,
    description: String,
    icon: ImageVector,
    badge: String,
    badgeColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(18.dp),
        color = ObsidianCard,
        border = BorderStroke(1.dp, ObsidianBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(ObsidianElevated)
                        .border(1.dp, ObsidianBorder, RoundedCornerShape(12.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = badgeColor,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Text(
                    text = numberLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = SandText.copy(alpha = 0.6f)
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = IvoryText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = SandText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(10.dp))
            StatusPill(
                text = badge,
                containerColor = badgeColor.copy(alpha = 0.14f),
                contentColor = badgeColor,
                borderColor = badgeColor.copy(alpha = 0.35f)
            )
        }
    }
}
