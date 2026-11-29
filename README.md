# Murdoku NL

Volledig Nederlandstalige offline Murdoku-puzzelapp voor Android (2.500 zaken van Beginner t/m Expert, Dagelijkse Puzzel, Statistieken & Ranglijst, Donkere Modus, 3D-meubels, Geluidseffecten en A4 PDF-export).

## Compileren & Updaten via GitHub

Deze repository bevat een kant-en-klare GitHub Actions workflow (`.github/workflows/android-build.yml`) zodat de app automatisch wordt gebouwd en **altijd updatebaar** blijft zonder dat opgeslagen puzzels, scores of instellingen verloren gaan.

### Waarom elke GitHub-build altijd updatebaar is
1. **Vaste pakketnaam (`applicationId`)**: blijft altijd `com.aistudio.murdokunl.vktmpr`.
2. **Automatisch oplopende `versionCode`**: elke GitHub-build krijgt automatisch `VERSION_CODE = 100 + github.run_number` en een bijpassende `VERSION_NAME`, zodat Android nieuwe APK's altijd als een geldige update herkent.
3. **Vaste handtekening (signing key)**: `debug.keystore.base64` wordt bij elke build hersteld naar `debug.keystore`. Daardoor heeft elke GitHub-APK exact dezelfde digitale handtekening als eerdere builds en installeer je nieuwe versies direct over de bestaande app heen zonder te verwijderen.
4. **Databehoud bij updates**: Room-migraties en Android Auto Backup (`murdoku_nl_offline.db` en `murdoku_preferences.preferences_pb`) bewaren je voortgang, reeksen en ranglijst automatisch.

### Hoe bouw je een nieuwe update op GitHub?
1. Push je wijzigingen naar `main` (of klik in GitHub onder **Actions → Murdoku NL - Build & Release → Run workflow**).
2. Download het nieuwste `.apk`-bestand onder **Artifacts**, of maak een release aan door een tag te pushen:
   ```bash
   git tag v1.1.0
   git push origin v1.1.0
   ```
   Bij een `v*`-tag (of vinkje *Maak ook een GitHub Release aan*) verschijnt de nieuwste `Murdoku-NL-*.apk` direct onder **Releases**.
3. Open in de app het tabblad **Regels** onderaan onder *App-versie & GitHub-updates* om je geïnstalleerde versie te bekijken en direct naar je GitHub Releases-pagina te gaan.

### Optioneel: eigen Play Store / Release-sleutel instellen
Wil je daarnaast ook een gesigneerde Release-APK en `.aab` (Android App Bundle) via GitHub bouwen? Voeg dan onder **Settings → Secrets and variables → Actions** deze drie secrets toe:
- `KEYSTORE_BASE64`: je `.jks` keystore gecodeerd als base64 (`base64 -w 0 my-upload-key.jks`)
- `STORE_PASSWORD`: wachtwoord van je keystore
- `KEY_PASSWORD`: wachtwoord van key alias `upload`
