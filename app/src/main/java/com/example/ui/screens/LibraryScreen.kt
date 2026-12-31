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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DriveFileRenameOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.ReelProject
import com.example.ui.components.DeleteConfirmDialog
import com.example.ui.components.GoldGradientButton
import com.example.ui.components.ObsidianGoldCard
import com.example.ui.components.ObsidianOutlineButton
import com.example.ui.components.RenameProjectDialog
import com.example.ui.components.SelectableGoldChip
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioTopBar
import com.example.ui.components.studioTextFieldColors
import com.example.ui.theme.DevilCrimson
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.GoldTintContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.SandText
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun LibraryScreen(
    projects: List<ReelProject>,
    onCreateNewReel: () -> Unit,
    onPreviewProject: (Long) -> Unit,
    onEditProject: (Long) -> Unit,
    onReviewProject: (Long) -> Unit,
    onRenameProject: (Long, String) -> Unit,
    onDeleteProject: (Long) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var filterLanguage by remember { mutableStateOf("All") }
    var renameTarget by remember { mutableStateOf<ReelProject?>(null) }
    var deleteTarget by remember { mutableStateOf<ReelProject?>(null) }

    val filteredProjects by remember(projects, searchQuery, filterLanguage) {
        derivedStateOf {
            projects.filter { p ->
                val matchesLang = filterLanguage == "All" || p.language.equals(filterLanguage, ignoreCase = true)
                val q = searchQuery.trim().lowercase()
                val matchesQuery = q.isEmpty() ||
                    p.title.lowercase().contains(q) ||
                    p.hook.lowercase().contains(q) ||
                    p.niche.lowercase().contains(q) ||
                    p.topic.lowercase().contains(q)
                matchesLang && matchesQuery
            }
        }
    }

    val dateFormatter = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()) }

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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                StudioTopBar(
                    title = "My Reel Library",
                    subtitle = "${projects.size} saved locally • persists after restart"
                )
            }

            if (projects.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        val previewPainter = if (LocalInspectionMode.current) {
                            painterResource(R.drawable.img_empty_reels)
                        } else {
                            null
                        }
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                                .clip(RoundedCornerShape(22.dp))
                                .border(1.dp, ObsidianBorder, RoundedCornerShape(22.dp))
                                .background(ObsidianCard)
                        ) {
                            AsyncImage(
                                model = R.drawable.img_empty_reels,
                                contentDescription = stringResource(R.string.cd_empty_reels),
                                placeholder = previewPainter,
                                error = previewPainter,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "Your Vault Is Empty",
                            style = MaterialTheme.typography.headlineMedium,
                            color = IvoryText
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Every Reel script, hook, scene plan, and deep voiceover you generate is automatically saved locally here on your phone.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SandText,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        GoldGradientButton(
                            text = "Create First Viral Reel",
                            icon = Icons.Outlined.AutoAwesome,
                            onClick = onCreateNewReel,
                            testTag = "empty_library_create_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            } else {
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search title, hook, niche...") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Search,
                                    contentDescription = null,
                                    tint = GoldChampagne
                                )
                            },
                            singleLine = true,
                            colors = studioTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("library_search_input")
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("All", "Hinglish", "Hindi").forEach { lang ->
                                SelectableGoldChip(
                                    label = lang,
                                    selected = filterLanguage == lang,
                                    onClick = { filterLanguage = lang }
                                )
                            }
                        }
                    }
                }

                if (filteredProjects.isEmpty()) {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            ObsidianGoldCard {
                                Text(
                                    text = "No matching Reels",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IvoryText
                                )
                                Text(
                                    text = "Try clearing your search or switching the language filter.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SandText
                                )
                            }
                        }
                    }
                } else {
                    items(filteredProjects, key = { it.id }) { project ->
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .clickable { onPreviewProject(project.id) }
                                    .testTag("library_project_card_${project.id}"),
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
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            StatusPill(
                                                text = project.language.uppercase(),
                                                containerColor = GoldTintContainer,
                                                contentColor = GoldChampagne
                                            )
                                            StatusPill(
                                                text = "${project.durationSeconds}S • ${project.scenes.size} SCENES",
                                                containerColor = ObsidianElevated,
                                                contentColor = SandText,
                                                borderColor = ObsidianBorder
                                            )
                                        }
                                        if (project.isApprovedForPublish) {
                                            StatusPill(
                                                text = "IG READY",
                                                containerColor = EmeraldDark,
                                                contentColor = EmeraldReady,
                                                borderColor = EmeraldReady.copy(alpha = 0.4f)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = project.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = IvoryText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "${project.niche} • Updated ${dateFormatter.format(Date(project.updatedAt))}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = SandText
                                            )
                                        }
                                        IconButton(
                                            onClick = { renameTarget = project },
                                            modifier = Modifier.testTag("rename_button_${project.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.DriveFileRenameOutline,
                                                contentDescription = stringResource(R.string.cd_rename_project),
                                                tint = GoldChampagne,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { deleteTarget = project },
                                            modifier = Modifier.testTag("delete_button_${project.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.DeleteOutline,
                                                contentDescription = stringResource(R.string.cd_delete_project),
                                                tint = DevilCrimson,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = project.hook,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SandText,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )

                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        GoldGradientButton(
                                            text = "Preview",
                                            icon = Icons.Outlined.PlayArrow,
                                            onClick = { onPreviewProject(project.id) },
                                            modifier = Modifier.weight(1f),
                                            testTag = "preview_button_${project.id}"
                                        )
                                        ObsidianOutlineButton(
                                            text = "Edit",
                                            icon = Icons.Outlined.EditNote,
                                            onClick = { onEditProject(project.id) },
                                            modifier = Modifier.weight(1f),
                                            testTag = "edit_button_${project.id}"
                                        )
                                        IconButton(
                                            onClick = { onReviewProject(project.id) },
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(ObsidianElevated)
                                                .border(1.dp, ObsidianBorder, RoundedCornerShape(14.dp))
                                                .testTag("review_button_${project.id}")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Outlined.Public,
                                                contentDescription = "Instagram Review",
                                                tint = if (project.isApprovedForPublish) EmeraldReady else GoldChampagne,
                                                modifier = Modifier.size(20.dp)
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

    renameTarget?.let { target ->
        RenameProjectDialog(
            initialTitle = target.title,
            onDismiss = { renameTarget = null },
            onConfirm = { newTitle ->
                onRenameProject(target.id, newTitle)
                renameTarget = null
            }
        )
    }

    deleteTarget?.let { target ->
        DeleteConfirmDialog(
            projectTitle = target.title,
            onDismiss = { deleteTarget = null },
            onConfirm = {
                onDeleteProject(target.id)
                deleteTarget = null
            }
        )
    }
}
