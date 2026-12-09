package fr.seb.chess.model;

import org.junit.jupiter.api.Test;
import static  org.junit.jupiter.api.Assertions.*;

public class BoardTest {

    private final Board board = Board.initial();

     @Test
    void initialBoardHas32Pieces() {
        assertEquals(32, board.pieceCount());
    }

    @Test
    void whiteKingStartsOnE1() {
        assertEquals(new King(Color.WHITE), board.pieceAt(Position.of("e1")).orElseThrow());
    }

    @Test
    void blackQueenStartsOnD8() {
        assertEquals(new Queen(Color.BLACK), board.pieceAt(Position.of("d8")).orElseThrow());
    }

    @Test
    void e4IsEmptyAtStart() {
        assertTrue(board.pieceAt(Position.of("e4")).isEmpty());
    }
}
