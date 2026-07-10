package javachess.test.pawn;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javachess.gameobjects.King;
import javachess.gameobjects.Move;
import javachess.gameobjects.Pawn;
import javachess.gameobjects.PieceColor;
import javachess.playground.Board;
import javachess.rendering.PieceDebugFrame;

/**
 * VORLAGE fuer alle Team-Tests ("Zwei-Methoden-Strategie"):
 * - main(): visuelles GUI-Testen der Figur in Eclipse (Run As > Java Application)
 * - @Test:  echte JUnit-Assertions fuer den GitLab-Runner (mvn test, headless)
 */
class PawnTest {

    private Board board;

    /** Visueller Check: zeigt einen Bauern mit seinen legalen Zuegen. */
    public static void main(String[] args) {
        Board b = new Board();
        b.setPiece(7, 4, new King(PieceColor.WHITE, b, 7, 4));
        b.setPiece(0, 4, new King(PieceColor.BLACK, b, 0, 4));
        b.setPiece(6, 3, new Pawn(PieceColor.WHITE, b, 6, 3));
        b.setPiece(5, 2, new Pawn(PieceColor.BLACK, b, 5, 2));
        PieceDebugFrame.show(b, b.legalMovesFrom(6, 3), "Pawn d2 (kann d3, d4, c3 schlagen)");
    }

    @BeforeEach
    void setUp() {
        board = new Board();
        board.setPiece(7, 4, new King(PieceColor.WHITE, board, 7, 4));
        board.setPiece(0, 4, new King(PieceColor.BLACK, board, 0, 4));
    }

    @Test
    void pawnOnStartRowHasSingleAndDoubleStep() {
        board.setPiece(6, 3, new Pawn(PieceColor.WHITE, board, 6, 3));
        List<Move> moves = board.legalMovesFrom(6, 3);
        assertEquals(2, moves.size());
        assertTrue(moves.stream().anyMatch(m -> m.targets(5, 3)), "d3 fehlt");
        assertTrue(moves.stream().anyMatch(m -> m.targets(4, 3)), "d4 fehlt");
    }

    @Test
    void pawnCapturesDiagonallyOnly() {
        board.setPiece(6, 3, new Pawn(PieceColor.WHITE, board, 6, 3));
        board.setPiece(5, 2, new Pawn(PieceColor.BLACK, board, 5, 2));
        board.setPiece(5, 3, new Pawn(PieceColor.BLACK, board, 5, 3));
        List<Move> moves = board.legalMovesFrom(6, 3);
        assertTrue(moves.stream().anyMatch(m -> m.targets(5, 2)), "Schlagzug c3 fehlt");
        assertFalse(moves.stream().anyMatch(m -> m.targets(5, 3)),
                "Bauer darf gerade NICHT schlagen");
    }

    @Test
    void enPassantIsOfferedAfterEnemyDoubleStep() {
        board.setPiece(3, 4, new Pawn(PieceColor.WHITE, board, 3, 4));
        Pawn black = new Pawn(PieceColor.BLACK, board, 1, 3);
        board.setPiece(1, 3, black);
        board.makeMove(new Move(1, 3, 3, 3));
        List<Move> moves = board.legalMovesFrom(3, 4);
        assertTrue(moves.stream().anyMatch(m -> m.isEnPassant() && m.targets(2, 3)),
                "En Passant nach d6 muss angeboten werden");
    }

    @Test
    void pawnMoveOntoLastRankCarriesPromotionFlag() {
        board.setPiece(1, 7, new Pawn(PieceColor.WHITE, board, 1, 7));
        List<Move> moves = board.legalMovesFrom(1, 7);
        assertTrue(moves.stream().anyMatch(m -> m.getPromotion() != null),
                "Zug auf die Grundreihe muss Umwandlung tragen");
    }
}
