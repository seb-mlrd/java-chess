package fr.seb.chess.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

class KingTest {

    private static Move move(String from, String to) {
        return new Move(Position.of(from), Position.of(to));
    }

    @Test
    void whiteKingOnD4HasHeightMovesOnEmptyBoard() {
        assertEquals(8, new King(Color.WHITE).pseudoLegalMoves(new Board(), Position.of("d4")).size());
    }

    @Test
    void whiteKingOnA1HasThreeMovesOnEmptyBoard() {
        assertEquals(3, new King(Color.WHITE).pseudoLegalMoves(new Board(), Position.of("a1")).size());
    }

    @Test
    void whiteKingOnE1HasZeroMoveOnInitialBoard() {
        assertEquals(0, new King(Color.WHITE).pseudoLegalMoves(Board.initial(), Position.of("e1")).size());
    }

    @Test
    void whiteKingOnD4CanCaptureBlackPawnOnE5ButCantGoOnD5BecauseOfWhitePawn() {
        Board board = new Board();
        board.place(new Pawn(Color.BLACK), Position.of("e5"));
        board.place(new Pawn(Color.WHITE), Position.of("d5"));
        List<Move> moves = new King(Color.WHITE).pseudoLegalMoves(board, Position.of("d4"));
        assertTrue(moves.contains(move("d4", "e5")));
        assertFalse(moves.contains(move("d4", "d5")));
    }
}
