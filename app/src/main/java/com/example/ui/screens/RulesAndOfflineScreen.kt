package com.example.ui.screens

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Weekend
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.OfflineVaultStatus
import com.example.data.UserSettings
import com.example.model.Difficulty
import com.example.ui.components.CluedokuComicCard
import com.example.ui.components.cluedokuBackdropBrush
import com.example.ui.components.cluedokuBorderColor
import com.example.ui.components.cluedokuInkColor
import com.example.ui.theme.CluedokuCoral
import com.example.ui.theme.CluedokuCream
import com.example.ui.theme.FredokaFamily
import com.example.ui.theme.JetBrainsMonoFamily

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RulesAndOfflineScreen(
    vaultStatus: OfflineVaultStatus,
    settings: UserSettings,
    isDeviceOnline: Boolean,
    totalSolved: Int,
    onSetThemeMode: (Boolean, Boolean) -> Unit,
    onSetOfflineTravelMode: (Boolean) -> Unit,
    onSetAutoCross: (Boolean) -> Unit,
    onSetIncludePdfSolution: (Boolean) -> Unit,
    onSetSoundEffects: (Boolean) -> Unit = {},
    onExportDifficultySamplePdf: (Difficulty) -> Unit,
    onReplayIntro: () -> Unit = {},
    onStartTutorial: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val isDark = if (settings.followSystemTheme) isSystemInDarkTheme() else settings.darkTheme
    val cardBorder = cluedokuBorderColor(isDark)
    val cardShadow = cluedokuInkColor(isDark)
    val cardBg = if (isDark) MaterialTheme.colorScheme.surface else Color.White

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(cluedokuBackdropBrush(isDark))
    ) {
        val isWideTablet = maxWidth >= 760.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier.widthIn(max = 1040.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Spelregels & Offline Kluis",
                    fontFamily = FredokaFamily,
                    style = MaterialTheme.typography.headlineMedium
                )

                val offlineStatusCard: @Composable () -> Unit = {
            // Offline Status & Kluis
            CluedokuComicCard(
                cornerRadius = 16.dp,
                backgroundColor = cardBg,
                borderColor = cardBorder,
                shadowColor = cardShadow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (settings.offlineTravelMode || !isDeviceOnline) {
                                Icons.Rounded.CloudOff
                            } else {
                                Icons.Rounded.CloudDone
                            },
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (vaultStatus.isReady) {
                                    "Offline Kluis Volledig Gereed"
                                } else {
                                    "Offline Kluis Wordt Gevuld..."
                                },
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = "${vaultStatus.cachedCount} zaken lokaal opgeslagen • $totalSolved opgelost",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    val progress = (vaultStatus.cachedCount.toFloat() / vaultStatus.targetCount.toFloat()).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Reismodus (Onderweg offline)", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Alle 10.000+ puzzels, hints en PDF-export werken altijd zonder internetverbinding.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.offlineTravelMode,
                            onCheckedChange = onSetOfflineTravelMode,
                            modifier = Modifier.testTag("offline_travel_switch")
                        )
                    }
                }
            }
            } // einde offlineStatusCard

            val pdfExportCard: @Composable () -> Unit = {
            // PDF & Print Opties
            CluedokuComicCard(
                cornerRadius = 16.dp,
                backgroundColor = cardBg,
                borderColor = cardBorder,
                shadowColor = cardShadow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text("Printen & PDF-export", style = MaterialTheme.typography.titleMedium)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Oplossing ondersteboven meesturen", style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = "Zet onderaan elke A4-pagina een klein ondersteboven antwoordstrookje.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = settings.includeSolutionInPdf,
                            onCheckedChange = onSetIncludePdfSolution,
                            modifier = Modifier.testTag("pdf_solution_switch")
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Text(
                        text = "Snel printpakket opslaan (5 puzzels op A4):",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Difficulty.entries.forEach { diff ->
                            OutlinedButton(
                                onClick = { onExportDifficultySamplePdf(diff) },
                                modifier = Modifier.testTag("quick_pdf_${diff.name.lowercase()}")
                            ) {
                                Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("${diff.labelNl} (${diff.gridLabel})")
                            }
                        }
                    }
                }
            }
            } // einde pdfExportCard

            val preferencesCard: @Composable () -> Unit = {
            // Voorkeuren (Thema & Hulpmiddelen)
            CluedokuComicCard(
                cornerRadius = 16.dp,
                backgroundColor = cardBg,
                borderColor = cardBorder,
                shadowColor = cardShadow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Contrast, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                        Text("Weergave & Spelhulp", fontFamily = FredokaFamily, style = MaterialTheme.typography.titleMedium)
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = settings.followSystemTheme,
                            onClick = { onSetThemeMode(true, settings.darkTheme) },
                            label = { Text("Systeem") }
                        )
                        FilterChip(
                            selected = !settings.followSystemTheme && !settings.darkTheme,
                            onClick = { onSetThemeMode(false, false) },
                            label = { Text("Cluedoku (Licht)") }
                        )
                        FilterChip(
                            selected = !settings.followSystemTheme && settings.darkTheme,
                            onClick = { onSetThemeMode(false, true) },
                            label = { Text("Noir (Donker)") }
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoFixHigh,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "Automatisch kruisjes (×) bij plaatsing",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                        Switch(
                            checked = settings.autoCrossOnPlace,
                            onCheckedChange = onSetAutoCross
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "Geluidseffecten",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                Text(
                                    text = "Subtiele tikjes bij plaatsen, hints en voltooiing",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = settings.soundEffectsEnabled,
                            onCheckedChange = onSetSoundEffects,
                            modifier = Modifier.testTag("sound_effects_switch")
                        )
                    }
                }
            }
            } // einde preferencesCard

            val rulesCard: @Composable () -> Unit = {
            // Nederlandse Spelregels
            CluedokuComicCard(
                cornerRadius = 16.dp,
                backgroundColor = if (isDark) MaterialTheme.colorScheme.surface else CluedokuCream,
                borderColor = cardBorder,
                shadowColor = cardShadow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Hoe speel je Murdoku?", fontFamily = FredokaFamily, style = MaterialTheme.typography.titleMedium)
                    }

                    RuleRow(
                        icon = Icons.Rounded.GridOn,
                        title = "1. Eén persoon per rij, kolom en kamer",
                        description = "Plaats het slachtoffer en alle verdachten op de plattegrond. In elke horizontale rij, elke verticale kolom en elke ommuurde kamer staat precies één persoon."
                    )
                    RuleRow(
                        icon = Icons.Rounded.Weekend,
                        title = "2. Meubels zijn bezette vakjes",
                        description = "Op vakjes met meubels (zoals een Bureau, Vleugel of Open Haard) kan niemand staan. Ze dienen ook als oriëntatiepunt in de aanwijzingen."
                    )
                    RuleRow(
                        icon = Icons.Rounded.Search,
                        title = "3. Ontmasker de moordenaar",
                        description = "De moordenaar is altijd de enige verdachte die diagonaal naast het slachtoffer (†) staat. Alle andere verdachten staan niet diagonaal naast het slachtoffer."
                    )
                    RuleRow(
                        icon = Icons.Rounded.EditNote,
                        title = "4. Kruisjes, notities & max 3 hints",
                        description = "Gebruik 'Kruisje (×)' (of houd een vakje ingedrukt) om lege plekken uit te sluiten, 'Notities' om mogelijke verdachten per vakje te noteren, en maximaal 3 hints per puzzel als je vastloopt. Sneller oplossen zonder hints of foutieve pogingen levert de hoogste score op."
                    )

                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Text(
                                text = "4 niveaus: Beginner (5×5), Gevorderd (6×6), Uitdagend (7×7) en Expert (8×8). Alle puzzels hebben wiskundig bewezen één unieke oplossing.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                        }
                    }

                    Button(
                        onClick = onStartTutorial,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CluedokuCoral,
                            contentColor = Color.White
                        ),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("start_tutorial_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Interactieve tutorial starten", fontFamily = FredokaFamily)
                    }
                }
            }
            } // einde rulesCard

            if (isWideTablet) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(modifier = Modifier.weight(1f)) { offlineStatusCard() }
                    Box(modifier = Modifier.weight(1f)) { pdfExportCard() }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(modifier = Modifier.weight(1f)) { preferencesCard() }
                    Box(modifier = Modifier.weight(1f)) { rulesCard() }
                }
            } else {
                offlineStatusCard()
                pdfExportCard()
                preferencesCard()
                rulesCard()
            }

            // Over Murdoku NL & maker
            CluedokuComicCard(
                cornerRadius = 16.dp,
                backgroundColor = cardBg,
                borderColor = cardBorder,
                shadowColor = cardShadow,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("created_by_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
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
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "Created by Cookiek3",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.testTag("created_by_cookiek3")
                            )
                            Text(
                                text = "Murdoku NL • Versie ${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})",
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onReplayIntro,
                        modifier = Modifier.testTag("replay_intro_button")
                    ) {
                        Text("Intro")
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
    }
}

@Composable
private fun RuleRow(
    icon: ImageVector,
    title: String,
    description: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            color = MaterialTheme.colorScheme.primaryContainer,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.size(36.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(8.dp)
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
