# AGENTS.md

Nouri ist eine Android-App zum Zählen von Essensportionen (Gemüse, Obst, Fleisch) und Sport. Einzelnes Modul `:app`, Kotlin, XML-Layouts mit View Binding (kein Compose).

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

## Aufbau

Code in `app/src/main/java/de/irishaderer/nouri/`, Layouts in `app/src/main/res/layout/`.

- `MainActivity`: enthält nur `TabLayout` und `ViewPager2`, keine Fachlogik.
- `FragmentStateAdapter`: ordnet Tab-Positionen den Fragments zu. Heißt wie die AndroidX-Oberklasse, daher auf Imports achten.
- `CountingFragment`: Zähler, Buttons und Speicherung.
- `CheckVeggiesFragment`: noch ein leerer Platzhalter.

Ein neuer Tab braucht drei Änderungen: `getItemCount()` und `createFragment()` im Adapter sowie den Titel in `MainActivity`.

## Konventionen

- Bezeichner im Code auf Englisch. UI-Texte, View-IDs (`buObstPlus`, `tvAusgabeObst`) und Commit-Nachrichten überwiegend auf Deutsch.
- Offizieller Kotlin-Stil (`kotlin.code.style=official`).
- Fragments: Binding in `onCreateView` erzeugen, Views in `onViewCreated` einrichten, Binding in `onDestroyView` auf `null` setzen. Vorlage ist `CountingFragment`.
- Die Wurzel eines Tab-Layouts muss in Breite und Höhe `match_parent` sein, sonst stürzt `ViewPager2` ab.
- Neue UI-Texte in `res/values/strings.xml` anlegen, auch wenn ältere Layouts sie noch fest enthalten.
- Abhängigkeiten in `app/build.gradle` eintragen, Plugin- und Kotlin-Version in der obersten `build.gradle`. Versionen nicht nebenbei aktualisieren.

## Gespeicherte Daten

Die Zähler liegen in den SharedPreferences `sharedPrefNahrung` (`Gemüse`, `Obst`, `Fleisch`) und `sharedPrefBewegung` (`Sport`). Diese Namen und Schlüssel nicht umbenennen, sonst verlieren Nutzer ihre Stände. Zähler dürfen nicht unter 0 fallen.

## Vor dem Abschluss

1. `assembleDebug`, `testDebugUnitTest` und `lintDebug` ausführen.
2. Die vorhandenen Tests sind nur Beispiele und prüfen kein App-Verhalten. UI-Änderungen deshalb auf einem Emulator ansehen und für neue Logik Tests ergänzen.
3. Nur auf ausdrücklichen Wunsch committen oder pushen. `local.properties` nie committen.
