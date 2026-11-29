package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Weekend
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.data.AppPreferences
import com.example.data.OfflineVaultStatus
import com.example.data.UserSettings
import com.example.model.Difficulty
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
    onSetGithubRepository: (String) -> Unit = {},
    onExportDifficultySamplePdf: (Difficulty) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier.widthIn(max = 760.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Spelregels & Offline Kluis",
                style = MaterialTheme.typography.headlineMedium
            )

            // Offline Status & Kluis
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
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
                                text = "Alle 2.500+ puzzels, hints en PDF-export werken altijd zonder internetverbinding.",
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

            // PDF & Print Opties
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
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

            // Voorkeuren (Thema & Hulpmiddelen)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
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
                        Text("Weergave & Spelhulp", style = MaterialTheme.typography.titleMedium)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = settings.followSystemTheme,
                            onClick = { onSetThemeMode(true, settings.darkTheme) },
                            label = { Text("Systeem") }
                        )
                        FilterChip(
                            selected = !settings.followSystemTheme && !settings.darkTheme,
                            onClick = { onSetThemeMode(false, false) },
                            label = { Text("Perkament (Licht)") }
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
                                imageVector = Icons.Rounded.VolumeUp,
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

            // Nederlandse Spelregels
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.MenuBook, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Hoe speel je Murdoku?", style = MaterialTheme.typography.titleMedium)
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
                }
            }

            // App-versie & GitHub-updates
            val configuredRepo = settings.githubRepository.ifBlank {
                AppPreferences.normalizeGithubRepoSlug(BuildConfig.GITHUB_REPOSITORY)
            }
            var repoInput by remember(configuredRepo) { mutableStateOf(configuredRepo) }
            val normalizedInput = remember(repoInput) { AppPreferences.normalizeGithubRepoSlug(repoInput) }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                    .testTag("github_updates_card")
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
                            imageVector = Icons.Rounded.SystemUpdate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Column {
                            Text("App-versie & GitHub-updates", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Versie ${BuildConfig.VERSION_NAME} (build ${BuildConfig.VERSION_CODE})",
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Text(
                        text = "Nieuwe builds via GitHub Actions verhogen automatisch het buildnummer met behoud van dezelfde app-handtekening, zodat al je opgeloste zaken, scores en reeksen bewaard blijven.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    OutlinedTextField(
                        value = repoInput,
                        onValueChange = { repoInput = it },
                        label = { Text("GitHub-repository (gebruiker/repo)") },
                        placeholder = { Text("bijv. jouwnaam/murdoku-nl") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("github_repo_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onSetGithubRepository(repoInput) },
                            enabled = normalizedInput.isNotEmpty() || repoInput.isBlank(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("save_github_repo_button")
                        ) {
                            Text("Opslaan")
                        }
                        Button(
                            onClick = {
                                val slug = normalizedInput
                                if (slug.isNotEmpty()) {
                                    onSetGithubRepository(slug)
                                    val url = "https://github.com/$slug/releases"
                                    runCatching {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                    }
                                }
                            },
                            enabled = normalizedInput.isNotEmpty(),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_github_releases_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text("GitHub Releases")
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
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
