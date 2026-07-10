package javachess.rendering;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.JPanel;

import javachess.controller.GameController;
import javachess.gameobjects.Move;
import javachess.gameobjects.Piece;
import javachess.playground.Board;

/**
 * Zeichnet Brett + Figuren (Unicode, keine Bilddateien noetig) und leitet
 * Mausklicks als Brettkoordinaten an den GameController weiter. (Mitglied 5 + Basis)
 */
public class ChessPanel extends JPanel {

    private static final long serialVersionUID = 1L;

    public static final int SQUARE_SIZE = 80;

    private static final Color LIGHT_SQUARE = new Color(240, 217, 181);
    private static final Color DARK_SQUARE = new Color(181, 136, 99);
    private static final Color SELECTION_COLOR = new Color(106, 168, 79, 200);
    private static final Color TARGET_COLOR = new Color(80, 120, 200, 120);
    private static final Color LAST_MOVE_COLOR = new Color(246, 246, 105, 130);

    private final GameController controller;
    private final Font pieceFont = new Font("SansSerif", Font.PLAIN, (int) (SQUARE_SIZE * 0.78));
    private final Font coordFont = new Font("SansSerif", Font.BOLD, 12);

    public ChessPanel(GameController controller) {
        this.controller = controller;
        setPreferredSize(new Dimension(Board.SIZE * SQUARE_SIZE, Board.SIZE * SQUARE_SIZE));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int col = e.getX() / SQUARE_SIZE;
                int row = e.getY() / SQUARE_SIZE;
                if (Board.isInside(row, col)) {
                    controller.onSquareClicked(row, col);
                }
            }
        });
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        drawSquares(g2);
        drawHighlights(g2);
        drawCoordinates(g2);
        drawPieces(g2);
    }

    private void drawSquares(Graphics2D g2) {
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                g2.setColor((r + c) % 2 == 0 ? LIGHT_SQUARE : DARK_SQUARE);
                g2.fillRect(c * SQUARE_SIZE, r * SQUARE_SIZE, SQUARE_SIZE, SQUARE_SIZE);
            }
        }
    }

    private void drawHighlights(Graphics2D g2) {
        Move lastMove = controller.getLastMove();
        if (lastMove != null) {
            g2.setColor(LAST_MOVE_COLOR);
            g2.fillRect(lastMove.getFromCol() * SQUARE_SIZE, lastMove.getFromRow() * SQUARE_SIZE,
                    SQUARE_SIZE, SQUARE_SIZE);
            g2.fillRect(lastMove.getToCol() * SQUARE_SIZE, lastMove.getToRow() * SQUARE_SIZE,
                    SQUARE_SIZE, SQUARE_SIZE);
        }
        if (controller.getSelectedRow() >= 0) {
            g2.setColor(SELECTION_COLOR);
            g2.setStroke(new BasicStroke(4f));
            g2.drawRect(controller.getSelectedCol() * SQUARE_SIZE + 2,
                    controller.getSelectedRow() * SQUARE_SIZE + 2,
                    SQUARE_SIZE - 4, SQUARE_SIZE - 4);
        }
        g2.setColor(TARGET_COLOR);
        List<Move> targets = controller.getSelectedMoves();
        for (Move m : targets) {
            int cx = m.getToCol() * SQUARE_SIZE + SQUARE_SIZE / 2;
            int cy = m.getToRow() * SQUARE_SIZE + SQUARE_SIZE / 2;
            g2.fillOval(cx - 12, cy - 12, 24, 24);
        }
    }

    private void drawCoordinates(Graphics2D g2) {
        g2.setFont(coordFont);
        for (int i = 0; i < Board.SIZE; i++) {
            g2.setColor(i % 2 == 0 ? DARK_SQUARE : LIGHT_SQUARE);
            g2.drawString(String.valueOf(8 - i), 4, i * SQUARE_SIZE + 14);
            g2.setColor((i + Board.SIZE - 1) % 2 == 0 ? LIGHT_SQUARE : DARK_SQUARE);
            g2.drawString(String.valueOf((char) ('a' + i)),
                    i * SQUARE_SIZE + SQUARE_SIZE - 12, Board.SIZE * SQUARE_SIZE - 6);
        }
    }

    private void drawPieces(Graphics2D g2) {
        Board board = controller.getBoard();
        g2.setFont(pieceFont);
        FontMetrics fm = g2.getFontMetrics();
        g2.setColor(Color.BLACK);
        for (int r = 0; r < Board.SIZE; r++) {
            for (int c = 0; c < Board.SIZE; c++) {
                Piece piece = board.getPiece(r, c);
                if (piece == null) {
                    continue;
                }
                String symbol = piece.getSymbol();
                int x = c * SQUARE_SIZE + (SQUARE_SIZE - fm.stringWidth(symbol)) / 2;
                int y = r * SQUARE_SIZE + (SQUARE_SIZE + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(symbol, x, y);
            }
        }
    }
}
