package fr.seb.chess.model;

import java.util.ArrayList;
import java.util.List;

public record Knight(Color color) implements Piece {
    
    private static final int[][] JUMPS = {
        {1, 2}, {2, 1}, {2, -1}, {1, -2},
        {-1, -2}, {-2, -1}, {-2, 1}, {-1, 2}
    };

    @Override
    public List<Move> pseudoLegalMoves(Board board, Position from) {

        List<Move> moves = new ArrayList<>();

        for (int[] jump : JUMPS) {
            from.offset(jump[0], jump[1]).ifPresent(to -> {
               boolean canLand = board.pieceAt(to)
               .map(piece -> piece.color() != color())
               .orElse(true);
               if (canLand) {
                   moves.add(new Move(from, to));
                }
            });
        }
        return moves;
    }
}
