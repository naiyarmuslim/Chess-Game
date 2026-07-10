package javachess.gameobjects;

import java.util.List;

import javachess.playground.Board;

/** Laeufer: diagonale Bewegung mit Kollisionspruefung. (Mitglied 2) */
public class Bishop extends Piece {

    private static final int[][] DIAGONALS = {
            {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };

    public Bishop(PieceColor color, Board board, int row, int col) {
        super(color, board, row, col);
    }

    @Override
    public List<Move> getPseudoMoves() {
        return slidingMoves(DIAGONALS);
    }

    @Override
    public String getSymbol() {
        return color == PieceColor.WHITE ? "\u2657" : "\u265D";
    }

    @Override
    public int getValue() {
        return 3;
    }

    @Override
    public Piece copyFor(Board target) {
        return copyStateTo(new Bishop(color, target, row, col));
    }
}
