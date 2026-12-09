package fr.seb.chess.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

public class KnightTest {
    
    private static Move move(String from, String to) {
        return new Move(Position.of(from), Position.of(to));
    }

    @Test
    void knightOnD4OnAnEmptyBoard() {
        assertEquals(8, new Knight(Color.WHITE).pseudoLegalMoves(new Board(), Position.of("d4")).size());
    }

    @Test
    void knightOnA1onlyHasTwoMoves() {
        List<Move> moves = new Knight(Color.WHITE).pseudoLegalMoves(new Board(), Position.of("a1"));
        assertEquals(2, moves.size());
        assertTrue(moves.contains(move("a1", "b3")));
        assertTrue(moves.contains(move("a1", "c2")));
    }

    @Test
    void whiteKnightOnB1OnInitialBoardHasTwoMoves() {
        List<Move> moves = new Knight(Color.WHITE).pseudoLegalMoves(Board.initial(), Position.of("b1"));
        assertEquals(2, moves.size());
        assertTrue(moves.contains(move("b1", "a3")));
        assertTrue(moves.contains(move("b1","c3")));
    }

    @Test
    void whiteKnightOnD4CanCaptureBlackPawnOnE6() {
        Board board = new Board();
        Pawn blackPawn = new Pawn(Color.BLACK);
        board.place(blackPawn, Position.of("e6"));
        List<Move> moves = new Knight(Color.WHITE).pseudoLegalMoves(board, Position.of("d4"));
        assertTrue(moves.contains(move("d4", "e6")));
    }

    @Test
    void knightCannotLandOnSameColorPiece() {
        Board board = new Board();
        board.place(new Pawn(Color.WHITE), Position.of("e6"));
        List<Move> moves = new Knight(Color.WHITE).pseudoLegalMoves(board, Position.of("d4"));
        assertFalse(moves.contains(move("d4", "e6")));
    }

}
