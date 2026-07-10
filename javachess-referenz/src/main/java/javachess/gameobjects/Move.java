package javachess.gameobjects;

/**
 * Ein Zug von (fromRow, fromCol) nach (toRow, toCol) inkl. Flags fuer
 * Sonderzuege. Koordinaten: row 0 = 8. Reihe (oben), col 0 = a-Linie.
 */
public final class Move {

    /** Zielfigur einer Bauernumwandlung. */
    public enum Promotion { QUEEN, ROOK, BISHOP, KNIGHT }

    private final int fromRow;
    private final int fromCol;
    private final int toRow;
    private final int toCol;
    private final boolean castling;
    private final boolean enPassant;
    private Promotion promotion; // null = keine Umwandlung

    public Move(int fromRow, int fromCol, int toRow, int toCol) {
        this(fromRow, fromCol, toRow, toCol, false, false, null);
    }

    public Move(int fromRow, int fromCol, int toRow, int toCol,
                boolean castling, boolean enPassant, Promotion promotion) {
        this.fromRow = fromRow;
        this.fromCol = fromCol;
        this.toRow = toRow;
        this.toCol = toCol;
        this.castling = castling;
        this.enPassant = enPassant;
        this.promotion = promotion;
    }

    public static Move castle(int row, int fromCol, int toCol) {
        return new Move(row, fromCol, row, toCol, true, false, null);
    }

    public static Move enPassant(int fromRow, int fromCol, int toRow, int toCol) {
        return new Move(fromRow, fromCol, toRow, toCol, false, true, null);
    }

    public static Move promote(int fromRow, int fromCol, int toRow, int toCol, Promotion target) {
        return new Move(fromRow, fromCol, toRow, toCol, false, false, target);
    }

    public int getFromRow() { return fromRow; }
    public int getFromCol() { return fromCol; }
    public int getToRow()   { return toRow; }
    public int getToCol()   { return toCol; }
    public boolean isCastling()  { return castling; }
    public boolean isEnPassant() { return enPassant; }
    public Promotion getPromotion() { return promotion; }

    /** Erlaubt dem Controller, die Wahl aus dem Umwandlungs-Dialog zu setzen. */
    public void setPromotion(Promotion promotion) {
        this.promotion = promotion;
    }

    public boolean targets(int row, int col) {
        return toRow == row && toCol == col;
    }

    @Override
    public String toString() {
        return "" + (char) ('a' + fromCol) + (8 - fromRow)
                + (char) ('a' + toCol) + (8 - toRow)
                + (promotion != null ? "=" + promotion : "");
    }
}
