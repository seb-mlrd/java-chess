package fr.seb.chess.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class RookTest {

 private static Move move(String from, String to) {
        return new Move(Position.of(from), Position.of(to));
    }

    @Test
    void rookOnA1OnAnEmptyBoard() {
        assertEquals(14, new Rook(Color.WHITE).pseudoLegalMoves(new Board(), Position.of("a1")).size());
    }

    @Test
    void rookOnA1OnInitialBoard() {
        assertEquals(0, new Rook(Color.WHITE).pseudoLegalMoves(Board.initial(), Position.of("a1")).size());
    }

    @Test
    void rookOnA1CanCaptureBlackPawnOnA5ButStopsAfterIt() {
        Board board = new Board();
        board.place(new Pawn(Color.BLACK), Position.of("a5"));
        List<Move> moves = new Rook(Color.WHITE).pseudoLegalMoves(board, Position.of("a1"));
        assertTrue(moves.contains(move("a1", "a5")));
        assertFalse(moves.contains(move("a1", "a6")));
    }

    @Test
    void rookOnA1StopsBeforeWhitePawnOnA5() {
        Board board = new Board();
        board.place(new Pawn(Color.WHITE), Position.of("a5"));
        List<Move> moves = new Rook(Color.WHITE).pseudoLegalMoves(board, Position.of("a1"));
        assertTrue(moves.contains(move("a1", "a4")));
        assertFalse(moves.contains(move("a1", "a5")));
    }
}
