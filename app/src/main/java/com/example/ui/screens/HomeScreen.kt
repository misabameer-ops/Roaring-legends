package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timeline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CampaignStoryBank
import com.example.model.CrisisCampaign
import com.example.model.CrisisCategory
import com.example.model.GameMode
import com.example.model.UserProgress
import com.example.ui.components.MonoTagChip
import com.example.ui.components.RadarHotspotsOverlay
import com.example.ui.components.categoryAccent
import com.example.ui.components.categoryIcon
import com.example.ui.theme.BriefingSky
import com.example.ui.theme.CrisisCoral
import com.example.ui.theme.LocalWorldPulseColors
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ResolutionTeal
import com.example.ui.theme.SignalAmber

@Composable
fun HomeScreen(
    progress: UserProgress,
    onStartQuiz: (GameMode, CrisisCategory?) -> Unit,
    onStartCampaign: (CrisisCampaign) -> Unit,
    onOpenCampaignsTab: () -> Unit,
    onOpenTheatersTab: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val worldColors = LocalWorldPulseColors.current
    val featuredCampaign = CampaignStoryBank.operationChokepoint
    val totalEndings = CampaignStoryBank.allCampaigns.sumOf { it.endingsCount }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = contentPadding.calculateTopPadding() + 12.dp,
                bottom = contentPadding.calculateBottomPadding() + 24.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Top editorial brand header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(SignalAmber),
                            )
                            Spacer(Modifier.width(7.dp))
                            Text(
                                text = "GLOBAL SITUATION DESK",
                                style = MaterialTheme.typography.labelSmall,
                                color = SignalAmber,
                            )
                        }
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "World Pulse",
                            style = MaterialTheme.typography.displayMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, worldColors.cardBorderSubtle),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            horizontalAlignment = Alignment.End,
                        ) {
                            Text(
                                text = "ENDINGS",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "${progress.unlockedEndings.size}/$totalEndings",
                                style = MaterialTheme.typography.titleMedium,
                                color = ResolutionTeal,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            // Hero map banner with animated radar hotspots
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = ObsidianBg,
                    border = BorderStroke(1.dp, worldColors.cardBorder),
                    shadowElevation = 4.dp,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(194.dp),
                    ) {
                        Image(
                            painter = painterResource(R.drawable.img_situation_hero_1798003255987),
                            contentDescription = stringResource(R.string.cd_hero_map),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        RadarHotspotsOverlay(modifier = Modifier.fillMaxSize())
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            ObsidianBg.copy(alpha = 0.55f),
                                            ObsidianBg.copy(alpha = 0.94f),
                                        ),
                                    ),
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp),
                        ) {
                            MonoTagChip(text = "LIVE SCENARIO BRIEFING", accent = SignalAmber)
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = "Navigate real-world crises. Every decision shifts what happens next.",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFF1F5F9),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // Compact analyst telemetry bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    HomeStatPill(
                        icon = Icons.Rounded.EmojiEvents,
                        label = "BEST SCORE",
                        value = progress.bestScore.toString(),
                        accent = SignalAmber,
                        modifier = Modifier.weight(1f),
                    )
                    HomeStatPill(
                        icon = Icons.Rounded.LocalFireDepartment,
                        label = "BEST STREAK",
                        value = progress.bestStreak.toString(),
                        accent = CrisisCoral,
                        modifier = Modifier.weight(1f),
                    )
                    HomeStatPill(
                        icon = Icons.Rounded.Timeline,
                        label = "ACCURACY",
                        value = if (progress.totalAnswered == 0) "—" else "${progress.overallAccuracy}%",
                        accent = ResolutionTeal,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Featured Branching Narrative Campaign Spotlight
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, SignalAmber.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("featured_campaign_card"),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountTree,
                                    contentDescription = null,
                                    tint = SignalAmber,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "BRANCHING CAMPAIGN",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SignalAmber,
                                )
                            }
                            MonoTagChip(text = "4 ENDINGS", accent = ResolutionTeal)
                        }
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = featuredCampaign.title,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = featuredCampaign.tagline,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Button(
                                onClick = { onStartCampaign(featuredCampaign) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SignalAmber,
                                    contentColor = Color(0xFF1A1200),
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("start_featured_campaign_button"),
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Play Story", style = MaterialTheme.typography.labelLarge)
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, worldColors.cardBorder),
                                modifier = Modifier
                                    .height(48.dp)
                                    .clickable(onClick = onOpenCampaignsTab)
                                    .testTag("all_campaigns_button"),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = "All Stories",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Quiz Modes
            item {
                Text(
                    text = "RAPID QUIZ MODES",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ModeLaunchCard(
                        title = "Global Briefing",
                        subtitle = "8 mixed crisis questions with stability score",
                        badge = "QUICK RUN",
                        accent = BriefingSky,
                        icon = Icons.Rounded.PlayArrow,
                        onClick = { onStartQuiz(GameMode.QUICK_BRIEFING, null) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mode_quick_briefing_card"),
                    )
                    ModeLaunchCard(
                        title = "Escalation",
                        subtitle = "Endless survival with 3 response tokens",
                        badge = "SURVIVAL",
                        accent = CrisisCoral,
                        icon = Icons.Rounded.Bolt,
                        onClick = { onStartQuiz(GameMode.ESCALATION, null) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mode_escalation_card"),
                    )
                }
            }

            // Crisis Theaters Horizontal Preview
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "CRISIS THEATERS",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Surface(
                        onClick = onOpenTheatersTab,
                        color = Color.Transparent,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("see_all_theaters_button"),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "View all",
                                style = MaterialTheme.typography.labelLarge,
                                color = SignalAmber,
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = SignalAmber,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items(CrisisCategory.entries) { category ->
                        val accent = categoryAccent(category)
                        val stats = progress.categoryStats[category]
                        Surface(
                            onClick = { onStartQuiz(GameMode.THEATER_FOCUS, category) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, worldColors.cardBorderSubtle),
                            modifier = Modifier
                                .width(156.dp)
                                .testTag("theater_chip_${category.code.lowercase()}"),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(accent.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = categoryIcon(category),
                                            contentDescription = null,
                                            tint = accent,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    Text(
                                        text = if ((stats?.answered ?: 0) == 0) category.code
                                        else "${stats?.accuracyPercent}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = accent,
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = category.shortName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = category.alertLevel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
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
private fun HomeStatPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val worldColors = LocalWorldPulseColors.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, worldColors.cardBorderSubtle),
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun ModeLaunchCard(
    title: String,
    subtitle: String,
    badge: String,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val worldColors = LocalWorldPulseColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, worldColors.cardBorder),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                MonoTagChip(text = badge, accent = accent)
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                minLines = 2,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
