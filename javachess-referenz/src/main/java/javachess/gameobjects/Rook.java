package javachess.gameobjects;

import java.util.List;

import javachess.playground.Board;

/** Turm: gerade Bewegung; das moved-Flag steuert die Rochade. (Mitglied 3) */
public class Rook extends Piece {

    private static final int[][] STRAIGHT = {
            {-1, 0}, {1, 0}, {0, -1}, {0, 1}
    };

    public Rook(PieceColor color, Board board, int row, int col) {
        super(color, board, row, col);
    }

    @Override
    public List<Move> getPseudoMoves() {
        return slidingMoves(STRAIGHT);
    }

    @Override
    public String getSymbol() {
        return color == PieceColor.WHITE ? "\u2656" : "\u265C";
    }

    @Override
    public int getValue() {
        return 5;
    }

    @Override
    public Piece copyFor(Board target) {
        return copyStateTo(new Rook(color, target, row, col));
    }
}
