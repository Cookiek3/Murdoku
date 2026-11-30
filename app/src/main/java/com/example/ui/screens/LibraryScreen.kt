package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timelapse
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.OfflineVaultStatus
import com.example.engine.DutchMysteryContent
import com.example.model.Difficulty
import com.example.model.PersonGender
import com.example.model.PuzzleSummary
import com.example.ui.DailyPuzzleUiState
import com.example.ui.LibraryUiState
import com.example.ui.StatusFilter
import com.example.ui.components.CluedokuComicCard
import com.example.ui.components.PersonPortraitAvatar
import com.example.ui.components.cluedokuBackdropBrush
import com.example.ui.components.cluedokuBorderColor
import com.example.ui.components.cluedokuInkColor
import com.example.ui.theme.CluedokuAmber
import com.example.ui.theme.CluedokuCoral
import com.example.ui.theme.CluedokuCream
import com.example.ui.theme.CluedokuInk
import com.example.ui.theme.FredokaFamily
import com.example.ui.theme.JetBrainsMonoFamily

@Composable
fun LibraryScreen(
    libraryState: LibraryUiState,
    dailyPuzzleState: DailyPuzzleUiState,
    vaultStatus: OfflineVaultStatus,
    isDeviceOnline: Boolean,
    offlineTravelMode: Boolean,
    detectiveName: String,
    detectiveAvatarId: Int,
    darkTheme: Boolean = isSystemInDarkTheme(),
    soundEffectsEnabled: Boolean = true,
    onToggleDarkMode: (Boolean) -> Unit = {},
    onToggleSoundEffects: (Boolean) -> Unit = {},
    onUpdateDetectiveProfile: (String, Int) -> Unit,
    onSelectDifficulty: (Difficulty?) -> Unit,
    onSelectStatus: (StatusFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenPuzzle: (Int) -> Unit,
    onOpenDailyPuzzle: (Int) -> Unit,
    onGenerateExtraPuzzle: (Difficulty) -> Unit,
    onExportSinglePdf: (Int) -> Unit,
    onExportBundlePdf: (List<Int>, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var showNewPuzzleDialog by remember { mutableStateOf(false) }
    var showBundleDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }

    val selectedDetectiveGender = remember(detectiveAvatarId) {
        DutchMysteryContent.detectiveProfiles.firstOrNull { it.avatarId == detectiveAvatarId }?.gender
            ?: PersonGender.MAN
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(cluedokuBackdropBrush(darkTheme))
    ) {
        val isWideTablet = maxWidth >= 720.dp
        val columns = when {
            maxWidth >= 1020.dp -> 3
            maxWidth >= 640.dp -> 2
            else -> 1
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 1120.dp)
                .align(Alignment.TopCenter)
        ) {
            // Bovenste profiel- & statusstrip
            item(span = { GridItemSpan(columns) }) {
                DetectiveProfileBar(
                    detectiveName = detectiveName,
                    detectiveAvatarId = detectiveAvatarId,
                    detectiveGender = selectedDetectiveGender,
                    darkTheme = darkTheme,
                    soundEffectsEnabled = soundEffectsEnabled,
                    totalSolved = libraryState.totalSolved,
                    totalCount = maxOf(libraryState.totalCount, vaultStatus.targetCount),
                    onEditProfile = { showProfileDialog = true },
                    onToggleDarkMode = { onToggleDarkMode(!darkTheme) },
                    onToggleSoundEffects = { onToggleSoundEffects(!soundEffectsEnabled) }
                )
            }

            if (isWideTablet) {
                // Op tablet: Dagelijkse puzzel & Dossier-kaart naast elkaar voor optimale schermbenutting
                item(span = { GridItemSpan(columns) }) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            DailyPuzzleCard(
                                dailyState = dailyPuzzleState,
                                darkTheme = darkTheme,
                                onPlay = { onOpenDailyPuzzle(dailyPuzzleState.info.puzzleNumber) },
                                onExportPdf = { onExportSinglePdf(dailyPuzzleState.info.puzzleNumber) }
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            DossierHeroCard(
                                libraryState = libraryState,
                                vaultStatus = vaultStatus,
                                isDeviceOnline = isDeviceOnline,
                                offlineTravelMode = offlineTravelMode,
                                darkTheme = darkTheme,
                                onOpenNewPuzzle = { showNewPuzzleDialog = true },
                                onOpenBundlePdf = { showBundleDialog = true }
                            )
                        }
                    }
                }
            } else {
                // Dagelijkse Puzzel kaart (smartphone)
                item(span = { GridItemSpan(columns) }) {
                    DailyPuzzleCard(
                        dailyState = dailyPuzzleState,
                        darkTheme = darkTheme,
                        onPlay = { onOpenDailyPuzzle(dailyPuzzleState.info.puzzleNumber) },
                        onExportPdf = { onExportSinglePdf(dailyPuzzleState.info.puzzleNumber) }
                    )
                }

                // Hero Dossier Banner (smartphone)
                item(span = { GridItemSpan(columns) }) {
                    DossierHeroCard(
                        libraryState = libraryState,
                        vaultStatus = vaultStatus,
                        isDeviceOnline = isDeviceOnline,
                        offlineTravelMode = offlineTravelMode,
                        darkTheme = darkTheme,
                        onOpenNewPuzzle = { showNewPuzzleDialog = true },
                        onOpenBundlePdf = { showBundleDialog = true }
                    )
                }
            }

            // Zoekbalk
            item(span = { GridItemSpan(columns) }) {
                OutlinedTextField(
                    value = libraryState.searchQuery,
                    onValueChange = onSearchChange,
                    placeholder = { Text("Zoek zaaknummer (#42) of titel...") },
                    leadingIcon = {
                        Icon(Icons.Rounded.Search, contentDescription = "Zoeken")
                    },
                    trailingIcon = {
                        if (libraryState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Zoekopdracht wissen")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = if (darkTheme) MaterialTheme.colorScheme.surface else Color.White,
                        unfocusedContainerColor = if (darkTheme) MaterialTheme.colorScheme.surface else Color.White,
                        focusedBorderColor = cluedokuBorderColor(darkTheme),
                        unfocusedBorderColor = cluedokuBorderColor(darkTheme).copy(alpha = 0.7f)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_puzzles_input")
                )
            }

            // Moeilijkheidsgraden: Van Beginner tot Expert
            item(span = { GridItemSpan(columns) }) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Moeilijkheidsniveau (Beginner t/m Expert)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = libraryState.selectedDifficulty == null,
                            onClick = { onSelectDifficulty(null) },
                            label = { Text("Alle (${libraryState.totalCount})") },
                            modifier = Modifier.testTag("filter_diff_all")
                        )
                        Difficulty.entries.forEach { diff ->
                            FilterChip(
                                selected = libraryState.selectedDifficulty == diff,
                                onClick = {
                                    onSelectDifficulty(if (libraryState.selectedDifficulty == diff) null else diff)
                                },
                                label = { Text("${diff.labelNl} • ${diff.gridLabel}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier.testTag("filter_diff_${diff.name.lowercase()}")
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusFilter.entries.forEach { st ->
                            FilterChip(
                                selected = libraryState.selectedStatus == st,
                                onClick = { onSelectStatus(st) },
                                label = { Text(st.labelNl) },
                                modifier = Modifier.testTag("filter_status_${st.name.lowercase()}")
                            )
                        }
                    }
                }
            }

            if (libraryState.summaries.isEmpty()) {
                item(span = { GridItemSpan(columns) }) {
                    CluedokuComicCard(
                        cornerRadius = 16.dp,
                        backgroundColor = if (darkTheme) MaterialTheme.colorScheme.surface else Color.White,
                        borderColor = cluedokuBorderColor(darkTheme),
                        shadowColor = cluedokuInkColor(darkTheme),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(36.dp)
                            )
                            Text(
                                text = "Geen zaken gevonden",
                                fontFamily = FredokaFamily,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "Pas je zoekterm of filters aan, of genereer een nieuwe puzzel.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                items(
                    items = libraryState.summaries,
                    key = { it.puzzleNumber }
                ) { summary ->
                    PuzzleSummaryCard(
                        summary = summary,
                        darkTheme = darkTheme,
                        onOpen = { onOpenPuzzle(summary.puzzleNumber) },
                        onExportPdf = { onExportSinglePdf(summary.puzzleNumber) }
                    )
                }
            }
        }
    }

    if (showNewPuzzleDialog) {
        NewPuzzleDifficultyDialog(
            onDismiss = { showNewPuzzleDialog = false },
            onSelect = { diff ->
                showNewPuzzleDialog = false
                onGenerateExtraPuzzle(diff)
            }
        )
    }

    if (showBundleDialog) {
        PdfBundleDialog(
            filteredSummaries = libraryState.summaries,
            onDismiss = { showBundleDialog = false },
            onExport = { numbers, printDirectly ->
                showBundleDialog = false
                onExportBundlePdf(numbers, printDirectly)
            }
        )
    }

    if (showProfileDialog) {
        DetectiveProfileDialog(
            currentName = detectiveName,
            currentAvatarId = detectiveAvatarId,
            darkTheme = darkTheme,
            onDismiss = { showProfileDialog = false },
            onSave = { newName, newAvatar ->
                showProfileDialog = false
                onUpdateDetectiveProfile(newName, newAvatar)
            }
        )
    }
}

@Composable
private fun DailyPuzzleCard(
    dailyState: DailyPuzzleUiState,
    darkTheme: Boolean,
    onPlay: () -> Unit,
    onExportPdf: () -> Unit
) {
    val puzzleNumber = dailyState.info.puzzleNumber
    val summary = dailyState.summary
    val difficulty = summary?.difficulty ?: DutchMysteryContent.difficultyForPuzzleNumber(puzzleNumber)
    val title = summary?.titleNl ?: "Zaak #$puzzleNumber"

    CluedokuComicCard(
        cornerRadius = 18.dp,
        backgroundColor = if (darkTheme) MaterialTheme.colorScheme.surface else CluedokuCream,
        borderColor = cluedokuBorderColor(darkTheme),
        shadowColor = cluedokuInkColor(darkTheme),
        onClick = onPlay,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_puzzle_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = CluedokuAmber,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Today,
                                contentDescription = null,
                                tint = CluedokuInk,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "DAGELIJKSE PUZZEL",
                                style = MaterialTheme.typography.labelSmall,
                                color = CluedokuInk
                            )
                        }
                    }
                    Text(
                        text = dailyState.info.dateLabelNl,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (dailyState.currentStreak > 0) {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalFireDepartment,
                                contentDescription = "Dagelijkse reeks",
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${dailyState.currentStreak}d reeks",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "#$puzzleNumber",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = "${difficulty.labelNl} • ${difficulty.gridLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = title,
                        fontFamily = FredokaFamily,
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = when {
                            dailyState.isSolvedToday && summary != null && summary.score > 0 ->
                                "Vandaag opgelost • ${formatDuration(summary.elapsedSeconds)} • ${summary.score} pt"
                            dailyState.isSolvedToday -> "Vandaag opgelost"
                            summary?.hasProgress == true -> "Bezig • ${formatDuration(summary.elapsedSeconds)}"
                            else -> "Elke dag dezelfde puzzel uit de 10.000 zaken voor alle spelers"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (dailyState.isSolvedToday) {
                            MaterialTheme.colorScheme.tertiary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }

                Spacer(Modifier.width(8.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = onExportPdf,
                        modifier = Modifier.testTag("daily_puzzle_pdf_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = "Dagelijkse puzzel opslaan als PDF",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = onPlay,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CluedokuCoral,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("daily_puzzle_play_button")
                    ) {
                        Icon(
                            imageVector = if (dailyState.isSolvedToday) Icons.Rounded.CheckCircle else Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = when {
                                dailyState.isSolvedToday -> "Bekijk"
                                summary?.hasProgress == true -> "Verder"
                                else -> "Speel"
                            },
                            fontFamily = FredokaFamily
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetectiveProfileBar(
    detectiveName: String,
    detectiveAvatarId: Int,
    detectiveGender: PersonGender,
    darkTheme: Boolean,
    soundEffectsEnabled: Boolean,
    totalSolved: Int,
    totalCount: Int,
    onEditProfile: () -> Unit,
    onToggleDarkMode: () -> Unit,
    onToggleSoundEffects: () -> Unit
) {
    CluedokuComicCard(
        cornerRadius = 14.dp,
        backgroundColor = if (darkTheme) MaterialTheme.colorScheme.surface else Color.White,
        borderColor = cluedokuBorderColor(darkTheme),
        shadowColor = cluedokuInkColor(darkTheme),
        onClick = onEditProfile,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("detective_profile_bar")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                PersonPortraitAvatar(
                    avatarId = detectiveAvatarId,
                    gender = detectiveGender,
                    ringColor = MaterialTheme.colorScheme.secondary,
                    size = 40.dp,
                    darkTheme = darkTheme
                )
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = detectiveName,
                            fontFamily = FredokaFamily,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Profiel bewerken",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Text(
                        text = "$totalSolved / $totalCount zaken opgelost",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleSoundEffects,
                    modifier = Modifier.testTag("library_sound_toggle")
                ) {
                    Icon(
                        imageVector = if (soundEffectsEnabled) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeOff,
                        contentDescription = if (soundEffectsEnabled) "Geluidseffecten uitschakelen" else "Geluidseffecten inschakelen",
                        tint = if (soundEffectsEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onToggleDarkMode,
                    modifier = Modifier.testTag("library_dark_mode_toggle")
                ) {
                    Icon(
                        imageVector = if (darkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = if (darkTheme) "Lichte modus inschakelen" else "Donkere modus inschakelen",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DetectiveProfileDialog(
    currentName: String,
    currentAvatarId: Int,
    darkTheme: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, Int) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    var selectedAvatarId by remember { mutableIntStateOf(currentAvatarId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Jouw Detectiveprofiel", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { if (it.length <= 28) name = it },
                    label = { Text("Jouw naam") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("detective_name_input")
                )
                Text(
                    text = "Kies een profielfoto (man of vrouw):",
                    style = MaterialTheme.typography.labelLarge
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    DutchMysteryContent.detectiveProfiles.forEach { option ->
                        val selected = selectedAvatarId == option.avatarId
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent
                                )
                                .clickable { selectedAvatarId = option.avatarId }
                                .padding(6.dp)
                                .testTag("pick_avatar_${option.avatarId}")
                        ) {
                            PersonPortraitAvatar(
                                avatarId = option.avatarId,
                                gender = option.gender,
                                ringColor = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                size = 48.dp,
                                darkTheme = darkTheme
                            )
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = if (option.gender == PersonGender.MAN) "Man" else "Vrouw",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, selectedAvatarId) },
                modifier = Modifier.testTag("save_profile_button")
            ) {
                Text("Opslaan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuleren") }
        }
    )
}

@Composable
private fun DossierHeroCard(
    libraryState: LibraryUiState,
    vaultStatus: OfflineVaultStatus,
    isDeviceOnline: Boolean,
    offlineTravelMode: Boolean,
    darkTheme: Boolean,
    onOpenNewPuzzle: () -> Unit,
    onOpenBundlePdf: () -> Unit
) {
    CluedokuComicCard(
        cornerRadius = 18.dp,
        backgroundColor = if (darkTheme) MaterialTheme.colorScheme.surface else Color.White,
        borderColor = cluedokuBorderColor(darkTheme),
        shadowColor = cluedokuInkColor(darkTheme),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(118.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_dossier_header),
                    contentDescription = "Illustratie van een detective-bureau met Murdoku-dossier",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xEB1C1B18),
                                    Color(0xBD1C1B18),
                                    Color(0x451C1B18)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = if (offlineTravelMode || !isDeviceOnline) {
                                Color(0xFF2E6F40)
                            } else {
                                Color(0xCC2B2822)
                            },
                            shape = RoundedCornerShape(999.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = if (offlineTravelMode || !isDeviceOnline) {
                                        Icons.Rounded.CloudOff
                                    } else {
                                        Icons.Rounded.CloudDone
                                    },
                                    contentDescription = "Offline status",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (offlineTravelMode || !isDeviceOnline) {
                                        "Offline Modus Actief"
                                    } else {
                                        "100% Offline Speelbaar"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }

                        Text(
                            text = "${maxOf(libraryState.totalCount, vaultStatus.cachedCount)} zaken",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFF6E7C8)
                        )
                    }

                    Column {
                        Text(
                            text = "Murdoku Dossier",
                            fontFamily = FredokaFamily,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color(0xFFFAF6EE)
                        )
                        Text(
                            text = "Nederlandse moordmysteries • Van Beginner tot Expert",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFE4DDD0)
                        )
                    }
                }
            }

            AnimatedVisibility(visible = vaultStatus.isGenerating) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val pct = (vaultStatus.cachedCount.toFloat() / vaultStatus.targetCount.toFloat()).coerceIn(0f, 1f)
                    Text(
                        text = "Offline kluis vullen: ${vaultStatus.cachedCount} / ${vaultStatus.targetCount} puzzels opgeslagen...",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LinearProgressIndicator(
                        progress = { pct },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onOpenNewPuzzle,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CluedokuCoral,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("generate_new_puzzle_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Nieuwe puzzel", fontFamily = FredokaFamily, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onOpenBundlePdf,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("export_bundle_pdf_button")
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("PDF Bundel", fontFamily = FredokaFamily, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
private fun PuzzleSummaryCard(
    summary: PuzzleSummary,
    darkTheme: Boolean,
    onOpen: () -> Unit,
    onExportPdf: () -> Unit
) {
    val diffContainer = when (summary.difficulty) {
        Difficulty.BEGINNER -> MaterialTheme.colorScheme.tertiaryContainer
        Difficulty.GEVORDERD -> MaterialTheme.colorScheme.secondaryContainer
        Difficulty.UITDAGEND -> MaterialTheme.colorScheme.surfaceVariant
        Difficulty.EXPERT -> MaterialTheme.colorScheme.primaryContainer
    }
    val diffText = when (summary.difficulty) {
        Difficulty.BEGINNER -> MaterialTheme.colorScheme.onTertiaryContainer
        Difficulty.GEVORDERD -> MaterialTheme.colorScheme.onSecondaryContainer
        Difficulty.UITDAGEND -> MaterialTheme.colorScheme.onSurfaceVariant
        Difficulty.EXPERT -> MaterialTheme.colorScheme.onPrimaryContainer
    }

    CluedokuComicCard(
        cornerRadius = 14.dp,
        backgroundColor = if (darkTheme) MaterialTheme.colorScheme.surface else Color.White,
        borderColor = cluedokuBorderColor(darkTheme),
        shadowColor = cluedokuInkColor(darkTheme),
        onClick = onOpen,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("puzzle_card_${summary.puzzleNumber}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "#${summary.puzzleNumber}",
                        fontFamily = JetBrainsMonoFamily,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Surface(
                        color = diffContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "${summary.difficulty.labelNl} • ${summary.difficulty.gridLabel}",
                            style = MaterialTheme.typography.labelSmall,
                            color = diffText,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    if (summary.isBookmarked) {
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = "Bewaard",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Text(
                    text = summary.titleNl,
                    fontFamily = FredokaFamily,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    when {
                        summary.isSolved -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Opgelost",
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Opgelost in ${formatDuration(summary.elapsedSeconds)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.tertiary
                                )
                                if (summary.score > 0) {
                                    Surface(
                                        color = MaterialTheme.colorScheme.tertiaryContainer,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.EmojiEvents,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onTertiaryContainer,
                                                modifier = Modifier.size(11.dp)
                                            )
                                            Text(
                                                text = "${summary.score} pt",
                                                fontFamily = JetBrainsMonoFamily,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onTertiaryContainer
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        summary.hasProgress -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timelapse,
                                    contentDescription = "Bezig",
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Bezig • ${formatDuration(summary.elapsedSeconds)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                        }
                        else -> {
                            Text(
                                text = "Nieuwe onopgeloste zaak",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onExportPdf,
                    modifier = Modifier.testTag("card_pdf_${summary.puzzleNumber}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PictureAsPdf,
                        contentDescription = "Puzzel #${summary.puzzleNumber} opslaan als PDF",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onOpen,
                    modifier = Modifier.testTag("card_play_${summary.puzzleNumber}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Puzzel #${summary.puzzleNumber} openen",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun NewPuzzleDifficultyDialog(
    onDismiss: () -> Unit,
    onSelect: (Difficulty) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Nieuwe puzzel genereren", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Kies een moeilijkheidsniveau. Er wordt direct een unieke, wiskundig gecontroleerde Nederlandse Murdoku gegenereerd.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(4.dp))
                Difficulty.entries.forEach { diff ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelect(diff) }
                            .testTag("new_puzzle_diff_${diff.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(diff.labelNl, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    diff.descriptionNl,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = diff.gridLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Annuleren") }
        }
    )
}

@Composable
private fun PdfBundleDialog(
    filteredSummaries: List<PuzzleSummary>,
    onDismiss: () -> Unit,
    onExport: (List<Int>, Boolean) -> Unit
) {
    var count by remember { mutableIntStateOf(minOf(6, maxOf(1, filteredSummaries.size))) }
    val options = listOf(4, 6, 10, 15).filter { it <= maxOf(4, filteredSummaries.size) }.ifEmpty { listOf(filteredSummaries.size.coerceAtLeast(1)) }
    val selectedNumbers = filteredSummaries.take(count).map { it.puzzleNumber }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Printbare PDF-bundel", style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Maak een A4-puzzelboekje van de huidige selectie (${filteredSummaries.size} zaken beschikbaar). Elke puzzel krijgt een eigen nette A4-pagina.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Aantal puzzels in bundel:",
                    style = MaterialTheme.typography.labelLarge
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    options.forEach { opt ->
                        val actual = minOf(opt, filteredSummaries.size).coerceAtLeast(1)
                        FilterChip(
                            selected = count == actual,
                            onClick = { count = actual },
                            label = { Text("$actual") }
                        )
                    }
                }
                Text(
                    text = "Je kunt de bundel direct als PDF opslaan of draadloos printen.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = { if (selectedNumbers.isNotEmpty()) onExport(selectedNumbers, true) },
                    enabled = selectedNumbers.isNotEmpty()
                ) {
                    Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Printen")
                }
                Button(
                    onClick = { if (selectedNumbers.isNotEmpty()) onExport(selectedNumbers, false) },
                    enabled = selectedNumbers.isNotEmpty()
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Opslaan PDF")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Sluiten") }
        }
    )
}

fun formatDuration(seconds: Int): String {
    val mins = seconds / 60
    val secs = seconds % 60
    return "%02d:%02d".format(mins, secs)
}
