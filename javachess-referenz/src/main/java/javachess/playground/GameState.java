package javachess.playground;

/** Spielzustand aus Sicht des Spielers, der am Zug ist. */
public enum GameState {
    RUNNING("Spiel laeuft"),
    CHECK("Schach!"),
    CHECKMATE("Schachmatt"),
    STALEMATE("Patt - Remis");

    private final String label;

    GameState(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public boolean isGameOver() {
        return this == CHECKMATE || this == STALEMATE;
    }
}
