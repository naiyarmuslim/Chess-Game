package javachess.rendering;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import javachess.gameobjects.Move;
import javachess.gameobjects.Piece;
import javachess.playground.Board;

/**
 * Mini-Anzeige fuer die "Zwei-Methoden-Strategie" der Tests: Jede Testklasse
 * kann in ihrer main-Methode ein beliebiges Board mit hervorgehobenen Zuegen
 * anzeigen, um die eigene Figur VISUELL zu pruefen. Wird von der CI nie
 * aufgerufen (die fuehrt nur die @Test-Methoden aus).
 */
public final class PieceDebugFrame {

    private static final int SQ = 64;

    private PieceDebugFrame() {
    }

    /** Oeffnet ein Fenster mit dem Board; die Zielfelder der Moves sind markiert. */
    public static void show(Board board, List<Move> highlights, String title) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Debug: " + title);
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.add(new JPanel() {
                private static final long serialVersionUID = 1L;
                private final Font font = new Font("SansSerif", Font.PLAIN, (int) (SQ * 0.78));
                {
                    setPreferredSize(new Dimension(Board.SIZE * SQ, Board.SIZE * SQ));
                }
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g;
                    g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                            RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                    for (int r = 0; r < Board.SIZE; r++) {
                        for (int c = 0; c < Board.SIZE; c++) {
                            g2.setColor((r + c) % 2 == 0
                                    ? new Color(240, 217, 181) : new Color(181, 136, 99));
                            g2.fillRect(c * SQ, r * SQ, SQ, SQ);
                        }
                    }
                    g2.setColor(new Color(80, 120, 200, 130));
                    for (Move m : highlights) {
                        g2.fillOval(m.getToCol() * SQ + SQ / 2 - 10,
                                m.getToRow() * SQ + SQ / 2 - 10, 20, 20);
                    }
                    g2.setFont(font);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.setColor(Color.BLACK);
                    for (int r = 0; r < Board.SIZE; r++) {
                        for (int c = 0; c < Board.SIZE; c++) {
                            Piece p = board.getPiece(r, c);
                            if (p != null) {
                                g2.drawString(p.getSymbol(),
                                        c * SQ + (SQ - fm.stringWidth(p.getSymbol())) / 2,
                                        r * SQ + (SQ + fm.getAscent() - fm.getDescent()) / 2);
                            }
                        }
                    }
                }
            });
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}
