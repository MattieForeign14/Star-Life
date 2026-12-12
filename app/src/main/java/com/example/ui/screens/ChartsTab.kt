package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CareerEntity
import com.example.data.local.ReleaseEntity
import com.example.data.model.ChartRow
import com.example.data.model.ReleaseType
import com.example.engine.SimulationEngine
import com.example.ui.components.EditorialCard
import com.example.ui.components.ReceptionBadge
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhiteSurface
import com.example.ui.theme.SoftStoneSurface
import com.example.ui.theme.StudioEmerald
import com.example.ui.theme.VermilionCoral
import com.example.ui.theme.WarmAmber

@Composable
fun ChartsTab(
    career: CareerEntity,
    releases: List<ReleaseEntity>
) {
    var showDiscography by remember { mutableStateOf(false) }
    var chartType by remember { mutableStateOf(ReleaseType.SINGLE) }
    val eraDate = SimulationEngine.dayIndexToEraDate(career.currentDayIndex)
    val chartRows = remember(chartType, eraDate.year, releases) {
        SimulationEngine.buildSimulatedChart(chartType, eraDate.year, releases)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SubNavPill(
                    label = "Live Charts",
                    selected = !showDiscography,
                    onClick = { showDiscography = false },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("charts_live_tab")
                )
                SubNavPill(
                    label = "Discography (${releases.size})",
                    selected = showDiscography,
                    onClick = { showDiscography = true },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("charts_discography_tab")
                )
            }
        }

        if (!showDiscography) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SubNavPill(
                        label = "Hot 100 Singles",
                        selected = chartType == ReleaseType.SINGLE,
                        onClick = { chartType = ReleaseType.SINGLE },
                        modifier = Modifier.weight(1f)
                    )
                    SubNavPill(
                        label = "Top 200 Albums",
                        selected = chartType == ReleaseType.ALBUM,
                        onClick = { chartType = ReleaseType.ALBUM },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            items(chartRows, key = { "${it.rank}_${it.title}" }) { row ->
                ChartLeaderboardRow(row = row, modifier = Modifier.animateItem())
            }
        } else {
            if (releases.isEmpty()) {
                item {
                    EditorialCard {
                        Text(
                            text = "No Releases Yet",
                            style = MaterialTheme.typography.titleMedium,
                            color = InkPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Head to the Studio tab to record your debut single or album and track its chart peak, critic consensus, and profit.",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                }
            } else {
                items(releases, key = { it.id }) { release ->
                    DiscographyCard(release = release, modifier = Modifier.animateItem())
                }
            }
        }
    }
}

@Composable
private fun SubNavPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) CobaltPrimary else PureWhiteSurface,
        label = "subnav_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) Color.White else InkPrimary,
        label = "subnav_fg"
    )
    Surface(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = MaterialTheme.shapes.medium,
        color = bg,
        border = if (selected) null else BorderStroke(1.dp, HairlineBorder)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = fg
            )
        }
    }
}

@Composable
private fun ChartLeaderboardRow(
    row: ChartRow,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = if (row.isPlayer) CobaltContainer else PureWhiteSurface,
        border = BorderStroke(
            width = if (row.isPlayer) 1.5.dp else 1.dp,
            color = if (row.isPlayer) CobaltPrimary else HairlineBorder
        ),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "#${row.rank.toString().padStart(2, '0')}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = when {
                    row.rank == 1 -> VermilionCoral
                    row.isPlayer -> CobaltPrimary
                    else -> InkMuted
                },
                modifier = Modifier.width(44.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = row.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = InkPrimary
                )
                Text(
                    text = "${row.artistName} • ${row.genre}",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (row.isPlayer) CobaltPrimary else InkMuted
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${row.weeksOnChart}w",
                    style = MaterialTheme.typography.labelMedium,
                    color = InkSecondary
                )
                Text(
                    text = "Critics ${row.criticScore}",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
            }
        }
    }
}

@Composable
private fun DiscographyCard(
    release: ReleaseEntity,
    modifier: Modifier = Modifier
) {
    val netProfit = release.grossRevenue - release.productionCost
    val peakLabel = if (release.peakChartPosition < 999) "#${release.peakChartPosition}" else "Uncharted"
    val currentLabel = if (release.currentChartPosition < 999) "Now #${release.currentChartPosition}" else "Off Chart"

    EditorialCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(6.dp), color = SoftStoneSurface) {
                    Text(
                        text = release.type.label.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = InkSecondary,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${release.releaseYear}",
                    style = MaterialTheme.typography.labelSmall,
                    color = InkMuted
                )
            }
            ReceptionBadge(archetype = release.receptionArchetype)
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(text = release.title, style = MaterialTheme.typography.titleLarge, color = InkPrimary)
        Text(
            text = "${release.genre.displayName} • ${release.theme} • $currentLabel",
            style = MaterialTheme.typography.bodySmall,
            color = InkMuted
        )

        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatMiniBox(
                label = "Chart Peak",
                value = peakLabel,
                valueColor = if (release.peakChartPosition <= 10) VermilionCoral else InkPrimary,
                modifier = Modifier.weight(1f)
            )
            StatMiniBox(
                label = "Critics",
                value = "${release.criticScore}/100",
                valueColor = if (release.criticScore >= 80) WarmAmber else InkPrimary,
                modifier = Modifier.weight(1f)
            )
            StatMiniBox(
                label = "Net Profit",
                value = SimulationEngine.formatMoney(netProfit),
                valueColor = if (netProfit >= 0) StudioEmerald else VermilionCoral,
                modifier = Modifier.weight(1.1f)
            )
        }
    }
}

@Composable
private fun StatMiniBox(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = SoftStoneSurface
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = InkMuted)
            Text(
                text = value,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = valueColor
            )
        }
    }
}
