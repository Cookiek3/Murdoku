package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Klassiek Detective Dossier / Perkament & Inkt kleurenpalet
val ParchmentLight = Color(0xFFFAF6EE)
val ParchmentContainer = Color(0xFFF1EADF)
val ParchmentCard = Color(0xFFFFFDF9)
val InkDark = Color(0xFF1C1B18)
val InkMuted = Color(0xFF5C584F)
val InkHairline = Color(0xFFDCD3C2)

val CrimsonPrimary = Color(0xFF9E2A2B)
val CrimsonContainerLight = Color(0xFFF9DEDC)
val CrimsonOnContainerLight = Color(0xFF410E0B)

val BrassSecondary = Color(0xFFA8761F)
val BrassContainerLight = Color(0xFFF6E7C8)
val BrassOnContainerLight = Color(0xFF382400)

val SageTertiary = Color(0xFF2E6F40)
val SageContainerLight = Color(0xFFD8F0DC)
val SageOnContainerLight = Color(0xFF0A3316)

// Avondmodus / Noir Archief (rustig en contrastrijk in het donker)
val NoirBackground = Color(0xFF11100E)
val NoirSurface = Color(0xFF1B1916)
val NoirSurfaceHigh = Color(0xFF26231E)
val IvoryText = Color(0xFFF0EAE0)
val IvoryMuted = Color(0xFFB3AA9B)
val NoirHairline = Color(0xFF39342B)

val CrimsonDark = Color(0xFFE87A7A)
val CrimsonContainerDark = Color(0xFF561B1D)
val BrassDark = Color(0xFFE3B860)
val BrassContainerDark = Color(0xFF47320A)
val SageDark = Color(0xFF79CA8F)
val SageContainerDark = Color(0xFF174023)

// Heldere, frisse Murdoku-kamerkleuren (zoals in de geïllustreerde voorbeelden)
val RoomPaletteLight = listOf(
    Color(0xFFFAD4CA), // Zachte koraal-perzik (Living Room)
    Color(0xFFC6EAFC), // Helder pastelblauw (Jacuzzi / Serre)
    Color(0xFFC3EED5), // Frisse mintgroen (Backyard)
    Color(0xFFFCF0B8), // Zonnig botergeel (Main Bedroom)
    Color(0xFFE7D7FC), // Zacht lila-lavendel
    Color(0xFFF9C9DB), // Vrolijk pastelroze (Guest Room)
    Color(0xFFBBEBE4), // Heldere aqua-tegel
    Color(0xFFEED5AF)  // Warme honing-zandsteen (Bathroom)
)

// Ook in de donkere modus blijven de kamers heldere, zacht gedempte pastels zodat de plattegrond nooit modderig oogt
val RoomPaletteDark = listOf(
    Color(0xFFE8BFB5), // Zacht gedempte koraal-perzik
    Color(0xFFABD4EA), // Helder gedempt pastelblauw
    Color(0xFFA9DCB9), // Frisse gedempte mint
    Color(0xFFEBE0A4), // Zacht botergeel
    Color(0xFFD2C1EA), // Zacht lavendel
    Color(0xFFE8B7C9), // Pastelroze
    Color(0xFFA3D8D0), // Zacht aqua
    Color(0xFFDDC39F)  // Warme honing-zandsteen
)

// Verdachte badge-kleuren (hoog contrast voor letters/initialen)
val SuspectBadgeColors = listOf(
    Color(0xFF9E2A2B), // Slachtoffer - Zegelrood
    Color(0xFF2B598A), // Diepblauw
    Color(0xFF2E6F40), // Bosgroen
    Color(0xFF8C5A16), // Oker/Brons
    Color(0xFF6B3E75), // Pruim
    Color(0xFF1F6E75), // Petrol
    Color(0xFFB24C2B), // Terracotta
    Color(0xFF4B5563)  // Leisteen
)

val SuspectBadgeColorsDark = listOf(
    Color(0xFFE87A7A), // Slachtoffer - Zacht koraalrood
    Color(0xFF6EA8E5), // Helder staalblauw
    Color(0xFF74C98C), // Helder saliegroen
    Color(0xFFE3B860), // Warm messing
    Color(0xFFC38CD1), // Zacht lila
    Color(0xFF5DC4CC), // Helder petrol
    Color(0xFFE88D6B), // Warm terracotta
    Color(0xFFA6B0BD)  // Zilvergrijs
)
