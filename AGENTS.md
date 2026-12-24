# AGENTS.md

Nouri ist eine Android-App zum Zählen von Essensportionen (Gemüse, Obst, Fleisch) und Bewegung. Einzelnes Modul `:app`, Kotlin, Jetpack Compose mit Material 3.

## Zielrichtung

- Maßgeblich sind die aktuellen Empfehlungen von Google auf developer.android.com. Dort nachsehen, statt sich auf älteres Wissen zu verlassen.
- `ViewModel` mit `StateFlow` und unidirektionalem Datenfluss. DataStore für einfache Werte, Room erst für strukturierte Daten.
- Bestehender Code muss nicht erhalten bleiben und darf neu geschrieben werden, wenn das sinnvoll ist.
- Nur stabile Versionen von Bibliotheken und Werkzeugen verwenden, keine Alpha- oder Beta-Versionen.

## Befehle

Im Projektverzeichnis ausführen, unter Windows mit `.\gradlew.bat`. Gradle braucht ein JDK ab Version 17. Fehlt `JAVA_HOME`, das JDK von Android Studio verwenden (Windows: `C:\Program Files\Android\Android Studio\jbr`).

| Zweck | Befehl |
| --- | --- |
| Debug-APK bauen | `./gradlew assembleDebug` |
| Unit-Tests | `./gradlew testDebugUnitTest` |
| Einzelne Testklasse | `./gradlew testDebugUnitTest --tests "*CountersViewModelTest"` |
| Lint | `./gradlew lintDebug` |
| Auf Gerät/Emulator installieren | `./gradlew installDebug` |
| Instrumented Tests | `./gradlew connectedDebugAndroidTest` |

`connectedDebugAndroidTest` kann die App samt Zählerständen vom Gerät entfernen. Schonender ist es, beide APKs mit `adb install -r` zu installieren (Test-APK zusätzlich mit `-t`) und dann auszuführen:

`adb shell am instrument -w de.irishaderer.nouri.test/androidx.test.runner.AndroidJUnitRunner`

## Aufbau

Code in `app/src/main/java/de/irishaderer/nouri/`:

- `NouriApplication`: erzeugt das Repository (manuelle Dependency Injection, kein Hilt).
- `data/`: `RoomTrackingRepository` setzt `TrackingRepository` (aktuell gültige Einträge) und `StatisticsRepository` (Einträge je Woche) um. `TrackingDatabase` enthält Tabellen und DAO, `LegacyDataStore` übernimmt Daten älterer Versionen.
- `ui/NouriApp.kt`: Grundgerüst und Navigation. Ein neuer Tab ist ein Eintrag in `Destination` und ein Zweig im `when`.
- `ui/counters/`: Zähler, je Tab nach `CounterCategory` gefiltert (Tabs „Nahrung“ und „Bewegung“). `CounterUnit` legt fest, ob eine Zahl (`CounterCard`), Minuten (`MinutesCard`) oder einzelne Sporteinheiten mit Sportart und Dauer (`ExerciseCard`) erfasst werden. Neue Sportarten kommen in `Sport`, `strings.xml` und `Sport.label`. `CountersRoute` verbindet das ViewModel, `CountersScreen` ist zustandslos und damit testbar. `ProduceCard` ist die aufklappbare Liste für „Gemüsesorten“ und „Obstsorten“ mit dem Wochenziel von je 10 Sorten. Neue Sorten kommen alphabetisch in `Produce`, `strings.xml` und `Produce.label` (`ui/Labels.kt`).
- `ui/statistics/`: Tab „Statistik“ mit Wochenansicht. `WeekBarChart` (Balken) und `ProduceRankingCard` (Kreisdiagramm der häufigsten Sorten über die gesamte Zeit) kommen ohne zusätzliche Bibliothek aus.
- `ui/MovementGoalCard.kt`: Wochenziel von 150 Minuten, Alltagsbewegung und Sport zusammen. Steht in „Bewegung“ und „Statistik“.
- `ui/theme/`: Farben für hell und dunkel.

## Konventionen

- Bezeichner im Code auf Englisch. UI-Texte, Kommentare und Commit-Nachrichten auf Deutsch.
- Offizieller Kotlin-Stil (`kotlin.code.style=official`).
- UI-Texte in `res/values/strings.xml`, Icons als Vektor in `res/drawable/`. Symbol-Buttons brauchen eine `contentDescription`.
- Versionen und Abhängigkeiten stehen in `gradle/libs.versions.toml`. Versionsupdates als eigenen Commit.
- Das Plugin `org.jetbrains.kotlin.android` nicht hinzufügen, das Android Gradle Plugin bringt Kotlin selbst mit.

## Gespeicherte Daten

Alles liegt in der Room-Datenbank `tracking.db`: `daily_count` je Tag und Zähler, `eaten_produce` je Woche (Beginn Montag 0 Uhr) und Sorte, `exercise_session` je Sporteinheit. Einheiten bis Version 2.12 stehen ohne Sportart als Anzahl in `daily_count` und werden in der Statistik mitgezählt. Angezeigt werden nur Einträge des aktuellen Tages bzw. der aktuellen Woche, ältere bleiben für die Statistik erhalten. Ein Hintergrunddienst ist nicht nötig. `CounterType.storageKey` und die Namen in `Produce` und `Sport` nicht ändern, sonst verlieren Nutzer ihre Stände. Zähler dürfen nicht unter 0 fallen.

Bei Änderungen an den Tabellen die Datenbankversion erhöhen, eine Migration ergänzen und das neue Schema aus `app/schemas/` mit committen. Bis Version 2.9 lagen die Daten im Preferences DataStore `counters`. `legacyMigrations` und `moveTo` übernehmen sie und müssen bleiben.

## Git

- Agents dürfen selbstständig committen und pushen, auch unvollständige Stände. Diese in der Commit-Nachricht mit `WIP:` kennzeichnen.
- Möglichst wenige Branches: direkt auf `master` arbeiten. Falls doch ein Branch nötig ist, nach dem Übernehmen löschen.
- `local.properties`, Schlüssel und Zugangsdaten nie committen.

## Vor dem Abschluss

1. `assembleDebug`, `testDebugUnitTest` und `lintDebug` ausführen.
2. Für neue Logik Tests ergänzen, bevorzugt mit Fakes statt Mocks. UI-Änderungen auf einem Emulator ansehen, auch im Dunkelmodus.
3. Diese Datei anpassen, wenn sich Aufbau, Befehle oder Konventionen geändert haben.
