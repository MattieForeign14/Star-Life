package com.example.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.CareerEntity
import com.example.data.local.HallOfFameEntity
import com.example.data.model.LabelDealOffer
import com.example.data.model.MusicGenre
import com.example.data.model.StudioTier
import com.example.engine.SimulationEngine
import com.example.ui.components.EditorialCard
import com.example.ui.components.RankedCareerRow
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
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

@Composable
fun CareerTab(
    career: CareerEntity,
    hallOfFame: List<HallOfFameEntity>,
    labelOffers: List<LabelDealOffer>,
    onSignLabelDeal: (LabelDealOffer) -> Unit,
    onRefreshLabelOffers: () -> Unit,
    onUpgradeStudio: (StudioTier) -> Unit,
    onRetireEarly: () -> Unit
) {
    val eraDate = SimulationEngine.dayIndexToEraDate(career.currentDayIndex)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            EditorialCard(
                modifier = Modifier.animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.BusinessCenter,
                            contentDescription = null,
                            tint = CobaltPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Record Labels & Deals",
                                style = MaterialTheme.typography.titleLarge,
                                color = InkPrimary
                            )
                            Text(
                                text = "${career.originPersona} • Tier ${career.backgroundTier} Leverage",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkMuted
                            )
                        }
                    }
                    if (career.signedLabelName == null) {
                        TextButton(
                            onClick = onRefreshLabelOffers,
                            modifier = Modifier.testTag("refresh_label_offers_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = "Refresh label deals",
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Scout")
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                if (career.signedLabelName != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CobaltContainer,
                        border = BorderStroke(1.dp, CobaltPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = career.signedLabelName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = CobaltPrimary
                                )
                                Surface(shape = RoundedCornerShape(6.dp), color = PureWhiteSurface) {
                                    Text(
                                        text = "${career.labelReleasesLeft} releases left",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CobaltPrimary,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Royalty Split: Label takes ${career.labelCutPercent}% (You keep ${100 - career.labelCutPercent}%) • Promo Boost +${career.labelMarketingBoost} chart reach",
                                style = MaterialTheme.typography.bodySmall,
                                color = InkSecondary
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Currently Independent (keep 100% royalties). Signing a label gives upfront cash and chart reach for a set number of releases.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        labelOffers.forEachIndexed { idx, offer ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = SoftStoneSurface,
                                border = BorderStroke(1.dp, HairlineBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = offer.labelName,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = InkPrimary
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (offer.tierLabel.contains("Major")) AmberContainer else PureWhiteSurface
                                        ) {
                                            Text(
                                                text = offer.tierLabel,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (offer.tierLabel.contains("Major")) WarmAmber else InkSecondary,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = offer.pitchSummary,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkMuted
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = "+${SimulationEngine.formatMoney(offer.advanceCash)} Advance",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = StudioEmerald
                                            )
                                            Text(
                                                text = "${offer.labelCutPercent}% split • +${offer.marketingBoost} reach • ${offer.contractReleases} rel",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = InkSecondary
                                            )
                                        }
                                        Button(
                                            onClick = { onSignLabelDeal(offer) },
                                            colors = ButtonDefaults.buttonColors(containerColor = CobaltPrimary),
                                            modifier = Modifier
                                                .height(44.dp)
                                                .testTag("sign_label_button_$idx")
                                        ) {
                                            Text("Sign", color = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            EditorialCard {
                Text(
                    text = "Artist Craft & Reputation",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                SkillBarRow("Songwriting", career.songwritingSkill)
                SkillBarRow("Production", career.productionSkill)
                SkillBarRow("Stage Performance", career.performanceSkill)
                SkillBarRow("Marketing Savvy", career.marketingSkill)
                SkillBarRow("Critic Credibility", career.credibility)
            }
        }

        item {
            EditorialCard {
                Text(
                    text = "${eraDate.year} Genre Market Radar",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Current Era: ${eraDate.eraPhase.title} (${eraDate.eraPhase.yearsLabel})",
                    style = MaterialTheme.typography.bodySmall,
                    color = InkMuted
                )
                Spacer(modifier = Modifier.height(10.dp))
                MusicGenre.entries.forEach { genre ->
                    val mult = SimulationEngine.getGenreTrendMultiplier(genre, eraDate.year)
                    val label = SimulationEngine.describeTrendHeat(mult)
                    val isYours = genre == career.genre
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isYours) "${genre.displayName} (Your Genre)" else genre.displayName,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isYours) CobaltPrimary else InkPrimary
                        )
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isYours) CobaltContainer else SoftStoneSurface
                        ) {
                            Text(
                                text = "$label (${String.format("%.2fx", mult)})",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isYours) CobaltPrimary else InkSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
        }

        item {
            EditorialCard {
                Text(
                    text = "Studio Upgrades",
                    style = MaterialTheme.typography.titleLarge,
                    color = InkPrimary
                )
                Spacer(modifier = Modifier.height(8.dp))
                StudioTier.entries.forEach { tier ->
                    val owned = career.studioTier >= tier.tierIndex
                    val canUpgrade = career.studioTier == tier.tierIndex - 1 && career.cash >= tier.upgradeCost
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = tier.title, style = MaterialTheme.typography.titleSmall, color = InkPrimary)
                            Text(text = tier.subtitle, style = MaterialTheme.typography.bodySmall, color = InkMuted)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        if (owned) {
                            Surface(shape = RoundedCornerShape(8.dp), color = EmeraldContainer) {
                                Text(
                                    text = "Owned",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = StudioEmerald,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        } else {
                            Button(
                                onClick = { onUpgradeStudio(tier) },
                                enabled = canUpgrade,
                                colors = ButtonDefaults.buttonColors(containerColor = CobaltPrimary),
                                modifier = Modifier
                                    .height(44.dp)
                                    .testTag("upgrade_studio_${tier.tierIndex}")
                            ) {
                                Text(SimulationEngine.formatMoney(tier.upgradeCost))
                            }
                        }
                    }
                }
            }
        }

        if (hallOfFame.isNotEmpty()) {
            item {
                EditorialCard {
                    Text(
                        text = "Past Careers Ranking (${hallOfFame.size})",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        hallOfFame.forEachIndexed { index, entry ->
                            RankedCareerRow(rank = index + 1, entry = entry)
                        }
                    }
                }
            }
        }

        item {
            OutlinedButton(
                onClick = onRetireEarly,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("retire_career_button"),
                shape = MaterialTheme.shapes.medium
            ) {
                Text("Retire & Archive Career to Hall of Fame", color = VermilionCoral)
            }
        }
    }
}

@Composable
private fun SkillBarRow(label: String, value: Int) {
    val animatedProgress by animateFloatAsState(
        targetValue = (value / 100f).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "skill_bar"
    )
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodySmall, color = InkSecondary)
            Text(text = "$value/100", style = MaterialTheme.typography.labelMedium, color = InkPrimary)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = CobaltPrimary,
            trackColor = SoftStoneSurface
        )
    }
}
