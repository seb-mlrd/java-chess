package fr.seb.chess.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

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

    @Test
    void whiteHasTwentyLegalMovesAtStart() {
        assertEquals(20, new Game().legalMoves().size());
    }

    @Test
    void pinnedPieceCannotMove() {
        Board board = new Board();
        board.place(new King(Color.WHITE), Position.of("e1"));
        board.place(new Bishop(Color.WHITE), Position.of("e2"));
        board.place(new Rook(Color.BLACK), Position.of("e8"));
        board.place(new King(Color.BLACK), Position.of("a8"));
        Game game = new Game(board);

        assertThrows(IllegalMoveException.class, () -> game.play(move("e2", "d3")));
        assertTrue(game.legalMoves().stream().noneMatch(m -> m.from().equals(Position.of("e2"))));
    }

    @Test
    void kingCannotMoveIntoCheck() {
        Board board = new Board();
        board.place(new King(Color.WHITE), Position.of("e1"));
        board.place(new Rook(Color.BLACK), Position.of("d8"));
        board.place(new King(Color.BLACK), Position.of("h8"));
        Game game = new Game(board);

        assertThrows(IllegalMoveException.class, () -> game.play(move("e1", "d1")));
    }

    @Test
    void mustRespondToCheck() {
        Board board = new Board();
        board.place(new King(Color.WHITE), Position.of("e1"));
        board.place(new Pawn(Color.WHITE), Position.of("a2"));
        board.place(new Rook(Color.BLACK), Position.of("e8"));
        board.place(new King(Color.BLACK), Position.of("h8"));
        Game game = new Game(board);

        assertThrows(IllegalMoveException.class, () -> game.play(move("a2", "a3")));
    }

    @Test
    void kingCanEscapeCheck() {
        Board board = new Board();
        board.place(new King(Color.WHITE), Position.of("e1"));
        board.place(new Rook(Color.BLACK), Position.of("e8"));
        board.place(new King(Color.BLACK), Position.of("h8"));
        Game game = new Game(board);

        game.play(move("e1", "d1"));
        assertEquals(Color.BLACK, game.currentTurn());
    }

    @Test
    void illegalMoveDoesNotChangeTheBoard() {
        Board board = new Board();
        board.place(new King(Color.WHITE), Position.of("e1"));
        board.place(new Bishop(Color.WHITE), Position.of("e2"));
        board.place(new Rook(Color.BLACK), Position.of("e8"));
        board.place(new King(Color.BLACK), Position.of("a8"));
        Game game = new Game(board);

        assertThrows(IllegalMoveException.class, () -> game.play(move("e2", "d3")));
        assertTrue(game.board().pieceAt(Position.of("e2")).isPresent());
        assertEquals(Color.WHITE, game.currentTurn());
    }
}
