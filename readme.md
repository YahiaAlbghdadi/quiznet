# QuizNet

- Yahia Albaghdadi (ic26b166@technikum-wien.at)
- Yasen Mihov (mr26x001@technikum-wien.at)

## Beschreibung

QuizNet ist ein Multiplayer-Quizspiel für das lokale Netzwerk (ähnlich wie Kahoot), umgesetzt mit JavaFX.
Ein Host startet den Server und lädt einen Fragenkatalog aus einer CSV-Datei. Spieler verbinden sich
über TCP mit dem Client, beantworten die Fragen auf Zeit und sehen am Ende die Rangliste.

Die Kommunikation zwischen Server und Client ist selbst auf Socket-Ebene (TCP, im Overkill zusätzlich UDP)
implementiert, es werden keine zusätzlichen Libraries oder Frameworks verwendet.

## Meilensteine

### Must Have Features (Genügend – 4)

- [ ] **Yahia Albaghdadi – TCP-Server & Fragen**
  - ServerSocket mit eigenem Thread pro Client (`ClientHandler`)
  - Lobby mit Spielerliste, doppelte Namen werden abgelehnt
  - Klassenhierarchie `Question` → `MultipleChoiceQuestion` → `TrueFalseQuestion` (Overriding von `checkAnswer()` / `getType()`, mehrere Konstruktoren)
  - Fragen werden aus einer CSV-Datei geladen, fehlerhafte Zeilen lösen eine eigene `QuestionFormatException` mit Zeilennummer aus
  - Host-GUI: Fragen laden, verbundene Spieler sehen, Spiel starten
- [ ] **Yasen Mihov – JavaFX-Client & Verbindung**
  - FXML-GUI mit Verbindungs-, Lobby-, Frage- und Ergebnisansicht
  - Verbindungsaufbau und Empfangen von Nachrichten laufen in eigenen Threads, GUI-Updates über `Platform.runLater`
  - Klassenhierarchie `Message` → `JoinMessage`, `AnswerMessage`, `QuestionMessage`, … (Overriding von `encode()`)
  - Die letzten Verbindungsdaten (Name, Host, Port) werden in einer `.properties`-Datei gespeichert
  - Verbindungsfehler (unbekannter Host, Server nicht erreichbar, Timeout) werden abgefangen und in der GUI angezeigt

### Should Have Features (Befriedigend – 3)

- [ ] **Yahia Albaghdadi – Weitere Fragetypen & Punktesystem:** neuer Fragetyp `EstimateQuestion` (Schätzfrage, der nächste Wert gewinnt), Punkte abhängig von der Antwortzeit
- [ ] **Yasen Mihov – Countdown & Live-Rangliste:** Countdown pro Frage, nach jeder Frage Anzeige von richtig/falsch, der richtigen Antwort und der aktuellen Rangliste

### Nice to Have Features (Gut – 2)

- [ ] **Yahia Albaghdadi – Logging & Highscores:** Der Server schreibt eine Log-Datei, eine ewige Highscore-Liste wird in einer Datei gespeichert und in der App angezeigt
- [ ] **Yasen Mihov – Fragen-Editor:** eigene Ansicht zum Erstellen und Bearbeiten von Fragenkatalogen mit Eingabeprüfung, Speichern als CSV

### Overkill (Sehr Gut – 1)

- [ ] **Yahia Albaghdadi – Automatische Server-Suche:** Der Server kündigt sich per UDP-Broadcast im LAN an, Clients wählen aus einer Liste offener Spiele
- [ ] **Yasen Mihov – Reconnect:** Spieler können nach einem Verbindungsabbruch dem laufenden Spiel wieder beitreten, der Punktestand bleibt erhalten

## Abdeckung der Anforderungen (Must Have)

| Anforderung | Umsetzung |
|---|---|
| Vererbung, Overriding, mehrere Konstruktoren | `Question`-Hierarchie (A), `Message`-Hierarchie (B) |
| Zugriffsrechte | private Felder, `protected` Konstruktoren in Basisklassen, package-private Server-Interna |
| Exception Handling | `QuestionFormatException`, fehlerhafte CSV-Dateien (A), Verbindungsfehler und ungültige Nachrichten (B) |
| File IO | Fragenkatalog als CSV (A), Einstellungen als `.properties` (B) |
| Multithreading | Thread pro Client am Server (A), Verbindungs- und Empfangs-Threads am Client (B) |
| GUI | Host-Ansicht (A), Spieler-Client in FXML (B) |
| Networking | TCP-Sockets, eigenes Nachrichtenprotokoll (A + B) |
