package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.MilitaryTech
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.DutchMysteryContent
import com.example.engine.MurdokuScoring
import com.example.model.Difficulty
import com.example.model.PersonGender
import com.example.model.PuzzleSummary
import com.example.ui.DailyPuzzleUiState
import com.example.ui.DifficultyStat
import com.example.ui.StatsUiState
import com.example.ui.components.CluedokuComicCard
import com.example.ui.components.PersonPortraitAvatar
import com.example.ui.components.cluedokuBackdropBrush
import com.example.ui.components.cluedokuBorderColor
import com.example.ui.components.cluedokuInkColor
import com.example.ui.theme.CluedokuCoral
import com.example.ui.theme.CluedokuCream
import com.example.ui.theme.FredokaFamily
import com.example.ui.theme.JetBrainsMonoFamily
import java.util.Locale

@Composable
fun StatsScreen(
    stats: StatsUiState,
    dailyPuzzleState: DailyPuzzleUiState,
    detectiveName: String,
    detectiveAvatarId: Int,
    darkTheme: Boolean = isSystemInDarkTheme(),
    onStartPlaying: () -> Unit,
    onOpenPuzzle: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val gender = DutchMysteryContent.detectiveProfiles
        .firstOrNull { it.avatarId == detectiveAvatarId }?.gender ?: PersonGender.MAN
    var selectedSection by remember { mutableIntStateOf(0) } // 0 = Overzicht, 1 = Ranglijst
    var leaderboardDiffFilter by remember { mutableStateOf<Difficulty?>(null) }

    val cardBorder = cluedokuBorderColor(darkTheme)
    val cardShadow = cluedokuInkColor(darkTheme)
    val cardBg = if (darkTheme) MaterialTheme.colorScheme.surface else Color.White

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(cluedokuBackdropBrush(darkTheme))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 1040.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Statistieken & Ranglijst",
                fontFamily = FredokaFamily,
                style = MaterialTheme.typography.headlineMedium
            )

            // Detective overzichtskaart met circulaire voortgangsmeter & rang
            CluedokuComicCard(
                cornerRadius = 18.dp,
                backgroundColor = if (darkTheme) MaterialTheme.colorScheme.surface else CluedokuCream,
                borderColor = cardBorder,
                shadowColor = cardShadow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            PersonPortraitAvatar(
                                avatarId = detectiveAvatarId,
                                gender = gender,
                                ringColor = MaterialTheme.colorScheme.secondary,
                                size = 52.dp,
                                darkTheme = darkTheme
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "Dossier van $detectiveName",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        shape = RoundedCornerShape(999.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.MilitaryTech,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = stats.currentRank.titleNl,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                    }
                                    Text(
                                        text = "${stats.totalScore} pt",
                                        fontFamily = JetBrainsMonoFamily,
                                        fontWeight = FontWeight.Bold,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Text(
                                    text = "${stats.totalSolved} van ${stats.totalAvailable} zaken opgelost • ${formatLongDuration(stats.totalTimePlayedSeconds)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        CompletionRingGauge(
                            percent = stats.overallCompletionPercent,
                            modifier = Modifier.testTag("overall_completion_gauge")
                        )
                    }

                    // Voortgang naar volgende detectiverang
                    val nextRank = stats.nextRank
                    if (nextRank != null) {
                        val span = (nextRank.minPoints - stats.currentRank.minPoints).coerceAtLeast(1)
                        val progressInRank = ((stats.totalScore - stats.currentRank.minPoints).toFloat() / span.toFloat()).coerceIn(0f, 1f)
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Volgende rang: ${nextRank.titleNl}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = "${stats.totalScore} / ${nextRank.minPoints} pt",
                                    fontFamily = JetBrainsMonoFamily,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            LinearProgressIndicator(
                                progress = { progressInRank },
                                color = MaterialTheme.colorScheme.secondary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        }
                    } else {
                        Text(
                            text = "Hoogste rang bereikt: Meesterdetective!",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.tertiary
                        )
                    }
                }
            }

            // Tab-kiezer: Overzicht vs Ranglijst
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedSection == 0,
                    onClick = { selectedSection = 0 },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("stats_tab_overview")
                ) {
                    Text("Overzicht")
                }
                SegmentedButton(
                    selected = selectedSection == 1,
                    onClick = { selectedSection = 1 },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("stats_tab_leaderboard")
                ) {
                    Text("Ranglijst (${stats.leaderboardEntries.size})")
                }
            }

            if (selectedSection == 0) {
                // Dagelijkse Puzzel Reeks kaart
                DailyStreakStatsCard(
                    dailyPuzzleState = dailyPuzzleState,
                    darkTheme = darkTheme,
                    onOpenDaily = { onOpenPuzzle(dailyPuzzleState.info.puzzleNumber) }
                )

                // Lege status tip wanneer er nog niets gespeeld is
                if (stats.totalPlayed == 0) {
                    CluedokuComicCard(
                        cornerRadius = 16.dp,
                        backgroundColor = MaterialTheme.colorScheme.secondaryContainer,
                        borderColor = cardBorder,
                        shadowColor = cardShadow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Nog geen zaken gespeeld",
                                fontFamily = FredokaFamily,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Text(
                                text = "Start een eerste Murdoku-puzzel om je totale gespeelde puzzels, punten, ranglijst en gemiddelde oplostijden bij te houden.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                            Button(
                                onClick = onStartPlaying,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CluedokuCoral,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("stats_start_first_puzzle_button")
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Begin met puzzelen", fontFamily = FredokaFamily)
                            }
                        }
                    }
                }

                // KPI-tegels
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val isWide = maxWidth >= 620.dp
                    if (isWide) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            StatKpiCard(
                                title = "Gespeelde puzzels",
                                value = "${stats.totalPlayed}",
                                subtitle = "${stats.totalSolved} opgelost • ${stats.inProgressCount} bezig",
                                icon = Icons.Rounded.FolderOpen,
                                accent = MaterialTheme.colorScheme.primary,
                                darkTheme = darkTheme,
                                modifier = Modifier.weight(1f).testTag("stat_total_played")
                            )
                            StatKpiCard(
                                title = "Voltooiingsratio",
                                value = formatPercent(stats.solvedOfPlayedPercent),
                                subtitle = "van gestarte zaken opgelost",
                                icon = Icons.Rounded.TrendingUp,
                                accent = MaterialTheme.colorScheme.tertiary,
                                darkTheme = darkTheme,
                                modifier = Modifier.weight(1f).testTag("stat_completion_rate")
                            )
                            StatKpiCard(
                                title = "Gem. oplostijd",
                                value = stats.averageSolveSeconds?.let { formatDuration(it) } ?: "—",
                                subtitle = "snelste: ${stats.fastestSolveSeconds?.let { formatDuration(it) } ?: "—"}",
                                icon = Icons.Rounded.Timer,
                                accent = MaterialTheme.colorScheme.secondary,
                                darkTheme = darkTheme,
                                modifier = Modifier.weight(1f).testTag("stat_avg_time")
                            )
                            StatKpiCard(
                                title = "Beste score",
                                value = stats.bestScore?.let { "$it pt" } ?: "—",
                                subtitle = "gem: ${stats.averageScore?.let { "$it pt" } ?: "—"}",
                                icon = Icons.Rounded.EmojiEvents,
                                accent = MaterialTheme.colorScheme.primary,
                                darkTheme = darkTheme,
                                modifier = Modifier.weight(1f).testTag("stat_best_score")
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StatKpiCard(
                                    title = "Gespeelde puzzels",
                                    value = "${stats.totalPlayed}",
                                    subtitle = "${stats.totalSolved} opgelost • ${stats.inProgressCount} bezig",
                                    icon = Icons.Rounded.FolderOpen,
                                    accent = MaterialTheme.colorScheme.primary,
                                    darkTheme = darkTheme,
                                    modifier = Modifier.weight(1f).testTag("stat_total_played")
                                )
                                StatKpiCard(
                                    title = "Voltooid (gestart)",
                                    value = formatPercent(stats.solvedOfPlayedPercent),
                                    subtitle = "${formatPercent(stats.overallCompletionPercent)} van totaal",
                                    icon = Icons.Rounded.TrendingUp,
                                    accent = MaterialTheme.colorScheme.tertiary,
                                    darkTheme = darkTheme,
                                    modifier = Modifier.weight(1f).testTag("stat_completion_rate")
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StatKpiCard(
                                    title = "Gem. oplostijd",
                                    value = stats.averageSolveSeconds?.let { formatDuration(it) } ?: "—",
                                    subtitle = "snelste: ${stats.fastestSolveSeconds?.let { formatDuration(it) } ?: "—"}",
                                    icon = Icons.Rounded.Timer,
                                    accent = MaterialTheme.colorScheme.secondary,
                                    darkTheme = darkTheme,
                                    modifier = Modifier.weight(1f).testTag("stat_avg_time")
                                )
                                StatKpiCard(
                                    title = "Beste score",
                                    value = stats.bestScore?.let { "$it pt" } ?: "—",
                                    subtitle = "gem: ${stats.averageScore?.let { "$it pt" } ?: "—"}",
                                    icon = Icons.Rounded.EmojiEvents,
                                    accent = MaterialTheme.colorScheme.primary,
                                    darkTheme = darkTheme,
                                    modifier = Modifier.weight(1f).testTag("stat_best_score")
                                )
                            }
                        }
                    }
                }

                // Per moeilijkheidsgraad sectie (2x2 op tablet, gestapeld op smartphone)
                Text(
                    text = "Prestaties per moeilijkheidsgraad",
                    fontFamily = FredokaFamily,
                    style = MaterialTheme.typography.titleLarge
                )

                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    if (maxWidth >= 640.dp) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            stats.difficultyStats.chunked(2).forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { item ->
                                        DifficultyStatCard(
                                            stat = item,
                                            darkTheme = darkTheme,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    if (pair.size == 1) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            stats.difficultyStats.forEach { item ->
                                DifficultyStatCard(stat = item, darkTheme = darkTheme)
                            }
                        }
                    }
                }
            } else {
                // RANGLIJST & PUNTENSYSTEEM SECTIE
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    if (maxWidth >= 720.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(modifier = Modifier.weight(1f)) { ScoringRulesCard(darkTheme = darkTheme) }
                            Box(modifier = Modifier.weight(1f)) { DetectiveRankLadderCard(totalScore = stats.totalScore, darkTheme = darkTheme) }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            ScoringRulesCard(darkTheme = darkTheme)
                            DetectiveRankLadderCard(totalScore = stats.totalScore, darkTheme = darkTheme)
                        }
                    }
                }

                Text(
                    text = "Top Scores Ranglijst",
                    fontFamily = FredokaFamily,
                    style = MaterialTheme.typography.titleLarge
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = leaderboardDiffFilter == null,
                        onClick = { leaderboardDiffFilter = null },
                        label = { Text("Alle (${stats.leaderboardEntries.size})") }
                    )
                    Difficulty.entries.forEach { diff ->
                        val count = stats.leaderboardEntries.count { it.difficulty == diff }
                        FilterChip(
                            selected = leaderboardDiffFilter == diff,
                            onClick = {
                                leaderboardDiffFilter = if (leaderboardDiffFilter == diff) null else diff
                            },
                            label = { Text("${diff.labelNl} ($count)") }
                        )
                    }
                }

                val filteredEntries = remember(stats.leaderboardEntries, leaderboardDiffFilter) {
                    val base = if (leaderboardDiffFilter == null) {
                        stats.leaderboardEntries
                    } else {
                        stats.leaderboardEntries.filter { it.difficulty == leaderboardDiffFilter }
                    }
                    base.take(25)
                }

                if (filteredEntries.isEmpty()) {
                    CluedokuComicCard(
                        cornerRadius = 16.dp,
                        backgroundColor = cardBg,
                        borderColor = cardBorder,
                        shadowColor = cardShadow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(34.dp)
                            )
                            Text(
                                text = "Nog geen scores in deze categorie",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Los zaken op om punten te verdienen en de hoogste scores op de ranglijst te zetten.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        if (maxWidth >= 700.dp) {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                filteredEntries.withIndex().chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        pair.forEach { indexed ->
                                            LeaderboardEntryCard(
                                                rank = indexed.index + 1,
                                                entry = indexed.value,
                                                darkTheme = darkTheme,
                                                onClick = { onOpenPuzzle(indexed.value.puzzleNumber) },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        if (pair.size == 1) {
                                            Spacer(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                filteredEntries.forEachIndexed { idx, entry ->
                                    LeaderboardEntryCard(
                                        rank = idx + 1,
                                        entry = entry,
                                        darkTheme = darkTheme,
                                        onClick = { onOpenPuzzle(entry.puzzleNumber) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun DailyStreakStatsCard(
    dailyPuzzleState: DailyPuzzleUiState,
    darkTheme: Boolean,
    onOpenDaily: () -> Unit
) {
    CluedokuComicCard(
        cornerRadius = 16.dp,
        backgroundColor = if (darkTheme) MaterialTheme.colorScheme.surface else Color.White,
        borderColor = cluedokuBorderColor(darkTheme),
        shadowColor = cluedokuInkColor(darkTheme),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("stats_daily_streak_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = CircleShape,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (dailyPuzzleState.currentStreak > 0) {
                                Icons.Rounded.LocalFireDepartment
                            } else {
                                Icons.Rounded.Today
                            },
                            contentDescription = "Dagelijkse Reeks",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Dagelijkse Reeks: ${dailyPuzzleState.currentStreak} ${if (dailyPuzzleState.currentStreak == 1) "dag" else "dagen"}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Beste reeks: ${dailyPuzzleState.bestStreak} • ${
                            if (dailyPuzzleState.isSolvedToday) {
                                "Vandaag voltooid (#${dailyPuzzleState.info.puzzleNumber})"
                            } else {
                                "Zaak #${dailyPuzzleState.info.puzzleNumber} staat klaar"
                            }
                        }",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            OutlinedButton(
                onClick = onOpenDaily,
                modifier = Modifier.testTag("stats_open_daily_button")
            ) {
                Text(if (dailyPuzzleState.isSolvedToday) "Bekijk" else "Speel")
            }
        }
    }
}

@Composable
private fun ScoringRulesCard(darkTheme: Boolean) {
    CluedokuComicCard(
        cornerRadius = 16.dp,
        backgroundColor = if (darkTheme) MaterialTheme.colorScheme.surface else Color.White,
        borderColor = cluedokuBorderColor(darkTheme),
        shadowColor = cluedokuInkColor(darkTheme),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Bolt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Puntensysteem",
                    fontFamily = FredokaFamily,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Text(
                text = "• Basispunten: Beginner 500 • Gevorderd 750 • Uitdagend 1.000 • Expert 1.400",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "• Snelheidsbonus: tot +400 t/m +1.000 punten afhankelijk van je oplostijd.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "• Pogingen: +300 in 1 keer goed, +100 bij 2 pogingen, -100 vanaf de 4e poging.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "• Hints (max ${MurdokuScoring.MAX_HINTS_PER_PUZZLE} per puzzel): +250 zonder hints, -120 per gebruikte hint.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DetectiveRankLadderCard(totalScore: Int, darkTheme: Boolean) {
    val current = MurdokuScoring.rankForTotalScore(totalScore)
    CluedokuComicCard(
        cornerRadius = 16.dp,
        backgroundColor = if (darkTheme) MaterialTheme.colorScheme.surface else Color.White,
        borderColor = cluedokuBorderColor(darkTheme),
        shadowColor = cluedokuInkColor(darkTheme),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Detectiverangen",
                style = MaterialTheme.typography.titleMedium
            )
            MurdokuScoring.ranks.forEach { rank ->
                val isCurrent = rank.levelNumber == current.levelNumber
                val unlocked = totalScore >= rank.minPoints
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            if (isCurrent) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.MilitaryTech,
                            contentDescription = null,
                            tint = when {
                                isCurrent -> MaterialTheme.colorScheme.primary
                                unlocked -> MaterialTheme.colorScheme.tertiary
                                else -> MaterialTheme.colorScheme.outline
                            },
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "${rank.levelNumber}. ${rank.titleNl}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                            color = if (unlocked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "${rank.minPoints} pt",
                        fontFamily = JetBrainsMonoFamily,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun LeaderboardEntryCard(
    rank: Int,
    entry: PuzzleSummary,
    darkTheme: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badgeBg = when (rank) {
        1 -> MaterialTheme.colorScheme.primary
        2 -> MaterialTheme.colorScheme.secondary
        3 -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val badgeFg = when (rank) {
        1 -> MaterialTheme.colorScheme.onPrimary
        2 -> MaterialTheme.colorScheme.onSecondary
        3 -> MaterialTheme.colorScheme.onTertiary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    CluedokuComicCard(
        cornerRadius = 14.dp,
        backgroundColor = if (darkTheme) MaterialTheme.colorScheme.surface else Color.White,
        borderColor = cluedokuBorderColor(darkTheme),
        shadowColor = cluedokuInkColor(darkTheme),
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .testTag("leaderboard_row_${entry.puzzleNumber}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                color = badgeBg,
                shape = CircleShape,
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "#$rank",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        color = badgeFg
                    )
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "#${entry.puzzleNumber} • ${entry.titleNl}",
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${entry.difficulty.labelNl} • ${formatDuration(entry.elapsedSeconds)} • ${maxOf(1, entry.attempts)} poging(en) • ${entry.hintsUsed}/${MurdokuScoring.MAX_HINTS_PER_PUZZLE} hints",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${entry.score}",
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "punten",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CompletionRingGauge(
    percent: Float,
    modifier: Modifier = Modifier
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant
    val progressColor = MaterialTheme.colorScheme.tertiary

    Box(
        modifier = modifier.size(72.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 7.dp.toPx()
            drawArc(
                color = trackColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            val sweep = (percent.coerceIn(0f, 100f) / 100f) * 360f
            if (sweep > 0f) {
                drawArc(
                    color = progressColor,
                    startAngle = -90f,
                    sweepAngle = sweep,
                    useCenter = false,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = formatPercent(percent),
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelMedium
            )
            Text(
                text = "totaal",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StatKpiCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    darkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    CluedokuComicCard(
        cornerRadius = 14.dp,
        backgroundColor = if (darkTheme) MaterialTheme.colorScheme.surface else Color.White,
        borderColor = cluedokuBorderColor(darkTheme),
        shadowColor = cluedokuInkColor(darkTheme),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(17.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = value,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.headlineSmall
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DifficultyStatCard(
    stat: DifficultyStat,
    darkTheme: Boolean,
    modifier: Modifier = Modifier
) {
    val accent = when (stat.difficulty) {
        Difficulty.BEGINNER -> MaterialTheme.colorScheme.tertiary
        Difficulty.GEVORDERD -> MaterialTheme.colorScheme.secondary
        Difficulty.UITDAGEND -> MaterialTheme.colorScheme.onSurfaceVariant
        Difficulty.EXPERT -> MaterialTheme.colorScheme.primary
    }

    CluedokuComicCard(
        cornerRadius = 16.dp,
        backgroundColor = if (darkTheme) MaterialTheme.colorScheme.surface else Color.White,
        borderColor = cluedokuBorderColor(darkTheme),
        shadowColor = cluedokuInkColor(darkTheme),
        modifier = modifier
            .fillMaxWidth()
            .testTag("diff_stat_${stat.difficulty.name.lowercase()}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = accent.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = stat.difficulty.gridLabel,
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Column {
                        Text(
                            text = stat.difficulty.labelNl,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${stat.solvedCount} / ${stat.totalCount} voltooid (${stat.playedCount} gespeeld)",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text(
                    text = formatPercent(stat.completionOfAllPercent),
                    fontFamily = JetBrainsMonoFamily,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = accent
                )
            }

            LinearProgressIndicator(
                progress = { (stat.completionOfAllPercent / 100f).coerceIn(0f, 1f) },
                color = accent,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Gestart voltooid: ${formatPercent(stat.completionOfPlayedPercent)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Gem: ${stat.averageSolveSeconds?.let { formatDuration(it) } ?: "—"}",
                        fontFamily = JetBrainsMonoFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Beste: ${stat.fastestSolveSeconds?.let { formatDuration(it) } ?: "—"}",
                        fontFamily = JetBrainsMonoFamily,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}

private fun formatPercent(value: Float): String {
    return if (value == 0f || value >= 10f) {
        String.format(Locale("nl", "NL"), "%.0f%%", value)
    } else {
        String.format(Locale("nl", "NL"), "%.1f%%", value)
    }
}

private fun formatLongDuration(totalSeconds: Int): String {
    val hours = totalSeconds / 3600
    val mins = (totalSeconds % 3600) / 60
    val secs = totalSeconds % 60
    return if (hours > 0) {
        "${hours}u ${mins}m"
    } else if (mins > 0) {
        "${mins}m ${secs}s"
    } else {
        "${secs}s"
    }
}
