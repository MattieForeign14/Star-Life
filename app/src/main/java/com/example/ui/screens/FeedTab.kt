package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Hotel
import androidx.compose.material.icons.filled.MicExternalOn
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CareerEntity
import com.example.data.local.FeedEventEntity
import com.example.data.local.ReleaseEntity
import com.example.engine.SimulationEngine
import com.example.ui.components.EditorialCard
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.SoftStoneSurface
import com.example.ui.theme.StudioEmerald
import com.example.ui.theme.VermilionCoral
import com.example.ui.theme.WarmAmber

@Composable
fun FeedTab(
    career: CareerEntity,
    releases: List<ReleaseEntity>,
    feedEvents: List<FeedEventEntity>,
    onLifeAction: (String) -> Unit,
    onGoToStudio: () -> Unit
) {
    val date = SimulationEngine.dayIndexToEraDate(career.currentDayIndex)
    val trendMult = SimulationEngine.getGenreTrendMultiplier(career.genre, date.year)
    val trendLabel = SimulationEngine.describeTrendHeat(trendMult)
    val activeChartingCount = releases.count { it.currentChartPosition < 999 }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            // Career Pulse & Era Snapshot Card
            EditorialCard(
                modifier = Modifier.animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${career.genre.displayName} Market: $trendLabel",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = date.eraPhase.economyDescription,
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Button(
                        onClick = onGoToStudio,
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(containerColor = CobaltPrimary),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("quick_studio_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.MusicNote,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Record")
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                val fallOff = SimulationEngine.getFallOffStatus(career)
                val monthlyUpkeep = SimulationEngine.calculateMonthlyExpenses(career)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MiniInfoBox(
                        label = "Charting Now",
                        value = "$activeChartingCount releases",
                        modifier = Modifier.weight(1f)
                    )
                    MiniInfoBox(
                        label = "Hit Clock",
                        value = when {
                            !fallOff.isActive -> "No Hit Yet"
                            fallOff.isFallingOff -> "Falling Off"
                            else -> "${fallOff.daysRemaining}d Safe"
                        },
                        modifier = Modifier.weight(1f)
                    )
                    MiniInfoBox(
                        label = "Upkeep / Mo",
                        value = "-${SimulationEngine.formatMoney(monthlyUpkeep)}",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item {
            // BitLife-style Daily Life Actions
            EditorialCard {
                Text(
                    text = "Life & Hustle Actions",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LifeActionButton(
                        title = "Play Gig",
                        subtitle = "-20 Eng • +$$",
                        icon = Icons.Filled.MicExternalOn,
                        onClick = { onLifeAction("gig") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("action_gig_button")
                    )
                    LifeActionButton(
                        title = "Practice",
                        subtitle = "-15 Eng • +Skill",
                        icon = Icons.Filled.Tune,
                        onClick = { onLifeAction("practice") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("action_practice_button")
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LifeActionButton(
                        title = "Promo",
                        subtitle = "-$600 • +Hype",
                        icon = Icons.Filled.Campaign,
                        onClick = { onLifeAction("promo") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("action_promo_button")
                    )
                    LifeActionButton(
                        title = "Rest",
                        subtitle = "+40 Energy",
                        icon = Icons.Filled.Hotel,
                        onClick = { onLifeAction("rest") },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("action_rest_button")
                    )
                }
            }
        }

        item {
            Text(
                text = "Career Timeline (2000–2030)",
                style = MaterialTheme.typography.titleLarge,
                color = InkPrimary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(feedEvents, key = { it.id }) { event ->
            FeedEventCard(
                event = event,
                modifier = Modifier.animateItem()
            )
        }
    }
}

@Composable
private fun MiniInfoBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = SoftStoneSurface
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = InkMuted)
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = value, style = MaterialTheme.typography.labelLarge, color = InkPrimary)
        }
    }
}

@Composable
private fun LifeActionButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(58.dp),
        shape = MaterialTheme.shapes.medium,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = CobaltPrimary,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(text = title, style = MaterialTheme.typography.labelLarge, color = InkPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.labelSmall, color = InkMuted)
        }
    }
}

@Composable
private fun FeedEventCard(
    event: FeedEventEntity,
    modifier: Modifier = Modifier
) {
    val (badgeBg, badgeFg) = when (event.category) {
        "RELEASE" -> CobaltContainer to CobaltPrimary
        "CHART" -> CoralContainer to VermilionCoral
        "ERA" -> AmberContainer to WarmAmber
        "LIFE" -> EmeraldContainer to StudioEmerald
        else -> SoftStoneSurface to InkSecondary
    }
    val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
    val mLabel = monthNames.getOrElse(event.month - 1) { "Jan" }

    EditorialCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(shape = RoundedCornerShape(6.dp), color = badgeBg) {
                Text(
                    text = event.category,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = badgeFg,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
            Text(
                text = "$mLabel ${event.year}",
                style = MaterialTheme.typography.labelSmall,
                color = InkMuted
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = event.title, style = MaterialTheme.typography.titleMedium, color = InkPrimary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = event.description, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
        if (event.impactSummary.isNotBlank()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = event.impactSummary,
                style = MaterialTheme.typography.labelSmall,
                color = badgeFg
            )
        }
    }
}
