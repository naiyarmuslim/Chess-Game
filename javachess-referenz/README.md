# JavaChess – Gruppenprojekt

Spielbares Schachspiel (Swing, ohne externe Libraries) mit PvP- und PvE-Modus.

## Just Play
Eclipse: Rechtsklick auf `javachess.controller.GameController` → Run As → Java Application.
Konsole: `mvn package && java -jar target/javachess-1.0.0-SNAPSHOT.jar`

Modus umschalten: Menü **Spiel** → "Spieler gegen Spieler (PvP)" / "Spieler gegen Computer (PvE)".

## Pakete
- `javachess.gameobjects` – abstrakte `Piece`-Basisklasse + 6 Figurenklassen
- `javachess.playground`  – `Board` (Zugausführung, Schach-/Matt-/Patt-Logik)
- `javachess.controller`  – `GameController` (Spielablauf, main-Methode)
- `javachess.rendering`   – `ChessPanel`, `ChessFrame`, `PieceDebugFrame`
- `javachess.ai`          – `ChessAI` (Punkte-Heuristik für PvE)

Tests liegen strikt getrennt unter `src/test/java/javachess/test/...`
(Vorlage: `PawnTest` mit main-Methode für visuelles Testen + @Test für die CI).

Arbeitsaufteilung und Commit-Fahrpläne: siehe `instructions_member1.txt` bis `instructions_member6.txt`.
