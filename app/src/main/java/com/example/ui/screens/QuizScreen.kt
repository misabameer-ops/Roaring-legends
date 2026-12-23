package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Cancel
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GameMode
import com.example.model.LifelineType
import com.example.ui.QuizSessionState
import com.example.ui.components.MonoTagChip
import com.example.ui.components.StabilityGaugeBar
import com.example.ui.components.TimerRing
import com.example.ui.components.categoryAccent
import com.example.ui.theme.BriefingSky
import com.example.ui.theme.CrisisCoral
import com.example.ui.theme.LocalWorldPulseColors
import com.example.ui.theme.ResolutionTeal
import com.example.ui.theme.SignalAmber

@Composable
fun QuizScreen(
    quiz: QuizSessionState,
    timerEnabled: Boolean,
    onSelectAnswer: (Int) -> Unit,
    onUseLifeline: (LifelineType) -> Unit,
    onNext: () -> Unit,
    onExit: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val worldColors = LocalWorldPulseColors.current
    val question = quiz.currentQuestion ?: return
    val accent = categoryAccent(question.category)

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = contentPadding.calculateTopPadding() + 6.dp,
                    bottom = contentPadding.calculateBottomPadding() + 24.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Top HUD
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.testTag("quiz_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (quiz.mode == GameMode.ESCALATION) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            repeat(3) { i ->
                                Icon(
                                    imageVector = Icons.Rounded.Favorite,
                                    contentDescription = stringResource(R.string.cd_lives),
                                    tint = if (i < quiz.livesRemaining) CrisisCoral else MaterialTheme.colorScheme.surfaceContainerHighest,
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                    } else {
                        MonoTagChip(
                            text = "Q ${quiz.currentIndex + 1}/${quiz.totalPlannedQuestions}",
                            accent = BriefingSky,
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.LocalFireDepartment,
                            contentDescription = stringResource(R.string.cd_streak),
                            tint = if (quiz.streak > 0) SignalAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "${quiz.streak}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Text(
                        text = "${quiz.score} pts",
                        style = MaterialTheme.typography.labelMedium,
                        color = SignalAmber,
                        fontWeight = FontWeight.Bold,
                    )
                }

                TimerRing(
                    secondsRemaining = quiz.secondsRemaining,
                    totalSeconds = quiz.totalSeconds,
                    timerEnabled = timerEnabled,
                )
            }

            // Global Stability bar
            StabilityGaugeBar(stability = quiz.stability)

            // Dossier Question Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MonoTagChip(text = question.alertTag, accent = accent)
                        Text(
                            text = "${question.region} • ${question.yearLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = question.prompt,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = "${question.category.displayName} • ${question.difficulty.label} (+${question.difficulty.points} pts)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Tactical Lifelines row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LifelineButton(
                    label = "50/50 Trim",
                    icon = Icons.Rounded.FilterList,
                    used = LifelineType.TRIM_TWO in quiz.usedLifelines,
                    enabled = !quiz.isAnswered,
                    onClick = { onUseLifeline(LifelineType.TRIM_TWO) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("lifeline_trim_button"),
                )
                LifelineButton(
                    label = "Analyst Hint",
                    icon = Icons.Rounded.Lightbulb,
                    used = LifelineType.ANALYST_HINT in quiz.usedLifelines,
                    enabled = !quiz.isAnswered,
                    onClick = { onUseLifeline(LifelineType.ANALYST_HINT) },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("lifeline_hint_button"),
                )
            }

            // Hint callout
            AnimatedVisibility(visible = quiz.hintVisible && !quiz.isAnswered) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = worldColors.warningContainer,
                    border = BorderStroke(1.dp, SignalAmber.copy(alpha = 0.5f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = stringResource(R.string.cd_hint),
                            tint = SignalAmber,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = question.hint,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            // Options
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                question.options.forEachIndexed { idx, optionText ->
                    val isEliminated = idx in quiz.eliminatedIndices
                    val isSelected = quiz.selectedOptionIndex == idx
                    val isCorrectOption = idx == question.correctIndex
                    val letters = listOf("A", "B", "C", "D")

                    val targetBg by animateColorAsState(
                        targetValue = when {
                            quiz.isAnswered && isCorrectOption -> worldColors.successContainer
                            quiz.isAnswered && isSelected && !isCorrectOption -> worldColors.dangerContainer
                            else -> MaterialTheme.colorScheme.surfaceContainer
                        },
                        label = "optBg",
                    )
                    val targetBorder by animateColorAsState(
                        targetValue = when {
                            quiz.isAnswered && isCorrectOption -> worldColors.success
                            quiz.isAnswered && isSelected && !isCorrectOption -> worldColors.danger
                            else -> worldColors.cardBorderSubtle
                        },
                        label = "optBorder",
                    )

                    Surface(
                        onClick = { onSelectAnswer(idx) },
                        enabled = !quiz.isAnswered && !isEliminated,
                        shape = RoundedCornerShape(16.dp),
                        color = targetBg,
                        border = BorderStroke(1.2.dp, targetBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (isEliminated) 0.32f else 1f)
                            .testTag("quiz_option_$idx"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            quiz.isAnswered && isCorrectOption -> worldColors.success
                                            quiz.isAnswered && isSelected && !isCorrectOption -> worldColors.danger
                                            else -> MaterialTheme.colorScheme.surfaceContainerHighest
                                        },
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = letters.getOrElse(idx) { "?" },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (quiz.isAnswered && (isCorrectOption || isSelected)) Color(0xFF06110F)
                                    else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            if (quiz.isAnswered && isCorrectOption) {
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Correct option",
                                    tint = worldColors.success,
                                    modifier = Modifier.size(20.dp),
                                )
                            } else if (quiz.isAnswered && isSelected && !isCorrectOption) {
                                Spacer(Modifier.width(8.dp))
                                Icon(
                                    imageVector = Icons.Rounded.Cancel,
                                    contentDescription = "Incorrect option",
                                    tint = worldColors.danger,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Debrief Intelligence Panel
            AnimatedVisibility(
                visible = quiz.isAnswered,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut(),
            ) {
                val wasCorrect = quiz.selectedOptionIndex == question.correctIndex
                val panelColor = if (wasCorrect) worldColors.successContainer else worldColors.dangerContainer
                val panelAccent = if (wasCorrect) worldColors.success else worldColors.danger

                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = panelColor,
                    border = BorderStroke(1.dp, panelAccent.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = when {
                                    quiz.timedOut -> "TIME EXPIRED • -16% STABILITY"
                                    wasCorrect -> "CRISIS CONTAINED • +8% STABILITY"
                                    else -> "ESCALATION RISK • -16% STABILITY"
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = panelAccent,
                                fontWeight = FontWeight.Bold,
                            )
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    horizontalAlignment = Alignment.End,
                                ) {
                                    Text(
                                        text = question.keyMetricValue,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = panelAccent,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = question.keyMetricLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = question.debrief,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(Modifier.height(14.dp))
                        Button(
                            onClick = onNext,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (wasCorrect) ResolutionTeal else SignalAmber,
                                contentColor = Color(0xFF0A1118),
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("quiz_next_button"),
                        ) {
                            Text(
                                text = if (quiz.isLastQuestion) "View Debrief Summary" else "Next Briefing",
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Spacer(Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LifelineButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    used: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val worldColors = LocalWorldPulseColors.current
    Surface(
        onClick = onClick,
        enabled = !used && enabled,
        shape = RoundedCornerShape(12.dp),
        color = if (used) MaterialTheme.colorScheme.surfaceContainerHighest.copy(alpha = 0.4f)
        else MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(
            1.dp,
            if (used) worldColors.cardBorderSubtle else SignalAmber.copy(alpha = 0.4f),
        ),
        modifier = modifier.height(48.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (used) MaterialTheme.colorScheme.onSurfaceVariant else SignalAmber,
                modifier = Modifier.size(16.dp),
            )
            Spacer(Modifier.width(6.dp))
            Text(
                text = if (used) "$label (Used)" else label,
                style = MaterialTheme.typography.labelLarge,
                color = if (used) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
