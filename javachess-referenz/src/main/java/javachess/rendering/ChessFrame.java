package javachess.rendering;

import java.awt.BorderLayout;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JRadioButtonMenuItem;

import javachess.controller.GameController;
import javachess.controller.GameController.GameMode;

/**
 * Hauptfenster: ChessPanel + Menue (Neues Spiel, PvP/PvE-Umschalter)
 * + Statuszeile. (Mitglied 6 + Basis)
 */
public class ChessFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final JLabel statusLabel = new JLabel();

    public ChessFrame(GameController controller) {
        super("JavaChess - Gruppenprojekt");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        ChessPanel panel = new ChessPanel(controller);
        controller.attachView(panel, this);

        statusLabel.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        add(panel, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);
        setJMenuBar(buildMenuBar(controller));

        updateStatus(controller.describeCurrentTurn());
        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private JMenuBar buildMenuBar(GameController controller) {
        JMenuBar menuBar = new JMenuBar();
        JMenu gameMenu = new JMenu("Spiel");

        JMenuItem newGame = new JMenuItem("Neues Spiel");
        newGame.addActionListener(e -> controller.startNewGame());
        gameMenu.add(newGame);
        gameMenu.addSeparator();

        ButtonGroup modeGroup = new ButtonGroup();
        JRadioButtonMenuItem pvp = new JRadioButtonMenuItem("Spieler gegen Spieler (PvP)");
        JRadioButtonMenuItem pve = new JRadioButtonMenuItem("Spieler gegen Computer (PvE)");
        pvp.addActionListener(e -> controller.setMode(GameMode.PVP));
        pve.addActionListener(e -> controller.setMode(GameMode.PVE));
        pve.setSelected(controller.getMode() == GameMode.PVE);
        pvp.setSelected(controller.getMode() == GameMode.PVP);
        modeGroup.add(pvp);
        modeGroup.add(pve);
        gameMenu.add(pvp);
        gameMenu.add(pve);

        menuBar.add(gameMenu);
        return menuBar;
    }

    /** Aktualisiert die Statuszeile unter dem Brett. */
    public void updateStatus(String text) {
        statusLabel.setText(text);
    }
}
