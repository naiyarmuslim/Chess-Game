package javachess.gameobjects;

import java.util.List;

import javachess.playground.Board;

/** Springer: L-Sprung, kann Figuren ueberspringen. (Mitglied 2) */
public class Knight extends Piece {

    private static final int[][] OFFSETS = {
            {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2},
            {1, -2}, {1, 2}, {2, -1}, {2, 1}
    };

    public Knight(PieceColor color, Board board, int row, int col) {
        super(color, board, row, col);
    }

    @Override
    public List<Move> getPseudoMoves() {
        return stepMoves(OFFSETS);
    }

    @Override
    public String getSymbol() {
        return color == PieceColor.WHITE ? "\u2658" : "\u265E";
    }

    @Override
    public int getValue() {
        return 3;
    }

    @Override
    public Piece copyFor(Board target) {
        return copyStateTo(new Knight(color, target, row, col));
    }
}
