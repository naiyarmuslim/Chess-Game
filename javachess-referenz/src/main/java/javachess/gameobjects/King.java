package javachess.gameobjects;

import java.util.List;

import javachess.playground.Board;

/** Koenig: 1 Feld in jede Richtung + Rochade; zentrale Figur der Schach-Logik. (Mitglied 4) */
public class King extends Piece {

    private static final int[][] OFFSETS = {
            {-1, -1}, {-1, 0}, {-1, 1}, {0, -1},
            {0, 1}, {1, -1}, {1, 0}, {1, 1}
    };

    public King(PieceColor color, Board board, int row, int col) {
        super(color, board, row, col);
    }

    @Override
    public List<Move> getPseudoMoves() {
        List<Move> moves = stepMoves(OFFSETS);
        addCastlingMoves(moves);
        return moves;
    }

    /**
     * Rochade: Koenig und beteiligter Turm duerfen noch nie gezogen haben,
     * die Felder dazwischen sind frei, der Koenig steht nicht im Schach und
     * zieht nicht ueber ein oder auf ein bedrohtes Feld.
     */
    private void addCastlingMoves(List<Move> moves) {
        if (moved || board.isSquareAttacked(row, col, color.opposite())) {
            return;
        }
        PieceColor enemy = color.opposite();
        // Kurze Rochade (Koenigsfluegel, Turm auf Spalte 7)
        if (isUnmovedRook(row, 7)
                && board.isEmpty(row, 5) && board.isEmpty(row, 6)
                && !board.isSquareAttacked(row, 5, enemy)
                && !board.isSquareAttacked(row, 6, enemy)) {
            moves.add(Move.castle(row, col, 6));
        }
        // Lange Rochade (Damenfluegel, Turm auf Spalte 0)
        if (isUnmovedRook(row, 0)
                && board.isEmpty(row, 1) && board.isEmpty(row, 2) && board.isEmpty(row, 3)
                && !board.isSquareAttacked(row, 3, enemy)
                && !board.isSquareAttacked(row, 2, enemy)) {
            moves.add(Move.castle(row, col, 2));
        }
    }

    private boolean isUnmovedRook(int r, int c) {
        Piece p = board.getPiece(r, c);
        return p instanceof Rook && p.getColor() == color && !p.hasMoved();
    }

    /**
     * Bedroht nur die 8 Nachbarfelder. WICHTIG: nutzt NICHT getPseudoMoves,
     * sonst wuerde die Rochade-Pruefung endlos rekursiv isSquareAttacked rufen.
     */
    @Override
    public boolean attacksSquare(int targetRow, int targetCol) {
        int dr = Math.abs(targetRow - row);
        int dc = Math.abs(targetCol - col);
        return dr <= 1 && dc <= 1 && (dr + dc) > 0;
    }

    @Override
    public String getSymbol() {
        return color == PieceColor.WHITE ? "\u2654" : "\u265A";
    }

    @Override
    public int getValue() {
        return 0;
    }

    @Override
    public Piece copyFor(Board target) {
        return copyStateTo(new King(color, target, row, col));
    }
}
