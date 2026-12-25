package fr.seb.chess.model;

public enum Promotion {
    QUEEN('q'),
    ROOK('r'),
    BISHOP('b'),
    KNIGHT('n');

    private final char symbol;

    Promotion(char symbol) {
        this.symbol = symbol;
    }

    public char symbol() {
        return symbol;
    }

    public Piece create(Color color) {
        return switch (this) {
            case QUEEN -> new Queen(color);
            case ROOK -> new Rook(color);
            case BISHOP -> new Bishop(color);
            case KNIGHT -> new Knight(color);
        };
    }

    public static Promotion fromSymbol(char symbol) {
        for (Promotion promotion : values()) {
            if (promotion.symbol == symbol) {
                return promotion;
            }
        }
        throw new IllegalArgumentException("Promotion invalide : " + symbol);
    }
}
