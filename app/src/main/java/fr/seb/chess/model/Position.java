package fr.seb.chess.model;

public record Position(int file, int rank) {
    
    // constructeur "compact" : sert à valider les données
    public Position {
        if (file < 0 || file > 7 || rank < 0 || rank > 7) {
            throw new IllegalArgumentException("Position hors plateau : " + file + ", " + rank);
        }
    }

    @Override
    public String toString() {
        return "" + (char) ('a' + file) + (rank + 1);
    }

    public static Position of(String notation) {
        if (notation == null || notation.length() != 2) {
            throw new IllegalArgumentException("Notation invalide : " + notation);
        }

        char fileChar = notation.charAt(0);
        char rankChar = notation.charAt(1);

        return new Position(fileChar - 'a', rankChar - '1');
    }
}
