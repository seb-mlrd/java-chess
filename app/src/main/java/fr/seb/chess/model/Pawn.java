package fr.seb.chess.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public record Pawn(Color color) implements Piece {

    @Override
    public List<Move> pseudoLegalMoves(Board board, Position from) {
        List<Move> moves = new ArrayList<>();
        int direction = color().forward();
        int startRank = color() == Color.WHITE ? 1 : 6;
        
        // Avance d'une case (seulement si la case est vide)
        Optional<Position> oneStep = from.offset(0, direction);
        if (oneStep.isPresent() && board.pieceAt(oneStep.get()).isEmpty()) {
            
            Position firstStep = oneStep.get();
            moves.add(new Move(from, firstStep));

            Optional<Position> twoStep = firstStep.offset(0, direction);

            if (from.rank() == startRank && twoStep.isPresent() && board.pieceAt(twoStep.get()).isEmpty()) {
                moves.add(new Move(from, twoStep.get()));
            }
        }

        // Captures en diagonale (seulement s'il y a une pièce adverse)
        int[][] captureOffsets = { {1, direction}, {-1, direction} };
        for (int[] offset : captureOffsets) {
            from.offset(offset[0], offset[1]).ifPresent(to -> {
                boolean canCapture = board.pieceAt(to)
                        .map(piece -> piece.color() != color())
                        .orElse(false);
                if (canCapture) {
                    moves.add(new Move(from, to));
                }
            });
        }

        return moves;
    }
}
