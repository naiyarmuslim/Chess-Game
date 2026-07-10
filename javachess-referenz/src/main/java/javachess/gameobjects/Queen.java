package javachess.gameobjects;

import java.util.ArrayList;
import java.util.List;

import javachess.playground.Board;

/** Dame: kombiniert Turm- und Laeufer-Bewegung. (Mitglied 3) */
public class Queen extends Piece {

    private static final int[][] ALL_DIRECTIONS = {
            {-1, 0}, {1, 0}, {0, -1}, {0, 1},
            {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
    };

    public Queen(PieceColor color, Board board, int row, int col) {
        super(color, board, row, col);
    }

    @Override
    public List<Move> getPseudoMoves() {
        return new ArrayList<>(slidingMoves(ALL_DIRECTIONS));
    }

    @Override
    public String getSymbol() {
        return color == PieceColor.WHITE ? "\u2655" : "\u265B";
    }

    @Override
    public int getValue() {
        return 9;
    }

    @Override
    public Piece copyFor(Board target) {
        return copyStateTo(new Queen(color, target, row, col));
    }
}
