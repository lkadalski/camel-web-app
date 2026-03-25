# README

# Aufgabenstellung
Im Rahmen dieser Bewerbung hast du die Möglichkeit verschiedene Aufgaben im Bereich Enterprise Application Integration lösen, indem du Integrationsschnittstellen mit Apache Camel entwickelst.

# Technische Voraussetzungen
1. Maven (min. Apache Maven 3.8.7) installiert
2. Java (min. openjdk 17.0.9) installiert

## Aufgabe 1 Camel Application Setup

1. Navigiere in ein Verzeichnis deiner Wahl auf deinem Rechner.
2. Generiere ein neues Camel-Projekt mit Maven. Verwende für `groupId`, `artifactId` und `version` vorerst Platzhalterwerte:

```bash
mvn archetype:generate -DarchetypeGroupId=org.apache.camel.archetypes -DarchetypeArtifactId=camel-archetype-java -DarchetypeVersion=3.1.0
```

3. Importiere das erstellte Projekt in deine bevorzugte IDE (z.B. IntelliJ IDEA).
4. Untersuche die `MyRouteBuilder` Klasse und versuche die Funktionsweise zu verstehen.
5. Starte die `MainAp` Klasse und beobachte den Prozess.
6. Verifiziere, ob in `target/messages` Dateien erzeugt wurden.

## Aufgabe 2 Datenverarbeitung und XML-Mapping

1. Speichere die bereitgestellten Testdateien in einem lokalen Verzeichnis. Die Daten findest du in den Verzeichnissen `SEAIFOO1` bis `SEAIFOO3`.
2. Konfiguriere die Namen der Verzeichnisse in einer YAML-Konfigurationsdatei.
3. Erstelle eine Camel-Route, die Testdateien mit einem `.csv` Dateinamenmuster einliest.
4. Extrahiere den Schlüssel (entspricht dem Dateinamen) und den zugehörigen Wert aus den CSV-Dateien.
5. Verwende Freemarker, um den Inhalt in eine XML-Struktur zu überführen. Dabei soll der Schlüssel (`SEAIFOO00x`) als `Code` und der Wert als `ItemValue` im XML verwendet werden.
  ##### Quelle
  - https://freemarker.apache.org/index.html
6. Validiere das generierte XML gegen die mitgelieferte XSD-Datei `format.xsd`.
7. Schreibe das validierte XML in das Verzeichnis src/data.

## Aufgabe 3 Dateiverarbeitung und Routing

1. Dupliziere ein XML aus src/data, nenne sie bspw. message3.xml, ändere die Namen sowie die city auf "Karlsruhe"
2. Mach dich etwas mit der Doku zur File-Component vertraut: https://camel.apache.org/components/latest/file-component.html
3. Passe die Route so an
  4. dass XMLs mit city=Karlsruhe im Ordner target/messages/de landen
  5. dass XMLs mit city=London
    6. nicht mehr mit dem Originalinhalt ins Ziel geschrieben werden, sondern stattdessen der konstante String "foo" in die Zieldatei geschrieben wird
    7. die Zieldatei den Namen "uk.txt" anstatt des Originalnamens erhält

## Aufgabe 4 JSON Verarbeitung

1. Dupliziere ein XML aus src/data, nenne sie bspw. message4.json und konvertiere den Inhalt nach JSON um
2. Baue die Komponente so um, dass sie via JSON Path funktioniert
  ##### Quellen
  - https://camel.apache.org/components/4.0.x/languages/jsonpath-language.html
  - https://camel.apache.org/manual/latest/json.html
  - https://camel.apache.org/components/3.14.x/dataformats/json-jackson-dataformat.html

## Aufgabe 5 REST API Integration

1. Suche dir eine öffentliche API deiner Wahl und setze einen REST Call dagegen ab
2. Schreibe die Response in eine Datei

  - https://camel.apache.org/components/latest/file-component.html
  - https://camel.apache.org/manual/latest/rest-dsl.html
  - (https://camel.apache.org/components/latest/rest-component.html)
  
3. Provoziere einen Fehler in der ausgesuchten API, fange ihn ab und schreibe ihn ins Log. 
