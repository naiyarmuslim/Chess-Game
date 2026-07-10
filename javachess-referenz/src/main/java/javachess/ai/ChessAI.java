package javachess.ai;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javachess.gameobjects.Move;
import javachess.gameobjects.Piece;
import javachess.gameobjects.PieceColor;
import javachess.playground.Board;

/**
 * Einfacher Computergegner fuer den PvE-Modus: liest alle legalen Zuege
 * vom Board, bevorzugt den wertvollsten Schlagzug (Punkte-Heuristik),
 * sonst Zufall. (Mitglied 5)
 */
public class ChessAI {

    private final Random random = new Random();

    /** Liefert einen legalen Zug oder null (Matt/Patt). */
    public Move chooseMove(Board board, PieceColor color) {
        List<Move> moves = board.allLegalMoves(color);
        if (moves.isEmpty()) {
            return null;
        }
        List<Move> bestCaptures = new ArrayList<>();
        int bestValue = 0;
        for (Move move : moves) {
            int value = captureValue(board, move);
            if (value > bestValue) {
                bestValue = value;
                bestCaptures.clear();
                bestCaptures.add(move);
            } else if (value == bestValue && value > 0) {
                bestCaptures.add(move);
            }
        }
        List<Move> pool = bestCaptures.isEmpty() ? moves : bestCaptures;
        return pool.get(random.nextInt(pool.size()));
    }

    /** Punktwert der geschlagenen Figur (0 = kein Schlagzug). */
    private int captureValue(Board board, Move move) {
        if (move.isEnPassant()) {
            return 1;
        }
        Piece target = board.getPiece(move.getToRow(), move.getToCol());
        return target == null ? 0 : target.getValue();
    }
}
