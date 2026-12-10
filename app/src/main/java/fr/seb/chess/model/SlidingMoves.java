package fr.seb.chess.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class SlidingMoves {
    private SlidingMoves() {
        // classe utilitaire : on ne l'instancie pas
    }

    static List<Move> along(Board board, Position from, Color color, int[][] directions) {
        List<Move> moves = new ArrayList<>();

        for (int[] dir : directions) {
            Position current = from;
            while (true) {
                Optional<Position> next = current.offset(dir[0], dir[1]);
                if (next.isEmpty()) {
                    break;
                }
                current = next.get();

                Optional<Piece> pieceAtPosition = board.pieceAt(current);
                if (pieceAtPosition.isEmpty()) {
                    moves.add(new Move(from, current));
                } else if (pieceAtPosition.get().color() != color) {
                    moves.add(new Move(from, current));
                    break;
                } else {
                    break;
                }
            }
        }

        return moves;
    }
}
