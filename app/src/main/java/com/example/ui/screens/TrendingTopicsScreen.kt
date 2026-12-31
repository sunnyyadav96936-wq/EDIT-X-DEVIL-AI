package com.example.ui.screens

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.ReelCatalog
import com.example.data.model.TrendingTopic
import com.example.ui.TrendingUiState
import com.example.ui.components.AiNoticeBanner
import com.example.ui.components.ErrorBanner
import com.example.ui.components.GoldGradientButton
import com.example.ui.components.ObsidianGoldCard
import com.example.ui.components.ObsidianOutlineButton
import com.example.ui.components.SelectableGoldChip
import com.example.ui.components.StatusPill
import com.example.ui.components.StudioBannerImage
import com.example.ui.components.StudioTopBar
import com.example.ui.theme.AmberViral
import com.example.ui.theme.GoldChampagne
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldTintContainer
import com.example.ui.theme.IvoryText
import com.example.ui.theme.ObsidianBlack
import com.example.ui.theme.ObsidianElevated
import com.example.ui.theme.SandText

@Composable
fun TrendingTopicsScreen(
    selectedNiche: String,
    selectedLanguage: String,
    uiState: TrendingUiState,
    onNicheSelected: (String) -> Unit,
    onLanguageSelected: (String) -> Unit,
    onFetchTopics: () -> Unit,
    onUseTopic: (TrendingTopic) -> Unit,
    onBackClick: () -> Unit
) {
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
                    title = "Trending Topics",
                    subtitle = "AI-curated viral Hindi & Hinglish angles",
                    onBackClick = onBackClick
                )
            }

            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    StudioBannerImage(
                        imageRes = R.drawable.img_trending_banner,
                        contentDescription = stringResource(R.string.cd_trending_banner),
                        aspectRatio = 16f / 7.5f
                    ) {
                        StatusPill(
                            text = "VIRAL RADAR",
                            containerColor = AmberViral.copy(alpha = 0.2f),
                            contentColor = AmberViral,
                            borderColor = AmberViral.copy(alpha = 0.5f)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Find What Stops\nThe Scroll.",
                            style = MaterialTheme.typography.headlineMedium,
                            color = IvoryText
                        )
                    }
                }
            }

            item {
                Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                    AiNoticeBanner(
                        text = "Topics are generated live by Gemini AI based on your selected niche and Indian Reels trends. Internet required."
                    )
                }
            }

            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "LANGUAGE",
                        style = MaterialTheme.typography.labelSmall,
                        color = SandText
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ReelCatalog.languages.forEach { lang ->
                            SelectableGoldChip(
                                label = if (lang == "Hindi") "Hindi (देवनागरी)" else "Hinglish",
                                selected = selectedLanguage == lang,
                                onClick = { onLanguageSelected(lang) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Text(
                        text = "NICHE",
                        style = MaterialTheme.typography.labelSmall,
                        color = SandText
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(ReelCatalog.niches) { niche ->
                            SelectableGoldChip(
                                label = niche,
                                selected = selectedNiche == niche,
                                onClick = { onNicheSelected(niche) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    GoldGradientButton(
                        text = if (uiState is TrendingUiState.Loading) "Scanning Trends..." else "Fetch 6 Viral Topics",
                        icon = Icons.Outlined.TrendingUp,
                        enabled = uiState !is TrendingUiState.Loading,
                        onClick = onFetchTopics,
                        testTag = "fetch_trending_button",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            when (uiState) {
                is TrendingUiState.Idle -> {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            ObsidianGoldCard {
                                Text(
                                    text = "Ready to Discover",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = GoldChampagne
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Pick your niche and tap \"Fetch 6 Viral Topics\" to generate fresh hook-first Reel ideas you can turn straight into a full script.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SandText
                                )
                            }
                        }
                    }
                }

                is TrendingUiState.Loading -> {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            ObsidianGoldCard(highlightBorder = true) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        color = GoldChampagne,
                                        trackColor = ObsidianElevated,
                                        strokeWidth = 3.dp,
                                        modifier = Modifier.size(26.dp)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Generating fresh $selectedNiche ideas in $selectedLanguage...",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = IvoryText
                                    )
                                }
                            }
                        }
                    }
                }

                is TrendingUiState.Error -> {
                    item {
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            ErrorBanner(
                                message = uiState.message,
                                onRetry = onFetchTopics
                            )
                        }
                    }
                }

                is TrendingUiState.Success -> {
                    items(uiState.topics) { item ->
                        Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                            ObsidianGoldCard(highlightBorder = true) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusPill(
                                        text = "${item.niche.uppercase()} • ${item.suggestedDuration}S",
                                        containerColor = GoldTintContainer,
                                        contentColor = GoldChampagne
                                    )
                                    StatusPill(
                                        text = "VIRAL ANGLE",
                                        containerColor = AmberViral.copy(alpha = 0.16f),
                                        contentColor = AmberViral,
                                        borderColor = AmberViral.copy(alpha = 0.4f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = item.topic,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IvoryText
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Hook: \"${item.hookPreview}\"",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = GoldPrimary
                                )
                                if (item.viralAngle.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = item.viralAngle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SandText
                                    )
                                }
                                if (item.whyItWorks.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Why it works: ${item.whyItWorks}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SandText.copy(alpha = 0.85f)
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                ObsidianOutlineButton(
                                    text = "Use Topic → Create Reel",
                                    icon = Icons.Outlined.AutoAwesome,
                                    onClick = { onUseTopic(item) },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
