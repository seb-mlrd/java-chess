package fr.seb.chess.model;

import java.util.List;

public record Knight(Color color) implements Piece {
    
    private static final int[][] JUMPS = {
        {1, 2}, {2, 1}, {2, -1}, {1, -2},
        {-1, -2}, {-2, -1}, {-2, 1}, {-1, 2}
    };

    @Override
    public List<Move> pseudoLegalMoves(Board board, Position from) {
        return StepMoves.to(board, from, color(), JUMPS);
    }
}
