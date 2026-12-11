package fr.seb.chess.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.List;

import org.junit.jupiter.api.Test;

class GameTest {
    
    private final Game game = new Game();

    private static Move move(String from, String to) {
        return new Move(Position.of(from), Position.of(to));
    }

    @Test
    void whiteMovesFirst() {
        assertEquals(Color.WHITE, new Game().currentTurn());
    }

    @Test
    void turnPassesToBlackAfterWhiteMove() {
        game.play(move("e2", "e4"));
        assertEquals(Color.BLACK, game.currentTurn());
    }

    @Test
    void blackCannotMoveFirst() {
        assertThrows(IllegalMoveException.class, () -> game.play(move("e7", "e5")));
    }

    @Test
    void impossibleMoveThrowsAnException() {
        assertThrows(IllegalMoveException.class, () -> game.play(move("e2", "e5")));
        
    }

    @Test
    void moveFromAnEmptyPositionThrowsAnException() {
        assertThrows(IllegalMoveException.class, () -> game.play(move("e4", "e5")));
        
    }

    @Test
    void pawnIsMovedOnTheBoard() {
        game.play(move("e2", "e4"));

        assertEquals(new Pawn(Color.WHITE), game.board().pieceAt(Position.of("e4")).orElseThrow());
        assertEquals(true, game.board().pieceAt(Position.of("e2")).isEmpty());
    }

    @Test
    void captureRemovesThePiece() {
        game.play(move("e2", "e4"));
        game.play(move("d7", "d5"));
        game.play(move("e4", "d5"));

        assertEquals(new Pawn(Color.WHITE), game.board().pieceAt(Position.of("d5")).orElseThrow());
        assertEquals(31, game.board().pieceCount());
    }

    @Test
    void historyRecordsPlayedMoves() {
        game.play(move("e2", "e4"));
        game.play(move("e7", "e5"));

        assertEquals(2, game.history().size());
        assertEquals(List.of(move("e2", "e4"), move("e7", "e5")), game.history());
    }
}
