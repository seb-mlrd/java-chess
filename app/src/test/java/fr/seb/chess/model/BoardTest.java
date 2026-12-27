package fr.seb.chess.model;

import org.junit.jupiter.api.Test;

import fr.seb.chess.ui.ConsoleRenderer;

import static  org.junit.jupiter.api.Assertions.*;

class BoardTest {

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

    @Test
    void noKingIsInCheckAtStart() {
        assertFalse(board.isInCheck(Color.WHITE));
        assertFalse(board.isInCheck(Color.BLACK));
    }

    @Test
    void whiteKingIsInCheckByRookOnSameFile() {
        Board testBoard = new Board();
        testBoard.place(new King(Color.WHITE), Position.of("e1"));
        testBoard.place(new Rook(Color.BLACK), Position.of("e8"));

        assertTrue(testBoard.isInCheck(Color.WHITE));
    }

    @Test
    void pieceInBetweenBlocksTheCheck() {
        Board testBoard = new Board();
        testBoard.place(new King(Color.WHITE), Position.of("e1"));
        testBoard.place(new Pawn(Color.WHITE), Position.of("e2"));
        testBoard.place(new Rook(Color.BLACK), Position.of("e8"));

        assertFalse(testBoard.isInCheck(Color.WHITE));
    }

    @Test
    void whiteKingIsInCheckByKnight() {
        Board testBoard = new Board();
        testBoard.place(new King(Color.WHITE), Position.of("e1"));
        testBoard.place(new Knight(Color.BLACK), Position.of("f3"));

        assertTrue(testBoard.isInCheck(Color.WHITE));
    }

    @Test
    void whiteKingIsInCheckByBlackPawnDiagonally() {
        Board testBoard = new Board();
        testBoard.place(new King(Color.WHITE), Position.of("e1"));
        testBoard.place(new Pawn(Color.BLACK), Position.of("d2"));

        assertTrue(testBoard.isInCheck(Color.WHITE));
    }

    @Test
    void pawnDirectlyInFrontDoesNotGiveCheck() {
        Board testBoard = new Board();
        testBoard.place(new King(Color.WHITE), Position.of("e1"));
        testBoard.place(new Pawn(Color.BLACK), Position.of("e2"));

        assertFalse(testBoard.isInCheck(Color.WHITE));
    }

    @Test
    void blackKingIsInCheckByBishop() {
        Board testBoard = new Board();
        testBoard.place(new King(Color.BLACK), Position.of("e8"));
        testBoard.place(new Bishop(Color.WHITE), Position.of("b5"));

        assertTrue(testBoard.isInCheck(Color.BLACK));
    }

    @Test
    void kingPositionThrowsWhenNoKingOnBoard() {
        assertThrows(IllegalStateException.class, () -> new Board().kingPosition(Color.WHITE));
    }

    @Test
    void copyIsIndependentFromOriginal() {
        Board copy = board.copy();
        copy.move(Move.of("e2e4"));

        assertTrue(board.pieceAt(Position.of("e2")).isPresent());
        assertTrue(board.pieceAt(Position.of("e4")).isEmpty());
    }

    @Test
    void promotionReplacesThePawn() {
        Board testBoard = new Board();
        testBoard.place(new Pawn(Color.WHITE), Position.of("e7"));
        testBoard.move(Move.of("e7e8q"));

        assertEquals(new Queen(Color.WHITE), testBoard.pieceAt(Position.of("e8")).orElseThrow());
        assertTrue(testBoard.pieceAt(Position.of("e7")).isEmpty());
    }

    @Test
    void pawnAttacksEmptyDiagonalSquares() {
        Board testBoard = new Board();
        testBoard.place(new Pawn(Color.BLACK), Position.of("e3"));

        assertTrue(testBoard.isAttacked(Position.of("d2"), Color.BLACK));
        assertTrue(testBoard.isAttacked(Position.of("f2"), Color.BLACK));
        assertFalse(testBoard.isAttacked(Position.of("e2"), Color.BLACK));
    }

    @Test
    void castlingMoveAlsoMovesTheRook() {
        Board testBoard = new Board();
        testBoard.place(new King(Color.WHITE), Position.of("e1"));
        testBoard.place(new Rook(Color.WHITE), Position.of("h1"));
        testBoard.move(Move.of("e1g1"));

        assertEquals(new King(Color.WHITE), testBoard.pieceAt(Position.of("g1")).orElseThrow());
        assertEquals(new Rook(Color.WHITE), testBoard.pieceAt(Position.of("f1")).orElseThrow());
        assertTrue(testBoard.pieceAt(Position.of("h1")).isEmpty());
    }

    @Test
    void enPassantRemovesTheCapturedPawn() {
        Board testBoard = new Board();
        testBoard.place(new Pawn(Color.WHITE), Position.of("e5"));
        testBoard.place(new Pawn(Color.BLACK), Position.of("d5"));
        testBoard.move(Move.of("e5d6"));

        assertEquals(new Pawn(Color.WHITE), testBoard.pieceAt(Position.of("d6")).orElseThrow());
        assertTrue(testBoard.pieceAt(Position.of("d5")).isEmpty());
        assertTrue(testBoard.pieceAt(Position.of("e5")).isEmpty());
    }

    // --- Matériel insuffisant ---

    @Test
    void kingVersusKingIsInsufficient() {
        Board testBoard = new Board();
        testBoard.place(new King(Color.WHITE), Position.of("e1"));
        testBoard.place(new King(Color.BLACK), Position.of("e8"));

        assertTrue(testBoard.hasInsufficientMaterial());
    }

    @Test
    void kingAndBishopVersusKingIsInsufficient() {
        Board testBoard = new Board();
        testBoard.place(new King(Color.WHITE), Position.of("e1"));
        testBoard.place(new Bishop(Color.WHITE), Position.of("c1"));
        testBoard.place(new King(Color.BLACK), Position.of("e8"));

        assertTrue(testBoard.hasInsufficientMaterial());
    }

    @Test
    void kingAndKnightVersusKingIsInsufficient() {
        Board testBoard = new Board();
        testBoard.place(new King(Color.WHITE), Position.of("e1"));
        testBoard.place(new Knight(Color.WHITE), Position.of("b1"));
        testBoard.place(new King(Color.BLACK), Position.of("e8"));

        assertTrue(testBoard.hasInsufficientMaterial());
    }

    @Test
    void bishopsOnSameSquareColorAreInsufficient() {
        Board testBoard = new Board();
        testBoard.place(new King(Color.WHITE), Position.of("e1"));
        testBoard.place(new Bishop(Color.WHITE), Position.of("c1"));
        testBoard.place(new Bishop(Color.BLACK), Position.of("f8"));
        testBoard.place(new King(Color.BLACK), Position.of("e8"));

        assertTrue(testBoard.hasInsufficientMaterial());
    }

    @Test
    void bishopsOnDifferentSquareColorsAreSufficient() {
        Board testBoard = new Board();
        testBoard.place(new King(Color.WHITE), Position.of("e1"));
        testBoard.place(new Bishop(Color.WHITE), Position.of("c1"));
        testBoard.place(new Bishop(Color.BLACK), Position.of("c8"));
        testBoard.place(new King(Color.BLACK), Position.of("e8"));

        assertFalse(testBoard.hasInsufficientMaterial());
    }

    @Test
    void kingAndTwoKnightsVersusKingIsSufficient() {
        Board testBoard = new Board();
        testBoard.place(new King(Color.WHITE), Position.of("e1"));
        testBoard.place(new Knight(Color.WHITE), Position.of("b1"));
        testBoard.place(new Knight(Color.WHITE), Position.of("g1"));
        testBoard.place(new King(Color.BLACK), Position.of("e8"));

        assertFalse(testBoard.hasInsufficientMaterial());
    }

    @Test
    void kingAndPawnVersusKingIsSufficient() {
        Board testBoard = new Board();
        testBoard.place(new King(Color.WHITE), Position.of("e1"));
        testBoard.place(new Pawn(Color.WHITE), Position.of("e2"));
        testBoard.place(new King(Color.BLACK), Position.of("e8"));

        assertFalse(testBoard.hasInsufficientMaterial());
    }

    @Test
    void initialBoardHasSufficientMaterial() {
        assertFalse(board.hasInsufficientMaterial());
    }
}
