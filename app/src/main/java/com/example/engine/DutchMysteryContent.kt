package com.example.engine

import com.example.model.Difficulty
import com.example.model.Person
import com.example.model.PersonGender
import kotlin.random.Random

object DutchMysteryContent {

    data class SuspectTemplate(
        val name: String,
        val role: String,
        val initial: String,
        val gender: PersonGender,
        val avatarId: Int
    )

    val victims = listOf(
        SuspectTemplate("Baron Van Dijk", "Slachtoffer", "†", PersonGender.MAN, 0),
        SuspectTemplate("Barones De Vries", "Slachtoffer", "†", PersonGender.VROUW, 1),
        SuspectTemplate("Directeur Bakker", "Slachtoffer", "†", PersonGender.MAN, 2),
        SuspectTemplate("Mevrouw Vermeer", "Slachtoffer", "†", PersonGender.VROUW, 3),
        SuspectTemplate("Professor Kuipers", "Slachtoffer", "†", PersonGender.MAN, 4),
        SuspectTemplate("Erfgename Van Buren", "Slachtoffer", "†", PersonGender.VROUW, 5),
        SuspectTemplate("Burgemeester Mulder", "Slachtoffer", "†", PersonGender.MAN, 6),
        SuspectTemplate("Notaris De Groot", "Slachtoffer", "†", PersonGender.VROUW, 7)
    )

    // Rijke variatie aan Nederlandse namen & profielen (12 vrouwen en 12 mannen, unieke beginletters)
    val femaleSuspects = listOf(
        SuspectTemplate("Anneke", "Huisarts", "A", PersonGender.VROUW, 10),
        SuspectTemplate("Claire", "Kunsthandelaar", "C", PersonGender.VROUW, 11),
        SuspectTemplate("Eva", "Botanica", "E", PersonGender.VROUW, 12),
        SuspectTemplate("Fleur", "Advocate", "F", PersonGender.VROUW, 13),
        SuspectTemplate("Hanna", "Operazangeres", "H", PersonGender.VROUW, 14),
        SuspectTemplate("Iris", "Archivaris", "I", PersonGender.VROUW, 15),
        SuspectTemplate("Lotte", "Schrijfster", "L", PersonGender.VROUW, 16),
        SuspectTemplate("Nora", "Juwelier", "N", PersonGender.VROUW, 17),
        SuspectTemplate("Puck", "Fotografe", "P", PersonGender.VROUW, 18),
        SuspectTemplate("Roos", "Restaurateur", "R", PersonGender.VROUW, 19),
        SuspectTemplate("Tessa", "Pianiste", "T", PersonGender.VROUW, 20),
        SuspectTemplate("Veerle", "Historica", "V", PersonGender.VROUW, 21)
    )

    val maleSuspects = listOf(
        SuspectTemplate("Bram", "Butler", "B", PersonGender.MAN, 30),
        SuspectTemplate("Daan", "Journalist", "D", PersonGender.MAN, 31),
        SuspectTemplate("Gijs", "Chef-kok", "G", PersonGender.MAN, 32),
        SuspectTemplate("Joost", "Inspecteur", "J", PersonGender.MAN, 33),
        SuspectTemplate("Koen", "Architect", "K", PersonGender.MAN, 34),
        SuspectTemplate("Milan", "Apotheker", "M", PersonGender.MAN, 35),
        SuspectTemplate("Olivier", "Diplomaat", "O", PersonGender.MAN, 36),
        SuspectTemplate("Quinten", "Chemicus", "Q", PersonGender.MAN, 37),
        SuspectTemplate("Sander", "Horlogemaker", "S", PersonGender.MAN, 38),
        SuspectTemplate("Thijs", "Chauffeur", "U", PersonGender.MAN, 39),
        SuspectTemplate("Willem", "Kasteelheer", "W", PersonGender.MAN, 40),
        SuspectTemplate("Zeger", "Antiquair", "Z", PersonGender.MAN, 41)
    )

    // Detectives voor het profiel van de speler (man & vrouw)
    data class DetectiveProfileOption(
        val avatarId: Int,
        val labelNl: String,
        val gender: PersonGender
    )

    val detectiveProfiles = listOf(
        DetectiveProfileOption(50, "Inspecteur (Man)", PersonGender.MAN),
        DetectiveProfileOption(51, "Inspecteur (Vrouw)", PersonGender.VROUW),
        DetectiveProfileOption(52, "Speurder (Man)", PersonGender.MAN),
        DetectiveProfileOption(53, "Speurder (Vrouw)", PersonGender.VROUW),
        DetectiveProfileOption(54, "Rechercheur (Man)", PersonGender.MAN),
        DetectiveProfileOption(55, "Rechercheur (Vrouw)", PersonGender.VROUW),
        DetectiveProfileOption(56, "Commissaris (Man)", PersonGender.MAN),
        DetectiveProfileOption(57, "Commissaris (Vrouw)", PersonGender.VROUW)
    )

    val roomNames = listOf(
        "Bibliotheek",
        "Serre",
        "Keuken",
        "Eetkamer",
        "Studeerkamer",
        "Salon",
        "Hal",
        "Wijnkelder",
        "Galerij",
        "Werkkamer",
        "Logeerkamer",
        "Biljartkamer",
        "Balkon",
        "Wintertuin",
        "Archief",
        "Muziekkamer"
    )

    private val titlePrefixes = listOf(
        "Moord in",
        "Het Mysterie van",
        "De Schaduw over",
        "Geheim op",
        "Nachtelijk Incident in",
        "Het Dossier van",
        "Stilte in",
        "Raadsel van",
        "Spoor in",
        "Verraad op",
        "Complot in",
        "De Zaak rond",
        "Verdwijning op",
        "Schandaal in",
        "Middernacht in",
        "Een Fout in",
        "De Sleutel van",
        "Alibi op"
    )

    private val locationNames = listOf(
        "Landgoed De Eik",
        "Villa Zonneweide",
        "Kasteel Ravenstein",
        "Grand Hotel Noordzee",
        "Huize Sterrenbosch",
        "Buitenplaats Vechtzicht",
        "Herenhuis Keizersgracht",
        "Abdij Ter Linde",
        "Paviljoen De Duinen",
        "Pastorie Sint-Michiel",
        "Chalet De Veluwe",
        "Atelier Het Spoor",
        "Sociëteit De Gouden Leeuw",
        "Havenhuis Rotterdam",
        "Observatorium Urania",
        "Museum Het Kabinet",
        "Klooster Mariëndaal",
        "Paleisje Noordeinde",
        "Boerderij Het Korenveld",
        "Theater De Spiegel",
        "Jachthuis De Hoge Kamp",
        "Villa Amstelrust",
        "Slot Loevestein",
        "Kurhaus Scheveningen",
        "Station Haarlem",
        "Bibliotheek Het Kompas",
        "Orangerie Bloemenhof",
        "Rederij De Zeearend",
        "Molen De Valk",
        "Galerie De Meester",
        "Conferentieoord De Beek",
        "Kasteelheerlijkheid Groenendaal"
    )

    private val scenarioTemplates = listOf(
        "Tijdens een stormachtige avond werd %s levenloos aangetroffen. Elke kamer, rij en kolom bevat precies één persoon. De dader stond als enige diagonaal naast het slachtoffer.",
        "De gasten van %s werden opgeschrikt door een dodelijk misdrijf tegen %s. Gebruik de aanwijzingen om ieders positie te bepalen en ontmasker de enige verdachte diagonaal naast het slachtoffer.",
        "Op %s is %s om het leven gebracht. Onderzoek de plattegrond: plaats alle personen zonder dat er twee in dezelfde rij, kolom of kamer staan. Alleen de moordenaar staat diagonaal naast het slachtoffer."
    )

    fun buildTitle(puzzleNumber: Int, random: Random): String {
        val prefix = titlePrefixes[(puzzleNumber * 3 + random.nextInt(titlePrefixes.size)) % titlePrefixes.size]
        val location = locationNames[(puzzleNumber * 7 + random.nextInt(locationNames.size)) % locationNames.size]
        return "$prefix $location"
    }

    fun buildScenario(locationTitle: String, victimName: String, random: Random): String {
        val template = scenarioTemplates[random.nextInt(scenarioTemplates.size)]
        val shortLoc = locationTitle.substringAfter("in ").substringAfter("van ").substringAfter("over ").substringAfter("op ").substringAfter("rond ")
        return if (template.indexOf("%s") != template.lastIndexOf("%s")) {
            template.format(shortLoc, victimName)
        } else {
            template.format(victimName)
        }
    }

    fun pickPersons(gridSize: Int, random: Random): List<Person> {
        val victim = victims[random.nextInt(victims.size)]
        val needed = gridSize - 1
        val womenCount = needed / 2 + (if (needed % 2 == 1 && random.nextBoolean()) 1 else 0)
        val menCount = needed - womenCount

        val chosenWomen = femaleSuspects.shuffled(random).take(womenCount)
        val chosenMen = maleSuspects.shuffled(random).take(menCount)
        val chosenSuspects = (chosenWomen + chosenMen).shuffled(random)

        val result = mutableListOf<Person>()
        result.add(
            Person(
                index = 0,
                name = victim.name,
                role = victim.role,
                initial = victim.initial,
                isVictim = true,
                colorIndex = 0,
                gender = victim.gender,
                avatarId = victim.avatarId
            )
        )
        chosenSuspects.forEachIndexed { idx, template ->
            result.add(
                Person(
                    index = idx + 1,
                    name = template.name,
                    role = template.role,
                    initial = template.initial,
                    isVictim = false,
                    colorIndex = (idx + 1) % 8,
                    gender = template.gender,
                    avatarId = template.avatarId
                )
            )
        }
        return result
    }

    private val atmosphericQuoteTemplates = listOf(
        "Het raam is verzegeld, de lak nog warm. Wie wilde er zo graag iets binnenhouden?",
        "De klok sloeg twaalf, de kaarsen gingen uit. Wie verliet de kamer net iets te laat?",
        "Een omgestoten glas, een sleutel op de vloer. Niemand zegt een woord, maar het huis onthoudt alles.",
        "De regen tikt zacht tegen de ruiten. Onder de gasten schuilt één leugen te veel.",
        "De open haard smeult nog na. Wie stond er in de schaduw toen het licht uitviel?",
        "Een brief zonder handtekening, een deur op een kier. Elke stap op het parket laat een spoor na.",
        "De muziek stopte plotseling halverwege de wals. Slechts één persoon kent de echte reden.",
        "Het portret kijkt zwijgend toe vanuit de hoek. Kijk goed naar wie waar stond."
    )

    fun extractLocationName(titleNl: String): String {
        val prefixes = listOf("in ", "van ", "over ", "op ", "rond ")
        for (p in prefixes) {
            if (p in titleNl) return titleNl.substringAfter(p)
        }
        return titleNl
    }

    fun buildAtmosphericQuote(puzzleNumber: Int, victimName: String): String {
        val idx = kotlin.math.abs(puzzleNumber * 13 + victimName.hashCode()) % atmosphericQuoteTemplates.size
        return atmosphericQuoteTemplates[idx]
    }

    fun difficultyForPuzzleNumber(puzzleNumber: Int): Difficulty = when {
        puzzleNumber <= 2500 -> Difficulty.BEGINNER
        puzzleNumber <= 5000 -> Difficulty.GEVORDERD
        puzzleNumber <= 7500 -> Difficulty.UITDAGEND
        else -> Difficulty.EXPERT
    }
}
