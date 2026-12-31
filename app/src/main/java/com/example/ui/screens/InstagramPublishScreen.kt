package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ReelProject
import com.example.data.model.ReviewChecklist
import com.example.data.model.buildShareablePackText
import com.example.ui.components.GoldGradientButton
import com.example.ui.components.ObsidianGoldCard
import com.example.ui.components.ObsidianOutlineButton
import com.example.ui.components.SelectableGoldChip
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.AmberViral
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldReady
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianBorder
import com.example.ui.theme.ObsidianCard
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SandText

@Composable
fun InstagramPublishScreen(
    projects: List<ReelProject>,
    selectedProjectId: Long?,
    onSelectProject: (Long) -> Unit,
    onUpdateChecklist: (ReelProject, ReviewChecklist) -> Unit,
    onSetApproval: (ReelProject, Boolean) -> Unit,
    onOpenPreview: (Long) -> Unit,
    onCreateNewReel: () -> Unit,
    onCopyToast: (String) -> Unit,
    onBackClick: (() -> Unit)? = null
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val activeProject = projects.find { it.id == selectedProjectId } ?: projects.firstOrNull()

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
                    title = "Instagram Publishing",
                    subtitle = "Safe review-before-posting workflow",
                    onBackClick = onBackClick
                )
            }

            // Honest Integration Disabled & Security Banner
            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = AmberViral.copy(alpha = 0.1f),
                        border = BorderStroke(1.dp, AmberViral.copy(alpha = 0.55f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Lock,
                                    contentDescription = null,
                                    tint = AmberViral,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                StatusPill(
                                    text = stringResource(R.string.ig_disabled_badge),
                                    containerColor = AmberViral.copy(alpha = 0.2f),
                                    contentColor = AmberViral,
                                    borderColor = AmberViral.copy(alpha = 0.55f)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "Direct auto-posting to Instagram is intentionally disabled until an official Meta Instagram Graph API OAuth Business integration is configured.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = IvoryText
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.Security,
                                    contentDescription = null,
                                    tint = EmeraldReady,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.ig_no_password_notice),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldReady
                                )
                            }
                        }
                    }
                }
            }

            if (activeProject == null) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        ObsidianGoldCard {
                            Text(
                                text = "No Saved Reels To Review Yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldChampagne
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Generate or draft a Reel first so you can review its hook, caption, hashtags, and 9:16 safe zone before posting.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SandText
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            GoldGradientButton(
                                text = "Create Your First Reel",
                                icon = Icons.Outlined.Public,
                                onClick = onCreateNewReel,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            } else {
                // Project Switcher
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "SELECT REEL FOR REVIEW",
                            style = MaterialTheme.typography.labelSmall,
                            color = SandText
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(projects, key = { it.id }) { proj ->
                                SelectableGoldChip(
                                    label = proj.title.take(24),
                                    selected = proj.id == activeProject.id,
                                    onClick = { onSelectProject(proj.id) }
                                )
                            }
                        }
                    }
                }

                // Active Project Review Summary
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        ObsidianGoldCard(highlightBorder = activeProject.isApprovedForPublish) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(
                                    text = if (activeProject.isApprovedForPublish) "USER APPROVED • READY" else "REVIEW REQUIRED (${activeProject.reviewChecklist.completedCount}/5)",
                                    containerColor = if (activeProject.isApprovedForPublish) EmeraldDark else ObsidianElevated,
                                    contentColor = if (activeProject.isApprovedForPublish) EmeraldReady else GoldChampagne,
                                    borderColor = if (activeProject.isApprovedForPublish) EmeraldReady.copy(alpha = 0.5f) else ObsidianBorder
                                )
                                StatusPill(text = "${activeProject.durationSeconds}S • 9:16")
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = activeProject.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = IvoryText
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("HOOK", style = MaterialTheme.typography.labelSmall, color = GoldPrimary)
                            Text(activeProject.hook, style = MaterialTheme.typography.bodyMedium, color = IvoryText)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("CAPTION & HASHTAGS", style = MaterialTheme.typography.labelSmall, color = GoldPrimary)
                            Text(activeProject.caption, style = MaterialTheme.typography.bodyMedium, color = SandText)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(activeProject.hashtags, style = MaterialTheme.typography.labelMedium, color = GoldChampagne)
                            Spacer(modifier = Modifier.height(12.dp))
                            ObsidianOutlineButton(
                                text = "Inspect 9:16 Preview",
                                icon = Icons.Outlined.PlayArrow,
                                onClick = { onOpenPreview(activeProject.id) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // 5-Point User Approval Checklist
                item {
                    val cl = activeProject.reviewChecklist
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        ObsidianGoldCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Outlined.VerifiedUser,
                                    contentDescription = null,
                                    tint = GoldChampagne,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Mandatory Review Checklist",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IvoryText
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Nothing is ever posted or approved without your explicit confirmation.",
                                style = MaterialTheme.typography.bodySmall,
                                color = SandText
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            ChecklistRow(
                                label = "Opening 0-2s hook stops scrolling",
                                checked = cl.hookChecked,
                                onToggle = { onUpdateChecklist(activeProject, cl.copy(hookChecked = !cl.hookChecked)) }
                            )
                            ChecklistRow(
                                label = "Caption proofread & includes a clear CTA",
                                checked = cl.captionChecked,
                                onToggle = { onUpdateChecklist(activeProject, cl.copy(captionChecked = !cl.captionChecked)) }
                            )
                            ChecklistRow(
                                label = "Hashtags are relevant & not spammy",
                                checked = cl.hashtagsChecked,
                                onToggle = { onUpdateChecklist(activeProject, cl.copy(hashtagsChecked = !cl.hashtagsChecked)) }
                            )
                            ChecklistRow(
                                label = "Audio, clips & text are copyright-safe",
                                checked = cl.copyrightChecked,
                                onToggle = { onUpdateChecklist(activeProject, cl.copy(copyrightChecked = !cl.copyrightChecked)) }
                            )
                            ChecklistRow(
                                label = "On-screen text fits inside 9:16 safe zone",
                                checked = cl.safeZoneChecked,
                                onToggle = { onUpdateChecklist(activeProject, cl.copy(safeZoneChecked = !cl.safeZoneChecked)) }
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            GoldGradientButton(
                                text = if (activeProject.isApprovedForPublish) "Approved (Tap to Revoke)" else "Approve Reviewed Pack",
                                icon = Icons.Outlined.CheckCircle,
                                enabled = activeProject.isApprovedForPublish || cl.allChecked,
                                onClick = {
                                    onSetApproval(activeProject, !activeProject.isApprovedForPublish)
                                },
                                testTag = "ig_approve_button",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Honest Manual Handoff + Explicitly Disabled Auto-Post Button
                item {
                    Column(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ObsidianOutlineButton(
                                text = "Copy Caption",
                                icon = Icons.Outlined.ContentCopy,
                                onClick = {
                                    clipboard.setText(AnnotatedString("${activeProject.caption}\n\n${activeProject.hashtags}"))
                                    onCopyToast("Caption & hashtags copied for Instagram")
                                },
                                modifier = Modifier.weight(1f)
                            )
                            ObsidianOutlineButton(
                                text = "Share Pack",
                                icon = Icons.Outlined.Share,
                                onClick = {
                                    val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_SUBJECT, activeProject.title)
                                        putExtra(Intent.EXTRA_TEXT, buildShareablePackText(activeProject))
                                    }
                                    context.startActivity(Intent.createChooser(sendIntent, "Share Reviewed Reel Pack"))
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        // Intentionally disabled auto-post button — zero fake behavior!
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ig_auto_publish_disabled_card"),
                            shape = RoundedCornerShape(14.dp),
                            color = ObsidianCard,
                            border = BorderStroke(1.dp, ObsidianBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.Lock,
                                        contentDescription = null,
                                        tint = SandText.copy(alpha = 0.55f),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Auto-Publish to Instagram (Disabled)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = SandText.copy(alpha = 0.6f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Unavailable until Meta Graph API OAuth is officially configured. Use Copy or Share Pack above to post safely from Instagram.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SandText.copy(alpha = 0.55f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChecklistRow(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onToggle)
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            onCheckedChange = { onToggle() },
            colors = CheckboxDefaults.colors(
                checkedColor = GoldPrimary,
                checkmarkColor = ObsidianVoid,
                uncheckedColor = SandText
            )
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = if (checked) IvoryText else SandText,
            modifier = Modifier.weight(1f)
        )
    }
}
