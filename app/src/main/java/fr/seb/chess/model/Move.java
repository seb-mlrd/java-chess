package fr.seb.chess.model;

public record Move(Position from, Position to) {
    
    @Override
    public String toString() {
        return "" + from + to;
    }

    public static Move of(String notation) {
        if (notation == null || notation.length() != 4) {
            throw new IllegalArgumentException("Notation invalide : " + notation);
        }
        return new Move(Position.of(notation.substring(0,2)), Position.of(notation.substring(2,4)));
    }
}
