# Sudoku – Java Desktop-Spiel

Ein Sudoku-Spiel mit grafischer Benutzeroberfläche, das vollständig in **Java** entwickelt wurde. Das Spiel startet direkt mit einem Hauptmenü und bietet zufällig erzeugte Sudoku-Rätsel, vier Schwierigkeitsstufen sowie eine Punkte- und Highscorewertung.

## Funktionen

- **Vier Schwierigkeitsstufen:** Leicht (30 zu entfernende Felder), Mittel (40), Schwer (50) und Extrem (58)
- **Automatisch generierte 9×9-Sudokus:** Der Generator verwendet Backtracking und prüft beim Entfernen von Zahlen, ob die Lösung eindeutig bleibt.
- **Intuitive Desktop-Oberfläche** mit Hauptmenü, Schwierigkeitsauswahl, Optionen und Highscoreliste
- **Notizmodus** zum Eintragen vorläufiger Zahlen
- **Optionale Hilfen:** Fehler sofort anzeigen, gleiche Zahlen hervorheben sowie Zeile und Spalte markieren
- **Timer und Punktesystem:** Punkte für richtige Eingaben, Abzug für Fehler und ein zeitabhängiger Bonus beim Lösen
- **Top-10-Highscores** mit Name, Punktzahl, Spielzeit und Datum

## Voraussetzungen

- Installiertes **Java Development Kit (JDK)** zum Kompilieren (z. B. Java 17 oder neuer)
- Desktop-System mit grafischer Oberfläche

Das Projekt verwendet Java Swing und benötigt keine zusätzlichen Bibliotheken.

## Spiel starten

### Über eine Java-IDE

1. Repository herunterladen oder klonen:

   ```bash
   git clone https://github.com/wedel88/sudoku.git
   ```

2. Das Projekt in einer Java-IDE (z. B. IntelliJ IDEA) öffnen.
3. Die Klasse **`sudoku.SudokuApp`** aus `src/sudoku/SudokuApp.java` ausführen.

Das Hauptmenü erscheint automatisch. Eine separate Installation des Spiels ist nicht erforderlich.

### Über das Terminal

Im Hauptverzeichnis des Projekts ausführen:

```bash
javac -encoding UTF-8 -d out src/sudoku/sudoku.java src/sudoku/SudokuApp.java
java -cp out sudoku.SudokuApp
```

Damit werden die beiden Java-Dateien kompiliert und anschließend das Spiel gestartet. Für die Befehle muss `javac` und `java` im Systempfad verfügbar sein.

## Bedienung

1. Im Hauptmenü **Start Game** wählen.
2. Einen Schwierigkeitsgrad auswählen.
3. Freie Felder anklicken und Zahlen von **1 bis 9** eingeben.
4. Über **Notiz-Modus** vorläufige Einträge setzen oder den Modus wieder ausschalten.
5. Unter **Optionen** die gewünschten Markierungs- und Fehlerhilfen einstellen.
6. Nach dem vollständigen Lösen wird die Punktzahl inklusive Zeitbonus angezeigt. Anschließend kann ein Name für die Highscoreliste eingegeben werden.

Im Hauptmenü können die bisherigen **Highscores** eingesehen werden.

## Highscores speichern

Die Highscoreliste wird lokal in einer Datei namens **`highscores.dat`** gespeichert. Sie enthält die zehn besten Ergebnisse und wird beim nächsten Programmstart wieder geladen.

**Wichtig:** Für die dauerhafte Speicherung muss das Spiel mit Schreibrechten im aktuellen Arbeitsverzeichnis gestartet werden. Bei der Nutzung über eine IDE oder beim direkten Kompilieren hängt der Speicherort daher vom eingestellten Arbeitsverzeichnis ab. Wenn du das Spiel als eigenständig ausführbare Version bereitstellst, achte ebenfalls auf einen beschreibbaren Speicherort.

Eine separate Windows-`.exe` ist für die Speicherung technisch nicht erforderlich; entscheidend ist, dass Java die Datei `highscores.dat` anlegen und später wieder lesen kann.

## Technologien

- **Java** – Spiellogik und Anwendung
- **Java Swing / AWT** – grafische Benutzeroberfläche
- **Backtracking** – Sudoku-Generierung und Lösungsprüfung
- **Java Object Serialization** – lokale Speicherung der Highscores

## Projektstruktur

```text
sudoku/
└── src/
    └── sudoku/
        ├── SudokuApp.java   # Benutzeroberfläche, Spielablauf, Punkte und Highscores
        └── sudoku.java      # Sudoku-Generator und Validierungslogik
```

## Repository

Quellcode: [github.com/wedel88/sudoku](https://github.com/wedel88/sudoku)
