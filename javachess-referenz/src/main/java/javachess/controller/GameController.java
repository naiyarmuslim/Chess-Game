package javachess.controller;

import java.util.ArrayList;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

import javachess.ai.ChessAI;
import javachess.gameobjects.Move;
import javachess.gameobjects.Piece;
import javachess.gameobjects.PieceColor;
import javachess.playground.Board;
import javachess.playground.GameState;
import javachess.rendering.ChessFrame;
import javachess.rendering.ChessPanel;

/**
 * Verbindet Rendering und Spiellogik: verarbeitet Klicks, verwaltet die
 * Zugreihenfolge, den Spielmodus (PvP/PvE) und stoesst die KI an.
 * Die main-Methode startet das Spiel ("just play"). (Mitglied 6 + Basis)
 */
public class GameController {

    /** Spieler gegen Spieler oder Spieler gegen Computer (Schwarz = KI). */
    public enum GameMode { PVP, PVE }

    private static final int AI_MOVE_DELAY_MS = 350;
    private static final PieceColor AI_COLOR = PieceColor.BLACK;

    private final ChessAI ai = new ChessAI();

    private Board board = new Board();
    private PieceColor currentPlayer = PieceColor.WHITE;
    private GameState gameState = GameState.RUNNING;
    private GameMode mode = GameMode.PVE;

    private int selectedRow = -1;
    private int selectedCol = -1;
    private List<Move> selectedMoves = new ArrayList<>();
    private Move lastMove;

    private ChessPanel panel;
    private ChessFrame frame;

    public GameController() {
        board.setup();
    }

    /** Einstiegspunkt: oeffnet das Spielfenster. */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            GameController controller = new GameController();
            ChessFrame frame = new ChessFrame(controller);
            frame.setVisible(true);
        });
    }

    /** Wird vom Frame aufgerufen, sobald die View existiert. */
    public void attachView(ChessPanel panel, ChessFrame frame) {
        this.panel = panel;
        this.frame = frame;
    }

    // ------------------------------------------------------------------
    // Zugriff fuer Rendering und Menue
    // ------------------------------------------------------------------

    public Board getBoard() { return board; }
    public int getSelectedRow() { return selectedRow; }
    public int getSelectedCol() { return selectedCol; }
    public List<Move> getSelectedMoves() { return selectedMoves; }
    public Move getLastMove() { return lastMove; }
    public GameMode getMode() { return mode; }

    public void setMode(GameMode mode) {
        this.mode = mode;
        maybeTriggerAiMove();
    }

    // ------------------------------------------------------------------
    // Spielablauf
    // ------------------------------------------------------------------

    /** Setzt das Spiel komplett zurueck. */
    public void startNewGame() {
        board = new Board();
        board.setup();
        currentPlayer = PieceColor.WHITE;
        gameState = GameState.RUNNING;
        lastMove = null;
        clearSelection();
        updateStatus();
        repaint();
    }

    /** Zentrale Klick-Verarbeitung: Figur auswaehlen oder Zielfeld anklicken. */
    public void onSquareClicked(int row, int col) {
        if (gameState.isGameOver()) {
            return;
        }
        if (mode == GameMode.PVE && currentPlayer == AI_COLOR) {
            return; // waehrend die KI "denkt", keine Eingaben annehmen
        }
        // 1) Zielfeld eines legalen Zugs angeklickt?
        for (Move move : selectedMoves) {
            if (move.targets(row, col)) {
                if (move.getPromotion() != null) {
                    move.setPromotion(askPromotion());
                }
                performMove(move);
                return;
            }
        }
        // 2) Sonst: eigene Figur (neu) auswaehlen oder Auswahl aufheben
        Piece piece = board.getPiece(row, col);
        if (piece != null && piece.getColor() == currentPlayer) {
            selectedRow = row;
            selectedCol = col;
            selectedMoves = board.legalMovesFrom(row, col);
        } else {
            clearSelection();
        }
        repaint();
    }

    private void performMove(Move move) {
        board.makeMove(move);
        lastMove = move;
        currentPlayer = currentPlayer.opposite();
        clearSelection();

        gameState = board.evaluateState(currentPlayer);
        updateStatus();
        repaint();

        if (gameState.isGameOver()) {
            announceResult();
        } else {
            maybeTriggerAiMove();
        }
    }

    private void maybeTriggerAiMove() {
        if (mode != GameMode.PVE || gameState.isGameOver() || currentPlayer != AI_COLOR) {
            return;
        }
        Timer timer = new Timer(AI_MOVE_DELAY_MS, e -> {
            Move aiMove = ai.chooseMove(board, AI_COLOR);
            if (aiMove != null) {
                performMove(aiMove);
            }
        });
        timer.setRepeats(false);
        timer.start();
    }

    private Move.Promotion askPromotion() {
        Object[] options = {"Dame", "Turm", "Laeufer", "Springer"};
        int choice = JOptionPane.showOptionDialog(frame,
                "In welche Figur soll der Bauer umgewandelt werden?",
                "Bauernumwandlung",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                null, options, options[0]);
        return switch (choice) {
            case 1 -> Move.Promotion.ROOK;
            case 2 -> Move.Promotion.BISHOP;
            case 3 -> Move.Promotion.KNIGHT;
            default -> Move.Promotion.QUEEN;
        };
    }

    private void announceResult() {
        String message;
        if (gameState == GameState.CHECKMATE) {
            String winner = currentPlayer == PieceColor.WHITE ? "Schwarz" : "Weiss";
            message = "Schachmatt! " + winner + " gewinnt.";
        } else {
            message = "Patt - das Spiel endet Remis.";
        }
        JOptionPane.showMessageDialog(frame, message, "Spielende",
                JOptionPane.INFORMATION_MESSAGE);
    }

    private void clearSelection() {
        selectedRow = -1;
        selectedCol = -1;
        selectedMoves = new ArrayList<>();
    }

    /** Statustext, z. B. "Weiss am Zug" oder "Schwarz am Zug - Schach!". */
    public String describeCurrentTurn() {
        String player = currentPlayer == PieceColor.WHITE ? "Weiss" : "Schwarz";
        if (gameState == GameState.RUNNING) {
            return player + " am Zug (" + (mode == GameMode.PVE ? "PvE" : "PvP") + ")";
        }
        if (gameState == GameState.CHECK) {
            return player + " am Zug - " + gameState.getLabel();
        }
        return gameState.getLabel();
    }

    private void updateStatus() {
        if (frame != null) {
            frame.updateStatus(describeCurrentTurn());
        }
    }

    private void repaint() {
        if (panel != null) {
            panel.repaint();
        }
    }
}
