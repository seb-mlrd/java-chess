package fr.seb.chess.model;

import java.util.List;

public sealed interface Piece permits King, Queen, Rook, Bishop, Knight, Pawn {
    Color color();

    default char symbol() {
        char letter = switch (this) {
            case King _ -> 'K';
            case Queen _ -> 'Q';
            case Rook _ -> 'R';
            case Bishop _ -> 'B';
            case Knight _ -> 'N';
            case Pawn _ -> 'P';
        };
        return color() == Color.WHITE ? letter : Character.toLowerCase(letter);
    }

    List<Move> pseudoLegalMoves(Board board, Position from);
}
