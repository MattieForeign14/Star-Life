package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.layout.width
import com.example.R
import com.example.data.local.HallOfFameEntity
import com.example.data.model.DilemmaChoice
import com.example.data.model.LifeDilemma
import com.example.engine.SimulationEngine
import com.example.ui.components.RankedCareerRow
import com.example.ui.components.ReceptionBadge
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhiteSurface
import com.example.ui.theme.SoftStoneSurface
import com.example.ui.theme.StudioEmerald
import com.example.ui.theme.VermilionCoral
import com.example.ui.theme.WarmAmber
import com.example.ui.viewmodel.ReleaseBreakdownUi

@Composable
fun ReleaseBreakdownDialog(
    breakdown: ReleaseBreakdownUi,
    onDismiss: () -> Unit
) {
    val rel = breakdown.release
    val chartScope = if (rel.type.name == "SINGLE") "Hot 100 Peak" else "Top 200 Peak"
    val netProfit = rel.grossRevenue - rel.productionCost
    var revealStarted by remember(rel.id, rel.title) { mutableStateOf(false) }
    LaunchedEffect(rel.id, rel.title) {
        revealStarted = true
    }
    val animatedCritic by animateIntAsState(
        targetValue = if (revealStarted) rel.criticScore else 0,
        animationSpec = tween(durationMillis = 650),
        label = "critic_reveal"
    )
    val animatedCriticBar by animateFloatAsState(
        targetValue = if (revealStarted) (rel.criticScore / 100f).coerceIn(0f, 1f) else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "critic_bar_reveal"
    )
    val maxChartSlot = if (rel.type.name == "SINGLE") 100 else 200
    val animatedRank by animateIntAsState(
        targetValue = if (revealStarted) rel.peakChartPosition else maxChartSlot,
        animationSpec = tween(durationMillis = 650),
        label = "rank_reveal"
    )
    val peakText = if (rel.peakChartPosition < 999) "#$animatedRank" else "Uncharted"

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = PureWhiteSurface,
            border = BorderStroke(1.dp, HairlineBorder)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${rel.type.label.uppercase()} REPORT",
                        style = MaterialTheme.typography.labelSmall,
                        color = CobaltPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    ReceptionBadge(archetype = rel.receptionArchetype)
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = rel.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = InkPrimary
                )
                Text(
                    text = "${rel.genre.displayName} • ${rel.theme} • ${rel.releaseYear}",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Dual Chart Peak vs Critic Score Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = if (rel.peakChartPosition <= 20) CoralContainer else SoftStoneSurface
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = chartScope, style = MaterialTheme.typography.labelSmall, color = InkMuted)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = peakText,
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (rel.peakChartPosition <= 20) VermilionCoral else InkPrimary
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp),
                        color = if (rel.criticScore >= 80) AmberContainer else SoftStoneSurface
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = "Critic Score", style = MaterialTheme.typography.labelSmall, color = InkMuted)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "$animatedCritic/100",
                                style = MaterialTheme.typography.headlineMedium,
                                color = if (rel.criticScore >= 80) WarmAmber else InkPrimary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { animatedCriticBar },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = if (rel.criticScore >= 80) WarmAmber else CobaltPrimary,
                                trackColor = PureWhiteSurface
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = EmeraldContainer
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Opening Revenue", style = MaterialTheme.typography.labelSmall, color = InkSecondary)
                            Text(
                                text = "+${SimulationEngine.formatMoney(rel.grossRevenue)} (Net ${SimulationEngine.formatMoney(netProfit)})",
                                style = MaterialTheme.typography.titleSmall,
                                color = StudioEmerald
                            )
                        }
                        Text(
                            text = "+${SimulationEngine.formatCount(breakdown.fansGained)} fans",
                            style = MaterialTheme.typography.labelMedium,
                            color = StudioEmerald
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                val ta = breakdown.titleAnalysis
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = CobaltContainer
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Title & Theme Synergy",
                                style = MaterialTheme.typography.labelSmall,
                                color = CobaltPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${ta.verdictLabel} • Fit ${ta.themeMatchScore}% • Appeal ${ta.titleHitAppeal}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkPrimary
                            )
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = ta.verdictNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = rel.receptionArchetype.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = InkSecondary
                )

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = HairlineBorder)
                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Critic Consensus",
                    style = MaterialTheme.typography.titleSmall,
                    color = InkPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                breakdown.quotes.forEach { (pub, quote) ->
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Text(
                            text = pub,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = CobaltPrimary
                        )
                        Text(
                            text = "\"$quote\"",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkSecondary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("dismiss_release_breakdown"),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = CobaltPrimary)
                ) {
                    Text("Continue Career")
                }
            }
        }
    }
}

@Composable
fun BitLifeDilemmaDialog(
    dilemma: LifeDilemma,
    onSelectChoice: (DilemmaChoice) -> Unit
) {
    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false, usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = PureWhiteSurface,
            border = BorderStroke(1.dp, HairlineBorder)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Surface(shape = RoundedCornerShape(6.dp), color = CobaltContainer) {
                    Text(
                        text = dilemma.category.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = CobaltPrimary,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(text = dilemma.title, style = MaterialTheme.typography.headlineSmall, color = InkPrimary)
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = dilemma.prompt, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                Spacer(modifier = Modifier.height(16.dp))

                dilemma.choices.forEachIndexed { idx, choice ->
                    Surface(
                        onClick = { onSelectChoice(choice) },
                        shape = MaterialTheme.shapes.medium,
                        color = SoftStoneSurface,
                        border = BorderStroke(1.dp, HairlineBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 5.dp)
                            .testTag("dilemma_choice_$idx")
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(text = choice.label, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CareerFinaleDialog(
    summary: HallOfFameEntity,
    hallOfFame: List<HallOfFameEntity>,
    onStartNewCareer: () -> Unit
) {
    val sortedLeaderboard = hallOfFame.ifEmpty { listOf(summary) }
    val placementIndex = sortedLeaderboard.indexOfFirst {
        it.artistName == summary.artistName && it.careerScore == summary.careerScore && it.completedAt == summary.completedAt
    }.let { if (it >= 0) it + 1 else 1 }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false, usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = PureWhiteSurface,
            border = BorderStroke(1.dp, HairlineBorder)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hall_fame),
                    contentDescription = "Music Hall of Fame gold plaque",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(14.dp))
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "CAREER ARCHIVE • RANK #$placementIndex OF ${sortedLeaderboard.size}",
                        style = MaterialTheme.typography.labelSmall,
                        color = WarmAmber,
                        fontWeight = FontWeight.Bold
                    )
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = AmberContainer
                    ) {
                        Text(
                            text = "Grade ${summary.careerGrade}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = WarmAmber,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(text = summary.artistName, style = MaterialTheme.typography.headlineMedium, color = InkPrimary)
                Text(
                    text = "${summary.legacyRank} • ${summary.genre.displayName} (${summary.yearsActive})",
                    style = MaterialTheme.typography.titleSmall,
                    color = CobaltPrimary
                )
                if (summary.legacyContext.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = summary.legacyContext,
                        style = MaterialTheme.typography.bodySmall,
                        color = InkSecondary
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))

                Surface(shape = RoundedCornerShape(12.dp), color = SoftStoneSurface) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FinaleStatLine("Career Score", SimulationEngine.formatCount(summary.careerScore))
                        FinaleStatLine("Final Net Worth", SimulationEngine.formatMoney(summary.finalNetWorth))
                        FinaleStatLine("Total Fanbase", SimulationEngine.formatCount(summary.totalFans))
                        FinaleStatLine("Peak Fame", "${summary.peakFame}/100")
                        FinaleStatLine("#1 Chart Hits", summary.numberOneHits.toString())
                        FinaleStatLine("Avg Critic Score", "${summary.avgCriticScore}/100")
                        FinaleStatLine("Signature Release", summary.bestSongTitle)
                    }
                }

                if (sortedLeaderboard.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "All-Time Past Careers Ranking",
                        style = MaterialTheme.typography.titleSmall,
                        color = InkPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        sortedLeaderboard.take(5).forEachIndexed { idx, entry ->
                            RankedCareerRow(
                                rank = idx + 1,
                                entry = entry,
                                isHighlighted = (idx + 1) == placementIndex
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = onStartNewCareer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("start_new_era_button"),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = CobaltPrimary)
                ) {
                    Text("Start New 2000 Career", color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun FinaleStatLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = InkMuted)
        Text(text = value, style = MaterialTheme.typography.labelLarge, color = InkPrimary)
    }
}

@Composable
fun PreCareerTutorialDialog(
    onComplete: () -> Unit
) {
    val steps = listOf(
        Triple(
            "1 / 3 • THE 2000–2030 ERA",
            "30 Years, Real-Time Pace",
            "Every career begins in January 2000 and runs to 2030 at ~36 real minutes per in-game year (with Pause and speed toggles). Your starting Genre shapes which eras surge or cool down—moving from 2000s CDs to Digital Downloads and Streaming."
        ),
        Triple(
            "2 / 3 • STUDIO CRAFT & TITLE FIT",
            "No Hand-Holding in the Booth",
            "In the Studio, you balance Hook & Catchiness, Hype & Marketing, Lyrical Depth, and Production Craft. Catchy hooks and marketing chase radio chart peaks, while lyrics and craft win critics. Naming your song or album to match its chosen Theme also boosts hit and critical resonance."
        ),
        Triple(
            "3 / 3 • LABELS, FALL-OFF & LEGACY",
            "Build Momentum Across Eras",
            "Sign random Record Label offers tailored to your background, keep Top 40 hit singles coming to stay ahead of the 120-day Fall-Off timer, and handle pivotal career crossroads without stat spoilers."
        )
    )
    var stepIndex by remember { mutableIntStateOf(0) }

    Dialog(
        onDismissRequest = onComplete,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false, usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = PureWhiteSurface,
            border = BorderStroke(1.dp, HairlineBorder)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                AnimatedContent(
                    targetState = stepIndex,
                    transitionSpec = {
                        (slideInHorizontally { it / 3 } + fadeIn(tween(200)))
                            .togetherWith(slideOutHorizontally { -it / 3 } + fadeOut(tween(150)))
                    },
                    label = "tutorial_step"
                ) { idx ->
                    val current = steps[idx]
                    Column {
                        Surface(shape = RoundedCornerShape(6.dp), color = CobaltContainer) {
                            Text(
                                text = current.first,
                                style = MaterialTheme.typography.labelSmall,
                                color = CobaltPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(text = current.second, style = MaterialTheme.typography.headlineSmall, color = InkPrimary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = current.third, style = MaterialTheme.typography.bodyMedium, color = InkSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onComplete,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("tutorial_skip_button"),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Text("Skip")
                    }
                    Button(
                        onClick = {
                            if (stepIndex < steps.lastIndex) stepIndex++ else onComplete()
                        },
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("tutorial_next_button"),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(containerColor = CobaltPrimary)
                    ) {
                        Text(if (stepIndex < steps.lastIndex) "Next" else "Enter 2000")
                    }
                }
            }
        }
    }
}
