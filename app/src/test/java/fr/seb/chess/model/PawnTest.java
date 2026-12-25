package fr.seb.chess.model;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PawnTest {

    private static Move move(String from, String to) {
        return new Move(Position.of(from), Position.of(to));
    }

    // --- Avance et double pas ---

    @Test
    void whitePawnOnE2HasTwoMovesOnInitialBoard() {
        List<Move> moves = new Pawn(Color.WHITE).pseudoLegalMoves(Board.initial(), Position.of("e2"));
        assertEquals(Set.of(move("e2", "e3"), move("e2", "e4")), Set.copyOf(moves));
    }

    @Test
    void blackPawnOnE7MovesDownwardOnInitialBoard() {
        List<Move> moves = new Pawn(Color.BLACK).pseudoLegalMoves(Board.initial(), Position.of("e7"));
        assertEquals(Set.of(move("e7", "e6"), move("e7", "e5")), Set.copyOf(moves));
    }

    @Test
    void whitePawnOutsideStartRankCannotDoubleStep() {
        List<Move> moves = new Pawn(Color.WHITE).pseudoLegalMoves(new Board(), Position.of("e3"));
        assertEquals(List.of(move("e3", "e4")), moves);
    }

    @Test
    void whitePawnIsBlockedByPieceInFront() {
        Board board = new Board();
        board.place(new Knight(Color.BLACK), Position.of("e3"));
        List<Move> moves = new Pawn(Color.WHITE).pseudoLegalMoves(board, Position.of("e2"));
        assertTrue(moves.isEmpty());
    }

    @Test
    void whitePawnCannotDoubleStepIfSecondSquareIsOccupied() {
        Board board = new Board();
        board.place(new Knight(Color.BLACK), Position.of("e4"));
        List<Move> moves = new Pawn(Color.WHITE).pseudoLegalMoves(board, Position.of("e2"));
        assertEquals(List.of(move("e2", "e3")), moves);
    }

    // --- Captures ---

    @Test
    void whitePawnCapturesDiagonally() {
        Board board = new Board();
        board.place(new Pawn(Color.BLACK), Position.of("d5"));
        board.place(new Pawn(Color.BLACK), Position.of("f5"));
        List<Move> moves = new Pawn(Color.WHITE).pseudoLegalMoves(board, Position.of("e4"));
        assertEquals(Set.of(move("e4", "e5"), move("e4", "d5"), move("e4", "f5")), Set.copyOf(moves));
    }

    @Test
    void whitePawnCannotCaptureForward() {
        Board board = new Board();
        board.place(new Pawn(Color.BLACK), Position.of("e5"));
        List<Move> moves = new Pawn(Color.WHITE).pseudoLegalMoves(board, Position.of("e4"));
        assertTrue(moves.isEmpty());
    }

    @Test
    void whitePawnCannotCaptureSameColorPiece() {
        Board board = new Board();
        board.place(new Pawn(Color.WHITE), Position.of("d5"));
        List<Move> moves = new Pawn(Color.WHITE).pseudoLegalMoves(board, Position.of("e4"));
        assertFalse(moves.contains(move("e4", "d5")));
    }

    @Test
    void blackPawnCapturesDiagonallyDownward() {
        Board board = new Board();
        board.place(new Pawn(Color.WHITE), Position.of("d4"));
        List<Move> moves = new Pawn(Color.BLACK).pseudoLegalMoves(board, Position.of("e5"));
        assertTrue(moves.contains(move("e5", "d4")));
    }

    // --- Cas limite ---

    @Test
    void pawnOnEdgeFileHasOnlyOneCaptureDirection() {
        Board board = new Board();
        board.place(new Pawn(Color.BLACK), Position.of("b5"));
        List<Move> moves = new Pawn(Color.WHITE).pseudoLegalMoves(board, Position.of("a4"));
        assertEquals(Set.of(move("a4", "a5"), move("a4", "b5")), Set.copyOf(moves));
    }

    // --- Promotion ---

    @Test
    void whitePawnReachingLastRankHasFourPromotions() {
        List<Move> moves = new Pawn(Color.WHITE).pseudoLegalMoves(new Board(), Position.of("e7"));
        assertEquals(Set.of(
                Move.of("e7e8q"), Move.of("e7e8r"), Move.of("e7e8b"), Move.of("e7e8n")
        ), Set.copyOf(moves));
    }

    @Test
    void captureOnLastRankAlsoPromotes() {
        Board board = new Board();
        board.place(new Rook(Color.BLACK), Position.of("d8"));
        List<Move> moves = new Pawn(Color.WHITE).pseudoLegalMoves(board, Position.of("e7"));

        assertEquals(8, moves.size());
        assertTrue(moves.contains(Move.of("e7d8q")));
    }

    @Test
    void blackPawnPromotesOnFirstRank() {
        List<Move> moves = new Pawn(Color.BLACK).pseudoLegalMoves(new Board(), Position.of("d2"));
        assertTrue(moves.contains(Move.of("d2d1q")));
        assertFalse(moves.contains(Move.of("d2d1")));
    }
}