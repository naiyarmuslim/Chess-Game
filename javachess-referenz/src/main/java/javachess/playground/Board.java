package javachess.playground;

import java.util.ArrayList;
import java.util.List;

import javachess.gameobjects.Bishop;
import javachess.gameobjects.King;
import javachess.gameobjects.Knight;
import javachess.gameobjects.Move;
import javachess.gameobjects.Pawn;
import javachess.gameobjects.Piece;
import javachess.gameobjects.PieceColor;
import javachess.gameobjects.Queen;
import javachess.gameobjects.Rook;

/**
 * Das Spielfeld: 8x8-Array von Figuren-Objekten plus En-Passant-Zielfeld.
 * Fuehrt Zuege aus (inkl. Sonderzuege) und liefert die LEGALEN Zuege,
 * indem pseudo-legale Zuege der Figuren um Selbst-Schach gefiltert werden.
 */
public class Board {

    public static final int SIZE = 8;

    private final Piece[][] grid = new Piece[SIZE][SIZE];

    /** Uebersprungenes Feld nach einem Bauern-Doppelschritt, sonst -1. */
    private int enPassantRow = -1;
    private int enPassantCol = -1;

    public static boolean isInside(int row, int col) {
        return row >= 0 && row < SIZE && col >= 0 && col < SIZE;
    }

    /** Baut die klassische Startaufstellung auf. */
    public void setup() {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                grid[r][c] = null;
            }
        }
        placeBackRank(PieceColor.BLACK, 0);
        placeBackRank(PieceColor.WHITE, 7);
        for (int c = 0; c < SIZE; c++) {
            grid[1][c] = new Pawn(PieceColor.BLACK, this, 1, c);
            grid[6][c] = new Pawn(PieceColor.WHITE, this, 6, c);
        }
        enPassantRow = -1;
        enPassantCol = -1;
    }

    private void placeBackRank(PieceColor color, int row) {
        grid[row][0] = new Rook(color, this, row, 0);
        grid[row][1] = new Knight(color, this, row, 1);
        grid[row][2] = new Bishop(color, this, row, 2);
        grid[row][3] = new Queen(color, this, row, 3);
        grid[row][4] = new King(color, this, row, 4);
        grid[row][5] = new Bishop(color, this, row, 5);
        grid[row][6] = new Knight(color, this, row, 6);
        grid[row][7] = new Rook(color, this, row, 7);
    }

    public Piece getPiece(int row, int col) {
        return isInside(row, col) ? grid[row][col] : null;
    }

    /** Setzt eine Figur (v. a. fuer Tests). Position der Figur wird angepasst. */
    public void setPiece(int row, int col, Piece piece) {
        if (!isInside(row, col)) {
            return;
        }
        grid[row][col] = piece;
        if (piece != null) {
            piece.setPosition(row, col);
        }
    }

    public boolean isEmpty(int row, int col) {
        return isInside(row, col) && grid[row][col] == null;
    }

    public int getEnPassantRow() { return enPassantRow; }
    public int getEnPassantCol() { return enPassantCol; }

    /** Position des Koenigs der Farbe oder null (defensiv fuer Testbretter). */
    public King findKing(PieceColor color) {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (grid[r][c] instanceof King && grid[r][c].getColor() == color) {
                    return (King) grid[r][c];
                }
            }
        }
        return null;
    }

    /** Tiefe Kopie: jede Figur wird fuer das neue Board geklont. */
    public Board copy() {
        Board b = new Board();
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (grid[r][c] != null) {
                    b.grid[r][c] = grid[r][c].copyFor(b);
                }
            }
        }
        b.enPassantRow = enPassantRow;
        b.enPassantCol = enPassantCol;
        return b;
    }

    /**
     * Fuehrt einen (bereits validierten) Zug aus, inkl. Rochade,
     * En Passant und Umwandlung, und pflegt das En-Passant-Zielfeld.
     */
    public void makeMove(Move move) {
        Piece moving = grid[move.getFromRow()][move.getFromCol()];
        if (moving == null) {
            return;
        }
        // En Passant: der geschlagene Bauer steht NEBEN dem Zielfeld
        if (move.isEnPassant()) {
            grid[move.getFromRow()][move.getToCol()] = null;
        }
        // Rochade: den beteiligten Turm mitbewegen
        if (move.isCastling()) {
            if (move.getToCol() == 6) {
                relocate(move.getFromRow(), 7, move.getFromRow(), 5);
            } else if (move.getToCol() == 2) {
                relocate(move.getFromRow(), 0, move.getFromRow(), 3);
            }
        }
        grid[move.getFromRow()][move.getFromCol()] = null;
        if (move.getPromotion() != null) {
            grid[move.getToRow()][move.getToCol()] =
                    createPromoted(move.getPromotion(), moving.getColor(),
                            move.getToRow(), move.getToCol());
        } else {
            grid[move.getToRow()][move.getToCol()] = moving;
            moving.setPosition(move.getToRow(), move.getToCol());
            moving.markMoved();
        }
        updateEnPassantTarget(move, moving);
    }

    private void relocate(int fromRow, int fromCol, int toRow, int toCol) {
        Piece p = grid[fromRow][fromCol];
        grid[fromRow][fromCol] = null;
        grid[toRow][toCol] = p;
        if (p != null) {
            p.setPosition(toRow, toCol);
            p.markMoved();
        }
    }

    private Piece createPromoted(Move.Promotion promotion, PieceColor color, int row, int col) {
        return switch (promotion) {
            case ROOK -> new Rook(color, this, row, col);
            case BISHOP -> new Bishop(color, this, row, col);
            case KNIGHT -> new Knight(color, this, row, col);
            default -> new Queen(color, this, row, col);
        };
    }

    private void updateEnPassantTarget(Move move, Piece moving) {
        if (moving instanceof Pawn
                && Math.abs(move.getToRow() - move.getFromRow()) == 2) {
            enPassantRow = (move.getFromRow() + move.getToRow()) / 2;
            enPassantCol = move.getFromCol();
        } else {
            enPassantRow = -1;
            enPassantCol = -1;
        }
    }

    // ------------------------------------------------------------------
    // Schach-Logik und legale Zuege
    // ------------------------------------------------------------------

    /** Greift irgendeine Figur der Farbe attacker das Feld (row, col) an? */
    public boolean isSquareAttacked(int row, int col, PieceColor attacker) {
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                Piece p = grid[r][c];
                if (p != null && p.getColor() == attacker && p.attacksSquare(row, col)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Steht der Koenig der Farbe im Schach? */
    public boolean isKingInCheck(PieceColor color) {
        King king = findKing(color);
        if (king == null) {
            return false;
        }
        return isSquareAttacked(king.getRow(), king.getCol(), color.opposite());
    }

    /** Alle LEGALEN Zuege der Figur auf (row, col): Selbst-Schach ist gefiltert. */
    public List<Move> legalMovesFrom(int row, int col) {
        List<Move> result = new ArrayList<>();
        Piece piece = getPiece(row, col);
        if (piece == null) {
            return result;
        }
        for (Move move : piece.getPseudoMoves()) {
            Board simulation = copy();
            simulation.makeMove(move);
            if (!simulation.isKingInCheck(piece.getColor())) {
                result.add(move);
            }
        }
        return result;
    }

    /** Alle legalen Zuege einer Farbe (fuer KI und Matt-/Patt-Erkennung). */
    public List<Move> allLegalMoves(PieceColor color) {
        List<Move> result = new ArrayList<>();
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                Piece p = grid[r][c];
                if (p != null && p.getColor() == color) {
                    result.addAll(legalMovesFrom(r, c));
                }
            }
        }
        return result;
    }

    /** Spielzustand fuer die Seite, die als naechstes ziehen muss. */
    public GameState evaluateState(PieceColor sideToMove) {
        boolean inCheck = isKingInCheck(sideToMove);
        boolean hasMoves = !allLegalMoves(sideToMove).isEmpty();
        if (!hasMoves) {
            return inCheck ? GameState.CHECKMATE : GameState.STALEMATE;
        }
        return inCheck ? GameState.CHECK : GameState.RUNNING;
    }
}
