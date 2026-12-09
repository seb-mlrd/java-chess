package fr.seb.chess.model;

import org.junit.jupiter.api.Test;

import fr.seb.chess.ui.ConsoleRenderer;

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

    @Test
    void rendersInitialBoard() {
        String expected = """
            8 r n b q k b n r
            7 p p p p p p p p
            6 . . . . . . . .
            5 . . . . . . . .
            4 . . . . . . . .
            3 . . . . . . . .
            2 P P P P P P P P
            1 R N B Q K B N R
              a b c d e f g h
            """;
        assertEquals(expected, new ConsoleRenderer().render(Board.initial()));
    }
}
