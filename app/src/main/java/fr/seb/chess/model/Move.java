package fr.seb.chess.model;

public record Move(Position from, Position to, Promotion promotion) {
    
    public Move(Position from, Position to) {
        this(from, to, null);
    }

    public boolean isPromotion() {
        return promotion != null;
    }

    @Override
    public String toString() {
        String base = "" + from + to;
        return isPromotion() ? base + promotion.symbol() : base;
    }

    public static Move of(String notation) {
        if (notation == null || (notation.length() != 4 && notation.length() != 5)) {
            throw new IllegalArgumentException("Notation invalide : " + notation);
        }

        Position from = Position.of(notation.substring(0, 2));
        Position to = Position.of(notation.substring(2, 4));
        Promotion promotion = notation.length() == 5
                ? Promotion.fromSymbol(notation.charAt(4))
                : null;

        return new Move(from, to, promotion);
    }
}
