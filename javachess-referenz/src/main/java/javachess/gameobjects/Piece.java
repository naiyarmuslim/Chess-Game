package javachess.gameobjects;

import java.util.ArrayList;
import java.util.List;

import javachess.playground.Board;

/**
 * Abstrakte Basisklasse aller Figuren. Jede Figur kennt ihre Farbe, ihr
 * Board und ihre Position und liefert ihre pseudo-legalen Zuege
 * (ohne Selbst-Schach-Pruefung - die uebernimmt das Board).
 */
public abstract class Piece {

    protected final PieceColor color;
    protected final Board board;
    protected int row;
    protected int col;
    protected boolean moved;

    protected Piece(PieceColor color, Board board, int row, int col) {
        this.color = color;
        this.board = board;
        this.row = row;
        this.col = col;
    }

    public PieceColor getColor() { return color; }
    public int getRow() { return row; }
    public int getCol() { return col; }
    public boolean hasMoved() { return moved; }

    /** Wird vom Board beim Ausfuehren eines Zugs aufgerufen. */
    public void setPosition(int row, int col) {
        this.row = row;
        this.col = col;
    }

    /** Merkt sich, dass die Figur gezogen hat (fuer Rochade/Doppelschritt). */
    public void markMoved() {
        this.moved = true;
    }

    /** Alle pseudo-legalen Zuege dieser Figur (Weg frei, Ziel kein eigener Stein). */
    public abstract List<Move> getPseudoMoves();

    /** Unicode-Symbol fuer die GUI, z. B. "\u265E". */
    public abstract String getSymbol();

    /** Materialwert (Bauer 1 ... Dame 9, Koenig 0) fuer die KI. */
    public abstract int getValue();

    /** Erzeugt eine Kopie dieser Figur fuer das angegebene Ziel-Board. */
    public abstract Piece copyFor(Board target);

    /** Uebertraegt den Zustand (moved-Flag) auf eine Kopie. */
    protected <T extends Piece> T copyStateTo(T target) {
        target.moved = this.moved;
        return target;
    }

    /**
     * Greift diese Figur das Feld (row, col) an? Standard: das Feld kommt in
     * den Pseudo-Zuegen vor. Bauer und Koenig ueberschreiben das.
     */
    public boolean attacksSquare(int targetRow, int targetCol) {
        for (Move move : getPseudoMoves()) {
            if (move.targets(targetRow, targetCol)) {
                return true;
            }
        }
        return false;
    }

    // ------------------------------------------------------------------
    // Gemeinsame Helfer fuer die Unterklassen
    // ------------------------------------------------------------------

    /** true, wenn auf (r, c) eine gegnerische Figur steht. */
    protected boolean isEnemy(int r, int c) {
        Piece p = board.getPiece(r, c);
        return p != null && p.getColor() != color;
    }

    /** Sprung-/Schrittzuege (Springer, Koenig): Ziel leer oder Gegner. */
    protected List<Move> stepMoves(int[][] offsets) {
        List<Move> moves = new ArrayList<>();
        for (int[] o : offsets) {
            int r = row + o[0];
            int c = col + o[1];
            if (Board.isInside(r, c) && (board.isEmpty(r, c) || isEnemy(r, c))) {
                moves.add(new Move(row, col, r, c));
            }
        }
        return moves;
    }

    /** Gleitende Zuege (Laeufer, Turm, Dame) entlang der Richtungen. */
    protected List<Move> slidingMoves(int[][] directions) {
        List<Move> moves = new ArrayList<>();
        for (int[] d : directions) {
            int r = row + d[0];
            int c = col + d[1];
            while (Board.isInside(r, c)) {
                if (board.isEmpty(r, c)) {
                    moves.add(new Move(row, col, r, c));
                } else {
                    if (isEnemy(r, c)) {
                        moves.add(new Move(row, col, r, c));
                    }
                    break; // Weg blockiert
                }
                r += d[0];
                c += d[1];
            }
        }
        return moves;
    }
}
