# AGENTS.md

Nouri ist eine Android-App zum Zählen von Essensportionen (Gemüse, Obst, Fleisch) und Sport. Einzelnes Modul `:app`, Kotlin, XML-Layouts mit View Binding (noch kein Compose).

## Zielrichtung

- Maßgeblich sind die aktuellen Empfehlungen von Google auf developer.android.com. Dort nachsehen, statt sich auf älteres Wissen zu verlassen.
- Neuer Code nutzt Jetpack Compose mit Material 3, `ViewModel` mit `StateFlow` und unidirektionalem Datenfluss sowie DataStore (Einstellungen, einfache Werte) oder Room (strukturierte Daten).
- Der bestehende Code muss nicht erhalten bleiben. Auch die Fragments oder die ganze App dürfen neu geschrieben werden, wenn das sinnvoll ist.
- Nur stabile Versionen von Bibliotheken und Werkzeugen verwenden, keine Alpha- oder Beta-Versionen.

## Befehle

Im Projektverzeichnis ausführen, unter Windows mit `.\gradlew.bat`. Gradle braucht ein JDK ab Version 17. Fehlt `JAVA_HOME`, das JDK von Android Studio verwenden (Windows: `C:\Program Files\Android\Android Studio\jbr`).

| Zweck | Befehl |
| --- | --- |
| Debug-APK bauen | `./gradlew assembleDebug` |
| Unit-Tests | `./gradlew testDebugUnitTest` |
| Einzelner Test | `./gradlew testDebugUnitTest --tests "de.irishaderer.nouri.ExampleUnitTest"` |
| Lint | `./gradlew lintDebug` |
| Auf Gerät/Emulator installieren | `./gradlew installDebug` |
| Instrumented Tests | `./gradlew connectedDebugAndroidTest` |

`connectedDebugAndroidTest` braucht ein laufendes Gerät und kann die App samt gespeicherter Zählerstände davon entfernen. Vorher nachfragen.

## Aktueller Aufbau

Code in `app/src/main/java/de/irishaderer/nouri/`, Layouts in `app/src/main/res/layout/`.

- `MainActivity`: enthält nur `TabLayout` und `ViewPager2`, keine Fachlogik.
- `FragmentStateAdapter`: ordnet Tab-Positionen den Fragments zu. Heißt wie die AndroidX-Oberklasse, daher auf Imports achten.
- `CountingFragment`: Zähler, Buttons und Speicherung.
- `CheckVeggiesFragment`: noch ein leerer Platzhalter.

## Konventionen

- Bezeichner im Code auf Englisch. UI-Texte und Commit-Nachrichten auf Deutsch.
- Offizieller Kotlin-Stil (`kotlin.code.style=official`).
- Neue UI-Texte in `res/values/strings.xml` anlegen, auch wenn ältere Layouts sie noch fest enthalten.
- Abhängigkeiten in `app/build.gradle` eintragen, Plugin- und Kotlin-Version in der obersten `build.gradle`. Versionsupdates als eigenen Commit.
- Nur solange es Fragments gibt: Binding in `onCreateView` erzeugen, Views in `onViewCreated` einrichten, Binding in `onDestroyView` auf `null` setzen. Die Wurzel eines Tab-Layouts muss in Breite und Höhe `match_parent` sein, sonst stürzt `ViewPager2` ab.

## Gespeicherte Daten

Die Zähler liegen in den SharedPreferences `sharedPrefNahrung` (`Gemüse`, `Obst`, `Fleisch`) und `sharedPrefBewegung` (`Sport`). Bei einem Wechsel des Speichers (z. B. zu DataStore) die vorhandenen Werte migrieren, sonst verlieren Nutzer ihre Stände. Zähler dürfen nicht unter 0 fallen.

## Git

- Agents dürfen selbstständig committen und pushen, auch unvollständige Stände. Diese in der Commit-Nachricht mit `WIP:` kennzeichnen.
- Möglichst wenige Branches: direkt auf `master` arbeiten. Falls doch ein Branch nötig ist, nach dem Übernehmen löschen.
- `local.properties`, Schlüssel und Zugangsdaten nie committen.

## Vor dem Abschluss

1. `assembleDebug`, `testDebugUnitTest` und `lintDebug` ausführen.
2. Die vorhandenen Tests sind nur Beispiele und prüfen kein App-Verhalten. UI-Änderungen deshalb auf einem Emulator ansehen und für neue Logik Tests ergänzen.
3. Diese Datei anpassen, wenn sich Aufbau, Befehle oder Konventionen geändert haben.
