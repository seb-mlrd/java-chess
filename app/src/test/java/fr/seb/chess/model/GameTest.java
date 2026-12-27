package fr.seb.chess.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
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

    @Test
    void gameIsInProgressAtStart() {
        assertEquals(GameStatus.IN_PROGRESS, new Game().status());
    }

    @Test
    void foolsMateIsCheckmate() {
        Game game = new Game();
        game.play(move("f2", "f3"));
        game.play(move("e7", "e5"));
        game.play(move("g2", "g4"));
        game.play(move("d8", "h4"));

        assertEquals(GameStatus.CHECKMATE, game.status());
    }

    @Test
    void noMoveIsAllowedAfterCheckmate() {
        Game game = new Game();
        game.play(move("f2", "f3"));
        game.play(move("e7", "e5"));
        game.play(move("g2", "g4"));
        game.play(move("d8", "h4"));

        assertThrows(IllegalMoveException.class, () -> game.play(move("a2", "a3")));
    }

    @Test
    void kingAttackedWithEscapeIsCheck() {
        Board board = new Board();
        board.place(new King(Color.WHITE), Position.of("e1"));
        board.place(new Pawn(Color.WHITE), Position.of("a2"));
        board.place(new Rook(Color.BLACK), Position.of("e8"));
        board.place(new King(Color.BLACK), Position.of("h8"));

        assertEquals(GameStatus.CHECK, new Game(board).status());
    }

    @Test
    void kingWithNoMoveAndNotInCheckIsStalemate() {
        Board board = new Board();
        board.place(new King(Color.WHITE), Position.of("h1"));
        board.place(new Queen(Color.BLACK), Position.of("g3"));
        board.place(new King(Color.BLACK), Position.of("f2"));

        assertEquals(GameStatus.STALEMATE, new Game(board).status());
    }

    @Test
    void noMoveIsAllowedAfterStalemate() {
        Board board = new Board();
        board.place(new King(Color.WHITE), Position.of("h1"));
        board.place(new Queen(Color.BLACK), Position.of("g3"));
        board.place(new King(Color.BLACK), Position.of("f2"));
        Game game = new Game(board);

        assertThrows(IllegalMoveException.class, () -> game.play(move("h1", "g1")));
    }

    @Test
    void checkmateIsNotDeclaredWhenAPieceCanBlock() {
        Board board = new Board();
        board.place(new King(Color.WHITE), Position.of("e1"));
        board.place(new Pawn(Color.WHITE), Position.of("d2"));
        board.place(new Pawn(Color.WHITE), Position.of("f2"));
        board.place(new Knight(Color.WHITE), Position.of("c3"));
        board.place(new Rook(Color.BLACK), Position.of("e8"));
        board.place(new Rook(Color.WHITE), Position.of("d1"));
        board.place(new Rook(Color.WHITE), Position.of("f1"));
        board.place(new King(Color.BLACK), Position.of("h8"));

        assertEquals(GameStatus.CHECK, new Game(board).status());
    }

    @Test
    void promotionWithoutChoiceIsRefused() {
        Board board = new Board();
        board.place(new King(Color.WHITE), Position.of("a1"));
        board.place(new Pawn(Color.WHITE), Position.of("e7"));
        board.place(new King(Color.BLACK), Position.of("h5"));
        Game game = new Game(board);

        assertThrows(IllegalMoveException.class, () -> game.play(Move.of("e7e8")));
    }

    @Test
    void underPromotionToKnightIsAllowed() {
        Board board = new Board();
        board.place(new King(Color.WHITE), Position.of("a1"));
        board.place(new Pawn(Color.WHITE), Position.of("e7"));
        board.place(new King(Color.BLACK), Position.of("h5"));
        Game game = new Game(board);

        game.play(Move.of("e7e8n"));
        assertEquals(new Knight(Color.WHITE), game.board().pieceAt(Position.of("e8")).orElseThrow());
    }

    // --- Roque ---

    private static Board castlingBoard() {
        Board board = new Board();
        board.place(new King(Color.WHITE), Position.of("e1"));
        board.place(new Rook(Color.WHITE), Position.of("a1"));
        board.place(new Rook(Color.WHITE), Position.of("h1"));
        board.place(new King(Color.BLACK), Position.of("e8"));
        return board;
    }

    @Test
    void bothCastlingsAreLegalWhenConditionsAreMet() {
        List<Move> moves = new Game(castlingBoard()).legalMoves();
        assertTrue(moves.contains(Move.of("e1g1")));
        assertTrue(moves.contains(Move.of("e1c1")));
    }

    @Test
    void kingsideCastlingMovesKingAndRook() {
        Game game = new Game(castlingBoard());
        game.play(Move.of("e1g1"));

        assertEquals(new King(Color.WHITE), game.board().pieceAt(Position.of("g1")).orElseThrow());
        assertEquals(new Rook(Color.WHITE), game.board().pieceAt(Position.of("f1")).orElseThrow());
        assertTrue(game.board().pieceAt(Position.of("e1")).isEmpty());
        assertTrue(game.board().pieceAt(Position.of("h1")).isEmpty());
    }

    @Test
    void queensideCastlingMovesKingAndRook() {
        Game game = new Game(castlingBoard());
        game.play(Move.of("e1c1"));

        assertEquals(new King(Color.WHITE), game.board().pieceAt(Position.of("c1")).orElseThrow());
        assertEquals(new Rook(Color.WHITE), game.board().pieceAt(Position.of("d1")).orElseThrow());
        assertTrue(game.board().pieceAt(Position.of("a1")).isEmpty());
    }

    @Test
    void cannotCastleWithPieceInBetween() {
        Board board = castlingBoard();
        board.place(new Knight(Color.WHITE), Position.of("g1"));
        List<Move> moves = new Game(board).legalMoves();

        assertFalse(moves.contains(Move.of("e1g1")));
        assertTrue(moves.contains(Move.of("e1c1")));
    }

    @Test
    void cannotCastleOutOfCheck() {
        Board board = castlingBoard();
        board.place(new Rook(Color.BLACK), Position.of("e5"));
        List<Move> moves = new Game(board).legalMoves();

        assertFalse(moves.contains(Move.of("e1g1")));
        assertFalse(moves.contains(Move.of("e1c1")));
    }

    @Test
    void cannotCastleThroughAttackedSquare() {
        Board board = castlingBoard();
        board.place(new Rook(Color.BLACK), Position.of("f8"));
        List<Move> moves = new Game(board).legalMoves();

        assertFalse(moves.contains(Move.of("e1g1")));
        assertTrue(moves.contains(Move.of("e1c1")));
    }

    @Test
    void cannotCastleIntoAttackedSquare() {
        Board board = castlingBoard();
        board.place(new Rook(Color.BLACK), Position.of("g8"));

        assertFalse(new Game(board).legalMoves().contains(Move.of("e1g1")));
    }

    @Test
    void queensideCastlingIsAllowedWhenOnlyB1IsAttacked() {
        Board board = castlingBoard();
        board.place(new Rook(Color.BLACK), Position.of("b8"));

        assertTrue(new Game(board).legalMoves().contains(Move.of("e1c1")));
    }

    @Test
    void cannotCastleThroughSquareAttackedByPawn() {
        Board board = castlingBoard();
        board.place(new Pawn(Color.BLACK), Position.of("g2"));

        assertFalse(new Game(board).legalMoves().contains(Move.of("e1g1")));
    }

    @Test
    void cannotCastleAfterKingHasMoved() {
        Game game = new Game(castlingBoard());
        game.play(Move.of("e1e2"));
        game.play(Move.of("e8e7"));
        game.play(Move.of("e2e1"));
        game.play(Move.of("e7e8"));

        List<Move> moves = game.legalMoves();
        assertFalse(moves.contains(Move.of("e1g1")));
        assertFalse(moves.contains(Move.of("e1c1")));
    }

    @Test
    void cannotCastleWithRookThatHasMoved() {
        Game game = new Game(castlingBoard());
        game.play(Move.of("h1h2"));
        game.play(Move.of("e8e7"));
        game.play(Move.of("h2h1"));
        game.play(Move.of("e7e8"));

        List<Move> moves = game.legalMoves();
        assertFalse(moves.contains(Move.of("e1g1")));
        assertTrue(moves.contains(Move.of("e1c1")));
    }

    @Test
    void blackCanCastleKingside() {
        Board board = castlingBoard();
        board.place(new Rook(Color.BLACK), Position.of("h8"));
        Game game = new Game(board);
        game.play(Move.of("a1a2"));
        game.play(Move.of("e8g8"));

        assertEquals(new King(Color.BLACK), game.board().pieceAt(Position.of("g8")).orElseThrow());
        assertEquals(new Rook(Color.BLACK), game.board().pieceAt(Position.of("f8")).orElseThrow());
    }

    // --- Prise en passant ---

    @Test
    void enPassantIsLegalRightAfterDoubleStep() {
        Game game = new Game();
        game.play(Move.of("e2e4"));
        game.play(Move.of("a7a6"));
        game.play(Move.of("e4e5"));
        game.play(Move.of("d7d5"));

        assertTrue(game.legalMoves().contains(Move.of("e5d6")));
    }

    @Test
    void enPassantCapturesThePawn() {
        Game game = new Game();
        game.play(Move.of("e2e4"));
        game.play(Move.of("a7a6"));
        game.play(Move.of("e4e5"));
        game.play(Move.of("d7d5"));
        game.play(Move.of("e5d6"));

        assertEquals(new Pawn(Color.WHITE), game.board().pieceAt(Position.of("d6")).orElseThrow());
        assertTrue(game.board().pieceAt(Position.of("d5")).isEmpty());
        assertEquals(31, game.board().pieceCount());
    }

    @Test
    void enPassantIsOnlyPossibleImmediately() {
        Game game = new Game();
        game.play(Move.of("e2e4"));
        game.play(Move.of("a7a6"));
        game.play(Move.of("e4e5"));
        game.play(Move.of("d7d5"));
        game.play(Move.of("h2h3"));
        game.play(Move.of("h7h6"));

        assertFalse(game.legalMoves().contains(Move.of("e5d6")));
    }

    @Test
    void noEnPassantAfterTwoSingleSteps() {
        Game game = new Game();
        game.play(Move.of("e2e4"));
        game.play(Move.of("d7d6"));
        game.play(Move.of("e4e5"));
        game.play(Move.of("d6d5"));

        assertFalse(game.legalMoves().contains(Move.of("e5d6")));
    }

    @Test
    void blackCanCaptureEnPassant() {
        Game game = new Game();
        game.play(Move.of("h2h3"));
        game.play(Move.of("e7e5"));
        game.play(Move.of("h3h4"));
        game.play(Move.of("e5e4"));
        game.play(Move.of("d2d4"));
        game.play(Move.of("e4d3"));

        assertEquals(new Pawn(Color.BLACK), game.board().pieceAt(Position.of("d3")).orElseThrow());
        assertTrue(game.board().pieceAt(Position.of("d4")).isEmpty());
    }

    @Test
    void enPassantThatExposesKingIsIllegal() {
        Board board = new Board();
        board.place(new King(Color.WHITE), Position.of("a5"));
        board.place(new Pawn(Color.WHITE), Position.of("b5"));
        board.place(new Pawn(Color.WHITE), Position.of("h2"));
        board.place(new Pawn(Color.BLACK), Position.of("c7"));
        board.place(new Rook(Color.BLACK), Position.of("h5"));
        board.place(new King(Color.BLACK), Position.of("e8"));
        Game game = new Game(board);

        game.play(Move.of("h2h3"));
        game.play(Move.of("c7c5"));

        assertFalse(game.legalMoves().contains(Move.of("b5c6")));
    }

    // --- Matériel insuffisant ---

    @Test
    void kingVersusKingIsDrawByInsufficientMaterial() {
        Board board = new Board();
        board.place(new King(Color.WHITE), Position.of("e1"));
        board.place(new King(Color.BLACK), Position.of("e8"));

        assertEquals(GameStatus.INSUFFICIENT_MATERIAL, new Game(board).status());
    }

    @Test
    void noMoveIsAllowedAfterInsufficientMaterial() {
        Board board = new Board();
        board.place(new King(Color.WHITE), Position.of("e1"));
        board.place(new King(Color.BLACK), Position.of("e8"));
        Game game = new Game(board);

        assertThrows(IllegalMoveException.class, () -> game.play(move("e1", "e2")));
    }

    // --- Règle des 50 coups ---

    @Test
    void halfmoveClockIsZeroAtStart() {
        assertEquals(0, new Game().halfmoveClock());
    }

    @Test
    void knightMoveIncrementsHalfmoveClock() {
        game.play(move("g1", "f3"));

        assertEquals(1, game.halfmoveClock());
    }

    @Test
    void pawnMoveResetsHalfmoveClock() {
        game.play(move("g1", "f3"));
        game.play(move("e7", "e5"));

        assertEquals(0, game.halfmoveClock());
    }

    @Test
    void captureByAnotherPieceResetsHalfmoveClock() {
        game.play(move("g1", "f3"));
        game.play(move("b8", "c6"));
        game.play(move("f3", "e5"));
        assertEquals(3, game.halfmoveClock());

        game.play(move("c6", "e5"));
        assertEquals(0, game.halfmoveClock());
    }

    @Test
    void hundredthQuietHalfmoveIsDrawByFiftyMoveRule() {
        Board board = new Board();
        board.place(new King(Color.WHITE), Position.of("e1"));
        board.place(new Rook(Color.WHITE), Position.of("a1"));
        board.place(new King(Color.BLACK), Position.of("e8"));
        Game game = new Game(board, 99);
        assertEquals(GameStatus.IN_PROGRESS, game.status());

        game.play(move("a1", "a2"));

        assertEquals(GameStatus.FIFTY_MOVE_RULE, game.status());
    }

    @Test
    void pawnMoveAtNinetyNineKeepsTheGameInProgress() {
        Board board = new Board();
        board.place(new King(Color.WHITE), Position.of("e1"));
        board.place(new Pawn(Color.WHITE), Position.of("e2"));
        board.place(new King(Color.BLACK), Position.of("e8"));
        Game game = new Game(board, 99);

        game.play(move("e2", "e3"));

        assertEquals(0, game.halfmoveClock());
        assertEquals(GameStatus.IN_PROGRESS, game.status());
    }

    @Test
    void checkmateTakesPriorityOverFiftyMoveRule() {
        // Le roi blanc contrôle a7, b7 et c7 ; la tour en h8 contrôle toute la rangée 8
        Board board = new Board();
        board.place(new King(Color.WHITE), Position.of("b6"));
        board.place(new Rook(Color.WHITE), Position.of("h1"));
        board.place(new King(Color.BLACK), Position.of("b8"));
        Game game = new Game(board, 99);

        game.play(move("h1", "h8"));

        assertEquals(100, game.halfmoveClock());
        assertEquals(GameStatus.CHECKMATE, game.status());
    }

    // --- Triple répétition ---

    private static void playAll(Game game, String... moves) {
        for (String move : moves) {
            game.play(Move.of(move));
        }
    }

    @Test
    void samePositionThreeTimesIsDrawByRepetition() {
        playAll(game, "g1f3", "g8f6", "f3g1", "f6g8");
        playAll(game, "g1f3", "g8f6", "f3g1", "f6g8");

        assertEquals(GameStatus.THREEFOLD_REPETITION, game.status());
    }

    @Test
    void samePositionTwiceIsStillInProgress() {
        playAll(game, "g1f3", "g8f6", "f3g1", "f6g8");

        assertEquals(GameStatus.IN_PROGRESS, game.status());
    }

    @Test
    void lostCastlingRightsMakePositionsDifferent() {
        Game game = new Game(castlingBoard());
        playAll(game, "e1e2", "e8e7", "e2e1", "e7e8");
        playAll(game, "e1e2", "e8e7", "e2e1", "e7e8");

        // Mêmes pièces qu'au départ pour la 3e fois, mais le départ avait les droits au roque
        assertEquals(GameStatus.IN_PROGRESS, game.status());

        // Dès le 1er coup de la 3e séquence, la position « roi en e2 » apparaît pour la 3e fois
        game.play(Move.of("e1e2"));
        assertEquals(GameStatus.THREEFOLD_REPETITION, game.status());
    }

    @Test
    void lostEnPassantMakesPositionsDifferent() {
        // Après d7d5, la prise e5d6 est possible ; elle ne l'est plus aux passages suivants
        playAll(game, "e2e4", "a7a6", "e4e5", "d7d5");
        playAll(game, "g1f3", "b8c6", "f3g1", "c6b8");
        playAll(game, "g1f3", "b8c6", "f3g1", "c6b8");

        assertEquals(GameStatus.IN_PROGRESS, game.status());
    }

    @Test
    void noMoveIsAllowedAfterThreefoldRepetition() {
        playAll(game, "g1f3", "g8f6", "f3g1", "f6g8");
        playAll(game, "g1f3", "g8f6", "f3g1", "f6g8");

        assertThrows(IllegalMoveException.class, () -> game.play(Move.of("e2e4")));
    }
}
