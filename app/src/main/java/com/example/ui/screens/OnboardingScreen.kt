package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.R
import com.example.data.local.HallOfFameEntity
import com.example.data.model.ArtistBackground
import com.example.data.model.MusicGenre
import com.example.engine.SimulationEngine
import com.example.ui.components.EditorialCard
import com.example.ui.components.RankedCareerRow
import com.example.ui.theme.AlabasterBg
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.CobaltContainer
import com.example.ui.theme.CobaltPrimary
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.HairlineBorder
import com.example.ui.theme.InkMuted
import com.example.ui.theme.InkPrimary
import com.example.ui.theme.InkSecondary
import com.example.ui.theme.PureWhiteSurface
import com.example.ui.theme.SoftStoneSurface
import com.example.ui.theme.VermilionCoral
import com.example.ui.theme.WarmAmber

@Composable
fun OnboardingScreen(
    hallOfFame: List<HallOfFameEntity>,
    onStartCareer: (artistName: String, background: ArtistBackground, genre: MusicGenre) -> Unit,
    onOpenTutorial: () -> Unit
) {
    var artistName by remember { mutableStateOf("Alex Mercer") }
    var selectedBackground by remember { mutableStateOf(ArtistBackground.BEDROOM_PRODIGY) }
    var selectedGenre by remember { mutableStateOf(MusicGenre.POP) }
    var showHallOfFame by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = AlabasterBg
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                // Hero Editorial Banner
                EditorialCard {
                    Image(
                        painter = painterResource(id = R.drawable.img_era_banner),
                        contentDescription = "Music eras from Y2K CDs to modern streaming",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = CoralContainer
                        ) {
                            Text(
                                text = "JANUARY 2000 → 2030",
                                style = MaterialTheme.typography.labelSmall,
                                color = VermilionCoral,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = SoftStoneSurface
                        ) {
                            Text(
                                text = "30-Year Career • 36m/yr",
                                style = MaterialTheme.typography.labelSmall,
                                color = InkSecondary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Resonance",
                        style = MaterialTheme.typography.displaySmall,
                        color = InkPrimary
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Shape a 30-year musical legacy from Y2K CD shops to 2030 viral algorithms. Pick your background, negotiate record label deals, and define your sound.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = InkSecondary
                    )
                }
            }

            item {
                EditorialCard {
                    Text(
                        text = "1. Artist Identity & Background",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = artistName,
                        onValueChange = { artistName = it },
                        label = { Text("Stage or Band Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("artist_name_input")
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Starting Background (Shapes Cash, Fame & Label Deals)",
                        style = MaterialTheme.typography.labelLarge,
                        color = InkSecondary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ArtistBackground.entries.forEach { bg ->
                            val isSelected = selectedBackground == bg
                            val cardBg by animateColorAsState(
                                targetValue = if (isSelected) CobaltContainer else SoftStoneSurface,
                                label = "bg_card_color"
                            )
                            val borderColor by animateColorAsState(
                                targetValue = if (isSelected) CobaltPrimary else HairlineBorder,
                                label = "bg_border_color"
                            )
                            Surface(
                                onClick = { selectedBackground = bg },
                                shape = RoundedCornerShape(12.dp),
                                color = cardBg,
                                border = BorderStroke(if (isSelected) 1.8.dp else 1.dp, borderColor),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow))
                                    .testTag("background_card_${bg.name.lowercase()}")
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            if (bg.tier >= 3) {
                                                Icon(
                                                    imageVector = Icons.Filled.Star,
                                                    contentDescription = null,
                                                    tint = WarmAmber,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                            }
                                            Text(
                                                text = bg.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                color = if (isSelected) CobaltPrimary else InkPrimary
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = if (bg.tier >= 3) AmberContainer else PureWhiteSurface
                                        ) {
                                            Text(
                                                text = bg.leverageBadge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (bg.tier >= 3) WarmAmber else InkSecondary,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = bg.tagline,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = InkSecondary
                                    )
                                    Spacer(modifier = Modifier.height(5.dp))
                                    Text(
                                        text = "Start: ${SimulationEngine.formatMoney(bg.startingCash)} • Fame ${bg.startingFame} • +${SimulationEngine.formatCount(bg.bonusFans)} fans",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) CobaltPrimary else InkMuted
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "2. Choose Your Primary Genre",
                        style = MaterialTheme.typography.titleLarge,
                        color = InkPrimary
                    )
                    Text(
                        text = "Your genre determines market waves from 2000 to 2030, studio production sweet spots, critic expectations, and career events.",
                        style = MaterialTheme.typography.bodySmall,
                        color = InkMuted
                    )

                    MusicGenre.entries.forEach { genre ->
                        val isSelected = selectedGenre == genre
                        val genreBg by animateColorAsState(
                            targetValue = if (isSelected) CobaltContainer else PureWhiteSurface,
                            label = "genre_bg"
                        )
                        val genreBorder by animateColorAsState(
                            targetValue = if (isSelected) CobaltPrimary else HairlineBorder,
                            label = "genre_border"
                        )
                        Surface(
                            onClick = { selectedGenre = genre },
                            shape = MaterialTheme.shapes.large,
                            color = genreBg,
                            border = BorderStroke(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = genreBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("genre_card_${genre.name.lowercase()}")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.MusicNote,
                                            contentDescription = null,
                                            tint = if (isSelected) CobaltPrimary else InkMuted,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = genre.displayName,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (isSelected) CobaltPrimary else InkPrimary
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isSelected) CobaltPrimary else SoftStoneSurface
                                    ) {
                                        Text(
                                            text = "${SimulationEngine.formatCount(genre.startingFans + selectedBackground.bonusFans)} fans",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) Color.White else InkMuted,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = genre.tagline,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = InkSecondary
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Y2K Climate: ${genre.y2kClimate}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isSelected) CobaltPrimary else InkMuted
                                )
                            }
                        }
                    }
                }
            }

            item {
                Button(
                    onClick = { onStartCareer(artistName, selectedBackground, selectedGenre) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("start_career_button"),
                    shape = MaterialTheme.shapes.medium,
                    colors = ButtonDefaults.buttonColors(containerColor = CobaltPrimary)
                ) {
                    Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Launch Career in Jan 2000",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onOpenTutorial,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("open_tutorial_button"),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(imageVector = Icons.AutoMirrored.Filled.HelpOutline, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Producer's Guide (Tutorial)")
                }

                if (hallOfFame.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { showHallOfFame = !showHallOfFame },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("toggle_hof_button"),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(imageVector = Icons.Filled.EmojiEvents, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (showHallOfFame) "Hide Hall of Fame" else "Past Legends (${hallOfFame.size})")
                    }
                }
            }

            if (showHallOfFame && hallOfFame.isNotEmpty()) {
                item {
                    EditorialCard {
                        Text("Past Careers Ranking", style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            hallOfFame.forEachIndexed { index, entry ->
                                RankedCareerRow(rank = index + 1, entry = entry)
                            }
                        }
                    }
                }
            }
        }
    }
}
