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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CrisisQuestionBank
import com.example.model.CrisisCategory
import com.example.model.GameMode
import com.example.model.QuestionDifficulty
import com.example.model.UserProgress
import com.example.ui.components.MonoTagChip
import com.example.ui.components.categoryAccent
import com.example.ui.components.categoryIcon
import com.example.ui.theme.LocalWorldPulseColors
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.ResolutionTeal
import com.example.ui.theme.SignalAmber

@Composable
fun TheatersScreen(
    progress: UserProgress,
    difficultyFilter: QuestionDifficulty?,
    onSelectDifficulty: (QuestionDifficulty?) -> Unit,
    onStartTheater: (GameMode, CrisisCategory) -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val worldColors = LocalWorldPulseColors.current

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
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column {
                    Text(
                        text = "DOMAIN BRIEFINGS",
                        style = MaterialTheme.typography.labelSmall,
                        color = ResolutionTeal,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Crisis Theaters",
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
            }

            // Editorial art banner
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, worldColors.cardBorder),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(112.dp),
                    ) {
                        Image(
                            painter = painterResource(R.drawable.img_theater_climate_1798003257775),
                            contentDescription = "Climate and energy crisis banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(ObsidianBg.copy(alpha = 0.88f), ObsidianBg.copy(alpha = 0.2f)),
                                    ),
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .padding(16.dp),
                        ) {
                            Text(
                                text = "6 Active Domains",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color(0xFFF1F5F9),
                            )
                            Text(
                                text = "${CrisisQuestionBank.allQuestions.size} curated modern crisis scenarios",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCBD5E1),
                            )
                        }
                    }
                }
            }

            // Difficulty filter chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = difficultyFilter == null,
                            onClick = { onSelectDifficulty(null) },
                            label = { Text("All Levels") },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SignalAmber.copy(alpha = 0.2f),
                                selectedLabelColor = SignalAmber,
                            ),
                            modifier = Modifier.testTag("filter_all"),
                        )
                    }
                    items(QuestionDifficulty.entries) { diff ->
                        FilterChip(
                            selected = difficultyFilter == diff,
                            onClick = { onSelectDifficulty(if (difficultyFilter == diff) null else diff) },
                            label = { Text(diff.label) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = SignalAmber.copy(alpha = 0.2f),
                                selectedLabelColor = SignalAmber,
                            ),
                            modifier = Modifier.testTag("filter_${diff.name.lowercase()}"),
                        )
                    }
                }
            }

            items(CrisisCategory.entries) { category ->
                val accent = categoryAccent(category)
                val stats = progress.categoryStats[category]
                val questionCount = CrisisQuestionBank.allQuestions.count {
                    it.category == category && (difficultyFilter == null || it.difficulty == difficultyFilter)
                }.let { if (it == 0) CrisisQuestionBank.allQuestions.count { q -> q.category == category } else it }

                Surface(
                    onClick = { onStartTheater(GameMode.THEATER_FOCUS, category) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = BorderStroke(1.dp, worldColors.cardBorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("theater_card_${category.code.lowercase()}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(accent.copy(alpha = 0.14f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = categoryIcon(category),
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = category.displayName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                )
                                MonoTagChip(text = category.alertLevel, accent = accent)
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = category.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(5.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth(((stats?.accuracyPercent ?: 0) / 100f).coerceIn(0f, 1f))
                                            .height(5.dp)
                                            .clip(CircleShape)
                                            .background(accent),
                                    )
                                }
                                Text(
                                    text = if ((stats?.answered ?: 0) == 0) "$questionCount Qs"
                                    else "${stats?.accuracyPercent}% mastery",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}
