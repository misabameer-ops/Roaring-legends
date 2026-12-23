package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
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
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Verified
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.BranchChoice
import com.example.ui.CampaignSessionState
import com.example.ui.components.MonoTagChip
import com.example.ui.components.WorldMetersStrip
import com.example.ui.components.categoryAccent
import com.example.ui.theme.BriefingSky
import com.example.ui.theme.LocalWorldPulseColors
import com.example.ui.theme.ResolutionTeal
import com.example.ui.theme.SignalAmber

@Composable
fun CampaignPlayScreen(
    session: CampaignSessionState,
    onSelectChoice: (BranchChoice) -> Unit,
    onAdvance: () -> Unit,
    onExit: () -> Unit,
    contentPadding: PaddingValues = PaddingValues(),
) {
    val worldColors = LocalWorldPulseColors.current
    val node = session.currentNode
    val accent = categoryAccent(node.category)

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
                    bottom = contentPadding.calculateBottomPadding() + 28.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Top bar with close button + campaign title + act indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                IconButton(
                    onClick = onExit,
                    modifier = Modifier.testTag("campaign_close_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = session.campaign.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.Bold,
                    )
                    Text(
                        text = "ACT ${node.actNumber} OF ${node.totalActs} • ${session.score} PTS",
                        style = MaterialTheme.typography.labelSmall,
                        color = SignalAmber,
                    )
                }
                MonoTagChip(text = "${session.tags.size} BRANCHES", accent = BriefingSky)
            }

            // Act progression breadcrumb dots
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                for (act in 1..node.totalActs) {
                    val isDone = act < node.actNumber
                    val isCurrent = act == node.actNumber
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(CircleShape)
                            .background(
                                when {
                                    isDone -> ResolutionTeal
                                    isCurrent -> SignalAmber
                                    else -> MaterialTheme.colorScheme.surfaceContainerHighest
                                },
                            ),
                    )
                }
            }

            // Live 4-pillar World Meters
            WorldMetersStrip(
                meters = session.meters,
                delta = session.pendingMeterDelta,
            )

            // Reactive Consequence Banner explaining HOW earlier choice triggered this node
            val triggeredBy = node.triggeredByLabel
            if (triggeredBy != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = BriefingSky.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, BriefingSky.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountTree,
                            contentDescription = null,
                            tint = BriefingSky,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = triggeredBy,
                            style = MaterialTheme.typography.labelMedium,
                            color = BriefingSky,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                }
            }

            // Narrative Crisis Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        MonoTagChip(text = node.codeTag, accent = accent)
                        Text(
                            text = node.location,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = node.title,
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = node.briefing,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(12.dp))
                    MonoTagChip(text = node.keyFactBadge, accent = SignalAmber)
                }
            }

            Text(
                text = "SELECT YOUR DIRECTIVE",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            // Strategic Branch Choice Cards
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                node.choices.forEachIndexed { idx, choice ->
                    val isSelected = session.selectedChoice?.id == choice.id
                    val isLockedOther = session.hasChosen && !isSelected

                    val bgColor by animateColorAsState(
                        targetValue = when {
                            isSelected && choice.isOptimalInsight -> worldColors.successContainer
                            isSelected -> worldColors.warningContainer
                            else -> MaterialTheme.colorScheme.surfaceContainer
                        },
                        label = "choiceBg",
                    )
                    val borderColor by animateColorAsState(
                        targetValue = when {
                            isSelected && choice.isOptimalInsight -> worldColors.success
                            isSelected -> SignalAmber
                            else -> worldColors.cardBorderSubtle
                        },
                        label = "choiceBorder",
                    )

                    Surface(
                        onClick = { onSelectChoice(choice) },
                        enabled = !session.hasChosen,
                        shape = RoundedCornerShape(16.dp),
                        color = if (isLockedOther) bgColor.copy(alpha = 0.45f) else bgColor,
                        border = BorderStroke(1.2.dp, borderColor),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("campaign_choice_$idx"),
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = choice.label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isLockedOther) MaterialTheme.colorScheme.onSurfaceVariant
                                    else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f),
                                )
                                if (isSelected && choice.isOptimalInsight) {
                                    Spacer(Modifier.width(8.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.Verified,
                                        contentDescription = "Optimal insight",
                                        tint = worldColors.success,
                                        modifier = Modifier.size(18.dp),
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = choice.subLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            if (isSelected) {
                                Spacer(Modifier.height(8.dp))
                                MonoTagChip(
                                    text = "TAG: ${choice.consequenceTag}",
                                    accent = if (choice.isOptimalInsight) worldColors.success else SignalAmber,
                                )
                            }
                        }
                    }
                }
            }

            // Consequence & Next Branch Panel
            val chosen = session.selectedChoice
            AnimatedVisibility(
                visible = chosen != null,
                enter = fadeIn() + expandVertically(),
            ) {
                if (chosen != null) {
                    val accentPanel = if (chosen.isOptimalInsight) ResolutionTeal else SignalAmber
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = if (chosen.isOptimalInsight) worldColors.successContainer else worldColors.warningContainer,
                        border = BorderStroke(1.dp, accentPanel.copy(alpha = 0.65f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = if (chosen.isOptimalInsight) "OPTIMAL STRATEGIC INSIGHT"
                                else "HIGH-STAKES TRADE-OFF",
                                style = MaterialTheme.typography.labelMedium,
                                color = accentPanel,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = chosen.consequenceSummary,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                fontWeight = FontWeight.Bold,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = chosen.intelNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(Modifier.height(14.dp))
                            Button(
                                onClick = onAdvance,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = accentPanel,
                                    contentColor = Color(0xFF0A1118),
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("campaign_advance_button"),
                            ) {
                                Text(
                                    text = if (chosen.nextNodeId == null) "Reveal Your World Ending"
                                    else "Enter Act ${node.actNumber + 1} Follow-Up",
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
}
