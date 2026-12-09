package fr.seb.chess.model;

import java.util.Optional;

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

    public Optional<Position> offset(int fileDelta, int rankDelta) {
        int newFile = file + fileDelta;
        int newRank = rank + rankDelta;
        if (newFile < 0 || newFile > 7 || newRank < 0 || newRank > 7) {
            return Optional.empty();
        }
        return Optional.of(new Position(newFile, newRank));
    }
}
