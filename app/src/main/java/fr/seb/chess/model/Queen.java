package fr.seb.chess.model;

import java.util.List;

public record Queen(Color color) implements Piece {
    
    private static final int[][] DIRECTIONS = { {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, 1}, {1, -1}, {-1, -1} };

    @Override
    public List<Move> pseudoLegalMoves(Board board, Position from) {
        return SlidingMoves.along(board, from, color(), DIRECTIONS);
    }
}
