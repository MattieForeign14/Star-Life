package com.example.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.CareerEntity
import com.example.data.local.HallOfFameEntity
import com.example.data.model.ReceptionArchetype
import com.example.engine.SimulationEngine
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.PlumContainer
import com.example.ui.theme.PlumIndie
import com.example.ui.theme.PureWhiteSurface
import com.example.ui.theme.SoftStoneSurface
import com.example.ui.theme.StudioEmerald
import com.example.ui.theme.VermilionCoral
import com.example.ui.theme.WarmAmber
import com.example.ui.viewmodel.ClockSpeed

@Composable
fun EditorialCard(
    modifier: Modifier = Modifier,
    containerColor: Color = PureWhiteSurface,
    borderColor: Color = HairlineBorder,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 0.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Composable
fun ReceptionBadge(
    archetype: ReceptionArchetype,
    modifier: Modifier = Modifier
) {
    val (bg, fg) = when (archetype) {
        ReceptionArchetype.INSTANT_CLASSIC -> AmberContainer to WarmAmber
        ReceptionArchetype.CHART_SMASH -> CoralContainer to VermilionCoral
        ReceptionArchetype.CRITIC_DARLING -> PlumContainer to PlumIndie
        ReceptionArchetype.SLEEPER_HIT -> CobaltContainer to CobaltPrimary
        ReceptionArchetype.SOLID_CUT -> SoftStoneSurface to InkPrimary
        ReceptionArchetype.COMMERCIAL_FLOP -> SoftStoneSurface to InkMuted
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = bg
    ) {
        Text(
            text = archetype.title,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = fg,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun TopCareerHeader(
    career: CareerEntity,
    isPlaying: Boolean,
    clockSpeed: ClockSpeed,
    onTogglePlayPause: () -> Unit,
    onCycleSpeed: () -> Unit,
    onAdvanceWeek: () -> Unit,
    modifier: Modifier = Modifier
) {
    val eraDate = SimulationEngine.dayIndexToEraDate(career.currentDayIndex)
    val rawProgress = (career.currentDayIndex.toFloat() / SimulationEngine.MAX_CAREER_DAYS.toFloat()).coerceIn(0f, 1f)
    val timelineProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = tween(durationMillis = 320),
        label = "timeline_progress"
    )
    val animatedFame by animateIntAsState(
        targetValue = career.fame,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "header_fame"
    )
    val animatedEnergy by animateIntAsState(
        targetValue = career.energy,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "header_energy"
    )

    val pulseTransition = rememberInfiniteTransition(label = "live_clock_pulse")
    val pulseAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isPlaying) 0.25f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 850),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow)),
        color = PureWhiteSurface,
        border = BorderStroke(1.dp, HairlineBorder)
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = career.artistName,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = CobaltContainer
                        ) {
                            Text(
                                text = career.genre.displayName,
                                style = MaterialTheme.typography.labelSmall,
                                color = CobaltPrimary,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .alpha(if (isPlaying) pulseAlpha else 0.4f)
                                .clip(CircleShape)
                                .background(if (isPlaying) StudioEmerald else InkMuted)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "${eraDate.fullLabel} • ${eraDate.eraPhase.title}",
                            style = MaterialTheme.typography.labelMedium,
                            color = InkMuted,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Live Clock Controls
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Surface(
                        onClick = onCycleSpeed,
                        shape = RoundedCornerShape(8.dp),
                        color = SoftStoneSurface,
                        modifier = Modifier.testTag("speed_toggle_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FastForward,
                                contentDescription = "Cycle simulation speed",
                                tint = InkPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = clockSpeed.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = InkPrimary
                            )
                        }
                    }

                    IconButton(
                        onClick = onTogglePlayPause,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isPlaying) CobaltPrimary else SoftStoneSurface)
                            .testTag("play_pause_button")
                    ) {
                        Icon(
                            imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (isPlaying) "Pause simulation" else "Resume simulation",
                            tint = if (isPlaying) Color.White else InkPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onAdvanceWeek,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(SoftStoneSurface)
                            .testTag("advance_week_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.SkipNext,
                            contentDescription = "Advance 1 in-game week",
                            tint = InkPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 2000 -> 2030 Progress Bar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("2000", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                LinearProgressIndicator(
                    progress = { timelineProgress },
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                        .height(5.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = CobaltPrimary,
                    trackColor = SoftStoneSurface
                )
                Text("2030", style = MaterialTheme.typography.labelSmall, color = InkMuted)
            }

            Spacer(modifier = Modifier.height(6.dp))
            val fallOff = SimulationEngine.getFallOffStatus(career)
            val monthlyUpkeep = SimulationEngine.calculateMonthlyExpenses(career)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (career.signedLabelName != null) {
                        "${career.signedLabelName} (${career.labelReleasesLeft} left) • -${SimulationEngine.formatMoney(monthlyUpkeep)}/mo"
                    } else {
                        "Indie • Upkeep: -${SimulationEngine.formatMoney(monthlyUpkeep)}/mo"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (fallOff.isActive) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (fallOff.isFallingOff) CoralContainer else CobaltContainer
                    ) {
                        Text(
                            text = if (fallOff.isFallingOff) {
                                "Falling Off (Floor ${fallOff.fameFloor})"
                            } else {
                                "Hit Timer: ${fallOff.daysRemaining}d"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (fallOff.isFallingOff) VermilionCoral else CobaltPrimary,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Cash, Fans, Fame, Energy Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HeaderStatPill(
                    label = "Cash",
                    value = SimulationEngine.formatMoney(career.cash),
                    valueColor = if (career.cash < 0L) VermilionCoral else StudioEmerald,
                    bgColor = if (career.cash < 0L) CoralContainer else EmeraldContainer,
                    modifier = Modifier.weight(1f)
                )
                HeaderStatPill(
                    label = "Fans",
                    value = SimulationEngine.formatCount(career.fans),
                    valueColor = InkPrimary,
                    bgColor = SoftStoneSurface,
                    modifier = Modifier.weight(1f)
                )
                HeaderStatPill(
                    label = "Fame",
                    value = "$animatedFame/100",
                    valueColor = CobaltPrimary,
                    bgColor = CobaltContainer,
                    modifier = Modifier.weight(0.9f)
                )
                HeaderStatPill(
                    label = "Energy",
                    value = "$animatedEnergy%",
                    valueColor = if (career.energy < 25) VermilionCoral else WarmAmber,
                    bgColor = if (career.energy < 25) CoralContainer else AmberContainer,
                    modifier = Modifier.weight(0.9f),
                    leadingDot = true
                )
            }
        }
    }
}

@Composable
private fun HeaderStatPill(
    label: String,
    value: String,
    valueColor: Color,
    bgColor: Color,
    modifier: Modifier = Modifier,
    leadingDot: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = bgColor
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (leadingDot) {
                    Icon(
                        imageVector = Icons.Filled.Bolt,
                        contentDescription = null,
                        tint = valueColor,
                        modifier = Modifier.size(11.dp)
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                }
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
            }
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = valueColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun RankedCareerRow(
    rank: Int,
    entry: HallOfFameEntity,
    isHighlighted: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (isHighlighted) CobaltContainer else SoftStoneSurface,
        border = if (isHighlighted) BorderStroke(1.5.dp, CobaltPrimary) else null
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "#$rank",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (rank == 1) WarmAmber else if (isHighlighted) CobaltPrimary else InkMuted
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "${entry.artistName} — ${entry.legacyRank}",
                            style = MaterialTheme.typography.titleSmall,
                            color = InkPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${entry.genre.displayName} (${entry.yearsActive}) • Score ${SimulationEngine.formatCount(entry.careerScore)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = InkMuted
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (entry.careerGrade.startsWith("S")) AmberContainer else PureWhiteSurface
                ) {
                    Text(
                        text = entry.careerGrade,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (entry.careerGrade.startsWith("S")) WarmAmber else InkPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            if (entry.legacyContext.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = entry.legacyContext,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Net ${SimulationEngine.formatMoney(entry.finalNetWorth)} • ${entry.numberOneHits} #1s • Critics ${entry.avgCriticScore}/100",
                style = MaterialTheme.typography.labelSmall,
                color = if (isHighlighted) CobaltPrimary else InkPrimary
            )
        }
    }
}
