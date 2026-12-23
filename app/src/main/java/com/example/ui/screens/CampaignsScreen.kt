package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CampaignStoryBank
import com.example.model.CrisisCampaign
import com.example.model.UserProgress
import com.example.ui.components.MonoTagChip
import com.example.ui.components.categoryAccent
import com.example.ui.theme.LocalWorldPulseColors
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ResolutionTeal
import com.example.ui.theme.SignalAmber

@Composable
fun CampaignsScreen(
    progress: UserProgress,
    onStartCampaign: (CrisisCampaign) -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val worldColors = LocalWorldPulseColors.current
    val campaigns = CampaignStoryBank.allCampaigns
    val totalEndings = campaigns.sumOf { it.endingsCount }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 14.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AccountTree,
                            contentDescription = null,
                            tint = SignalAmber,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "BRANCHING NARRATIVES",
                            style = MaterialTheme.typography.labelSmall,
                            color = SignalAmber,
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Crisis Campaigns",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Early decisions directly trigger unique follow-up crises and reshape the global ending. ${progress.unlockedEndings.size} of $totalEndings endings unlocked.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Visual pathway explainer strip
            item {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, worldColors.cardBorderSubtle),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        PathStepBadge("ACT I", "Trigger", SignalAmber)
                        Text("→", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        PathStepBadge("ACT II", "Branch", categoryAccent(campaigns.first().primaryCategory))
                        Text("→", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        PathStepBadge("ACT III", "Cascade", ResolutionTeal)
                        Text("→", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        PathStepBadge("END", "4 Fates", MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            items(campaigns, key = { it.id }) { campaign ->
                val accent = categoryAccent(campaign.primaryCategory)
                val unlockedCount = campaign.endings.count { it.id in progress.unlockedEndings }

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, worldColors.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("campaign_card_${campaign.id}"),
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp),
                        ) {
                            Image(
                                painter = painterResource(campaign.imageRes),
                                contentDescription = stringResource(R.string.cd_campaign_art),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                ObsidianBg.copy(alpha = 0.25f),
                                                ObsidianBg.copy(alpha = 0.88f),
                                            ),
                                        ),
                                    ),
                            )
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                MonoTagChip(text = campaign.codeName, accent = accent)
                                MonoTagChip(
                                    text = "$unlockedCount/${campaign.endingsCount} ENDINGS",
                                    accent = if (unlockedCount == campaign.endingsCount) ResolutionTeal else SignalAmber,
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(14.dp),
                            ) {
                                Text(
                                    text = campaign.title,
                                    style = MaterialTheme.typography.headlineLarge,
                                    color = Color(0xFFF1F5F9),
                                )
                                Text(
                                    text = "${campaign.actsCount} interconnected acts • ${campaign.nodes.size} branching scenarios",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFCBD5E1),
                                )
                            }
                        }

                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = campaign.tagline,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(
                                text = "POSSIBLE ENDINGS",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(6.dp))
                            campaign.endings.forEach { ending ->
                                val isUnlocked = ending.id in progress.unlockedEndings
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = if (isUnlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = if (isUnlocked) ResolutionTeal else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isUnlocked) ending.title else "Classified Outcome",
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = if (isUnlocked) FontWeight.SemiBold else FontWeight.Normal,
                                            color = if (isUnlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        if (!isUnlocked) {
                                            Text(
                                                text = ending.requiredTagHint,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                                            )
                                        }
                                    }
                                    Text(
                                        text = if (isUnlocked) "UNLOCKED" else "LOCKED",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isUnlocked) ResolutionTeal else MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = { onStartCampaign(campaign) },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accent,
                                    contentColor = Color(0xFF0A1118),
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("launch_campaign_${campaign.id}"),
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (unlockedCount > 0) "Replay for New Ending" else "Launch Campaign",
                                    style = MaterialTheme.typography.labelLarge,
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
private fun PathStepBadge(code: String, subtitle: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = code,
            style = MaterialTheme.typography.labelMedium,
            color = color,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
