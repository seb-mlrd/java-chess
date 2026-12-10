package fr.seb.chess.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class BishopTest {

    private static Move move(String from, String to) {
        return new Move(Position.of(from), Position.of(to));
    }

    @Test
    void whiteBishopOnD4OnAnEmptyBoard() {
        assertEquals(13, new Bishop(Color.WHITE).pseudoLegalMoves(new Board(), Position.of("d4")).size());
    }

    @Test
    void whiteBishopOnC1OnInitialBoard() {
        assertEquals(0, new Bishop(Color.WHITE).pseudoLegalMoves(Board.initial(), Position.of("c1")).size());
    }

    @Test
    void whiteBishopOnD4CanCaptureBlackPawnOnF6ButCantGoOnG7() {
        Board board = new Board();
        board.place(new Pawn(Color.BLACK), Position.of("f6"));
        List<Move> moves = new Bishop(Color.WHITE).pseudoLegalMoves(board, Position.of("d4"));
        assertTrue(moves.contains(move("d4", "f6")));
        assertFalse(moves.contains(move("d4", "g7")));
    }
}
