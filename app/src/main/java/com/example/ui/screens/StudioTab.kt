package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CareerEntity
import com.example.data.local.ReleaseEntity
import com.example.data.model.ReleaseType
import com.example.engine.SimulationEngine
import com.example.ui.components.EditorialCard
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
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudioTab(
    career: CareerEntity,
    releases: List<ReleaseEntity>,
    onProduceRelease: (
        type: ReleaseType,
        title: String,
        theme: String,
        hookSlider: Int,
        lyricsSlider: Int,
        productionSlider: Int,
        marketingSlider: Int,
        selectedSingleIds: List<Long>
    ) -> Unit
) {
    var releaseType by remember { mutableStateOf(ReleaseType.SINGLE) }
    val themes = remember(career.genre) { SimulationEngine.getThemesForGenre(career.genre) }
    var selectedTheme by remember(career.genre) { mutableStateOf(themes.first().first) }
    var title by remember(career.id, releaseType) {
        mutableStateOf(SimulationEngine.generateRandomTitle(career.genre, releaseType, themes.first().first))
    }

    // 4 Game Dev Tycoon-style sliders normalized to 100%
    var hookWeight by remember { mutableIntStateOf(career.genre.idealHook) }
    var lyricsWeight by remember { mutableIntStateOf(career.genre.idealLyrics) }
    var productionWeight by remember { mutableIntStateOf(career.genre.idealProduction) }
    var marketingWeight by remember { mutableIntStateOf(career.genre.idealMarketing) }

    val availableSingles = remember(releases) {
        releases.filter { it.type == ReleaseType.SINGLE && !it.isOnAlbum }.take(6)
    }
    val selectedSingleIds = remember(releases) { mutableStateListOf<Long>() }

    fun normalizeSliders(changedIndex: Int, newValue: Int) {
        val clamped = newValue.coerceIn(5, 70)
        val vals = intArrayOf(hookWeight, lyricsWeight, productionWeight, marketingWeight)
        vals[changedIndex] = clamped
        val remainingTarget = 100 - clamped
        val otherIndices = (0..3).filter { it != changedIndex }
        val currentOtherSum = otherIndices.sumOf { vals[it] }.coerceAtLeast(1)

        var distributed = 0
        otherIndices.forEachIndexed { i, idx ->
            if (i == otherIndices.lastIndex) {
                vals[idx] = (remainingTarget - distributed).coerceAtLeast(0)
            } else {
                val share = ((vals[idx].toFloat() / currentOtherSum) * remainingTarget).roundToInt().coerceAtLeast(0)
                vals[idx] = share
                distributed += share
            }
        }
        hookWeight = vals[0]
        lyricsWeight = vals[1]
        productionWeight = vals[2]
        marketingWeight = vals[3]
    }

    val studio = SimulationEngine.getStudioTier(career.studioTier)
    val trackCount = if (releaseType == ReleaseType.SINGLE) 1 else (selectedSingleIds.size + 6).coerceIn(6, 12)
    val estimatedCost = if (releaseType == ReleaseType.SINGLE) {
        studio.singleCost
    } else {
        studio.albumBaseCost + (trackCount * 350L)
    }
    val energyCost = if (releaseType == ReleaseType.SINGLE) 18 else 32
    val canAfford = career.cash >= estimatedCost && career.energy >= energyCost

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialCard {
                Image(
                    painter = painterResource(id = R.drawable.img_studio_hero),
                    contentDescription = "Recording studio desk",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(126.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = studio.title,
                            style = MaterialTheme.typography.titleLarge,
                            color = InkPrimary
                        )
                        Text(
                            text = "Quality Bonus +${studio.qualityBonus.toInt()} • ${career.genre.displayName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = InkMuted
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                // Single vs Album Selector
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ReleaseTypeButton(
                        label = "Single (1 Track)",
                        selected = releaseType == ReleaseType.SINGLE,
                        icon = Icons.Filled.GraphicEq,
                        onClick = { releaseType = ReleaseType.SINGLE },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("select_single_tab")
                    )
                    ReleaseTypeButton(
                        label = "Album ($trackCount Tracks)",
                        selected = releaseType == ReleaseType.ALBUM,
                        icon = Icons.Filled.Album,
                        onClick = { releaseType = ReleaseType.ALBUM },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("select_album_tab")
                    )
                }
            }
        }

        item {
            EditorialCard {
                Text(
                    text = "Title & Concept",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("${releaseType.label} Title") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("release_title_input")
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = { title = SimulationEngine.generateRandomTitle(career.genre, releaseType, selectedTheme) },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("randomize_title_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Casino,
                            contentDescription = "Generate random title",
                            tint = CobaltPrimary
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "${career.genre.displayName} Theme",
                    style = MaterialTheme.typography.labelLarge,
                    color = InkSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    themes.forEach { (themeName, _) ->
                        FilterChip(
                            selected = selectedTheme == themeName,
                            onClick = { selectedTheme = themeName },
                            label = { Text(themeName, style = MaterialTheme.typography.bodySmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CobaltContainer,
                                selectedLabelColor = CobaltPrimary
                            )
                        )
                    }
                }
            }
        }

        item {
            // Game Dev Tycoon Creative Focus Sliders (no hand-holding hints)
            EditorialCard {
                Text(
                    text = "Studio Mix Allocation",
                    style = MaterialTheme.typography.titleMedium,
                    color = InkPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))

                AllocationSliderRow(
                    label = "Hook & Catchiness",
                    value = hookWeight,
                    accentColor = VermilionCoral,
                    onValueChange = { normalizeSliders(0, it) }
                )
                AllocationSliderRow(
                    label = "Hype & Marketing",
                    value = marketingWeight,
                    accentColor = VermilionCoral,
                    onValueChange = { normalizeSliders(3, it) }
                )
                AllocationSliderRow(
                    label = "Lyrical Depth",
                    value = lyricsWeight,
                    accentColor = CobaltPrimary,
                    onValueChange = { normalizeSliders(1, it) }
                )
                AllocationSliderRow(
                    label = "Production Craft",
                    value = productionWeight,
                    accentColor = StudioEmerald,
                    onValueChange = { normalizeSliders(2, it) }
                )
            }
        }

        item {
            AnimatedVisibility(visible = releaseType == ReleaseType.ALBUM && availableSingles.isNotEmpty()) {
                EditorialCard(
                    modifier = Modifier.animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
                ) {
                    Text(
                        text = "Include Existing Singles (Lead Tracks)",
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Bundle up to 6 released singles onto this album alongside 6 brand-new album cuts.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    availableSingles.forEach { single ->
                        val checked = selectedSingleIds.contains(single.id)
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Checkbox(
                                checked = checked,
                                onCheckedChange = { isChecked ->
                                    if (isChecked) selectedSingleIds.add(single.id)
                                    else selectedSingleIds.remove(single.id)
                                }
                            )
                            Text(
                                text = "${single.title} (Peak ${if (single.peakChartPosition < 999) "#${single.peakChartPosition}" else "Uncharted"})",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkPrimary
                            )
                        }
                    }
                }
            }
        }

        item {
            EditorialCard(
                containerColor = if (canAfford) PureWhiteSurface else CoralContainer
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Budget: ${SimulationEngine.formatMoney(estimatedCost)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (career.cash >= estimatedCost) InkPrimary else VermilionCoral
                        )
                        Text(
                            text = "Energy Cost: $energyCost% (You have ${career.energy}%)",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (career.energy >= energyCost) InkMuted else VermilionCoral
                        )
                    }
                    Button(
                        onClick = {
                            onProduceRelease(
                                releaseType,
                                title,
                                selectedTheme,
                                hookWeight,
                                lyricsWeight,
                                productionWeight,
                                marketingWeight,
                                selectedSingleIds.toList()
                            )
                        },
                        enabled = canAfford,
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(containerColor = CobaltPrimary),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("release_submit_button")
                    ) {
                        Text("Release ${releaseType.label}")
                    }
                }
            }
        }
    }
}

@Composable
private fun ReleaseTypeButton(
    label: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) CobaltPrimary else SoftStoneSurface,
        label = "release_type_bg"
    )
    val fg by animateColorAsState(
        targetValue = if (selected) Color.White else InkPrimary,
        label = "release_type_fg"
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
            modifier = Modifier.padding(horizontal = 10.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = fg
            )
        }
    }
}

@Composable
private fun AllocationSliderRow(
    label: String,
    value: Int,
    accentColor: Color,
    onValueChange: (Int) -> Unit
) {
    Column(modifier = Modifier.padding(vertical = 2.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
            Text(
                text = "$value%",
                style = MaterialTheme.typography.labelMedium,
                color = accentColor
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onValueChange(it.roundToInt()) },
            valueRange = 5f..70f,
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor
            )
        )
    }
}
