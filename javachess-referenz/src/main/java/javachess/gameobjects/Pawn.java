package javachess.gameobjects;

import java.util.ArrayList;
import java.util.List;

import javachess.playground.Board;

/** Bauer: Vorwaerts, Doppelschritt, diagonales Schlagen, En Passant, Umwandlung. (Mitglied 1) */
public class Pawn extends Piece {

    public Pawn(PieceColor color, Board board, int row, int col) {
        super(color, board, row, col);
    }

    private int direction() {
        return color == PieceColor.WHITE ? -1 : 1;
    }

    private int promotionRow() {
        return color == PieceColor.WHITE ? 0 : 7;
    }

    @Override
    public List<Move> getPseudoMoves() {
        List<Move> moves = new ArrayList<>();
        int dir = direction();

        // Einfacher Schritt (nur auf leeres Feld)
        if (board.isEmpty(row + dir, col)) {
            addMoveOrPromotion(moves, row + dir, col);
            // Doppelschritt: noch nie gezogen und beide Felder frei
            if (!moved && board.isEmpty(row + 2 * dir, col)) {
                moves.add(new Move(row, col, row + 2 * dir, col));
            }
        }
        // Diagonales Schlagen + En Passant
        for (int dc : new int[]{-1, 1}) {
            int r = row + dir;
            int c = col + dc;
            if (isEnemy(r, c)) {
                addMoveOrPromotion(moves, r, c);
            }
            if (r == board.getEnPassantRow() && c == board.getEnPassantCol()) {
                moves.add(Move.enPassant(row, col, r, c));
            }
        }
        return moves;
    }

    private void addMoveOrPromotion(List<Move> moves, int toRow, int toCol) {
        if (toRow == promotionRow()) {
            moves.add(Move.promote(row, col, toRow, toCol, Move.Promotion.QUEEN));
        } else {
            moves.add(new Move(row, col, toRow, toCol));
        }
    }

    /** Bauern bedrohen NUR die beiden Diagonalfelder, nie das Feld vor sich. */
    @Override
    public boolean attacksSquare(int targetRow, int targetCol) {
        return targetRow == row + direction()
                && Math.abs(targetCol - col) == 1;
    }

    @Override
    public String getSymbol() {
        return color == PieceColor.WHITE ? "\u2659" : "\u265F";
    }

    @Override
    public int getValue() {
        return 1;
    }

    @Override
    public Piece copyFor(Board target) {
        return copyStateTo(new Pawn(color, target, row, col));
    }
}
