package fr.seb.chess.model;

import java.util.List;

public record Bishop(Color color) implements Piece {
    
    @Override
    public List<Move> pseudoLegalMoves(Board board, Position from) {
        return List.of(); // TODO
    }
}
