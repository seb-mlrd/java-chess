package fr.seb.chess.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

class QueenTest {
    
    private static Move move(String from, String to) {
        return new Move(Position.of(from), Position.of(to));
    }

    @Test
    void whiteQueenOnD4HasTwentySevenMovesOnEmptyBoard() {
        List<Move> moves = new Queen(Color.WHITE).pseudoLegalMoves(new Board(), Position.of("d4"));
        assertEquals(27, Set.copyOf(moves).size());
        assertTrue(moves.contains(move("d4", "g1")));
    }

    @Test
    void whiteQueenOnD1OnInitialBoard() {
        assertEquals(0, new Queen(Color.WHITE).pseudoLegalMoves(Board.initial(), Position.of("d1")).size());
    }
}
