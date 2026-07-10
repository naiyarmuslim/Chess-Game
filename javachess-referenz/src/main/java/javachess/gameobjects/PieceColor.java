package javachess.gameobjects;

/** Farbe einer Figur bzw. eines Spielers. (Basis-Framework) */
public enum PieceColor {
    WHITE, BLACK;

    public PieceColor opposite() {
        return this == WHITE ? BLACK : WHITE;
    }
}
