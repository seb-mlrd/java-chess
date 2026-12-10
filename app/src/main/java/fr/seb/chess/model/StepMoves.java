package fr.seb.chess.model;

import java.util.ArrayList;
import java.util.List;

final class StepMoves {
    private StepMoves() {}

    static List<Move> to(Board board, Position from, Color color, int[][] offsets) {

        List<Move> moves = new ArrayList<>();

        for (int[] jump : offsets) {
            from.offset(jump[0], jump[1]).ifPresent(to -> {
               boolean canLand = board.pieceAt(to)
               .map(piece -> piece.color() != color)
               .orElse(true);
               if (canLand) {
                   moves.add(new Move(from, to));
                }
            });
        }
        return moves;
    }
}
