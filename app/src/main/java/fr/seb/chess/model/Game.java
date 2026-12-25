package fr.seb.chess.model;

import java.util.ArrayList;
import java.util.List;

public class Game {

    private final Board board;
    private final List<Move> history = new ArrayList<>();
    private Color currentTurn = Color.WHITE;
    
    public Game() {
        this(Board.initial());
    }

    public Game(Board board) {
        this.board = board;
    }

    public Board board() {
        return board;
    }

    public Color currentTurn() {
        return currentTurn;
    }

    public List<Move> history() {
        return  history;
    }

    public void play(Move move) {
        if (status().isOver()) {
            throw new IllegalMoveException("La partie est terminée");
        }

        Piece piece = board.pieceAt(move.from())
                .orElseThrow(() -> new IllegalMoveException("Aucune pièce en " + move.from()));

        if (piece.color() != currentTurn) {
            throw new IllegalMoveException("Ce n'est pas ton tour");
        }

        if (!piece.pseudoLegalMoves(board, move.from()).contains(move)) {
            throw new IllegalMoveException("Coup invalide : " + move);
        }

        if (leavesKingInCheck(move)) {
            throw new IllegalMoveException("Ce coup laisserait ton roi en échec");
        }

        board.move(move);
        history.add(move);
        currentTurn = currentTurn.opposite();
    }

    private boolean leavesKingInCheck(Move move) {
        Board simulation = board.copy();
        simulation.move(move);
        return simulation.isInCheck(currentTurn);
    }

    public List<Move> legalMoves() {
        List<Move> legalMoves = new ArrayList<>();

        for (Move move : board.pseudoLegalMoves(currentTurn)) {
            if (!leavesKingInCheck(move)) {
                legalMoves.add(move);
            }
        }

        return legalMoves;
    }

    public GameStatus status() {
        boolean inCheck = board.isInCheck(currentTurn);
        boolean hasMoves = !legalMoves().isEmpty();

        if (!hasMoves) {
            return inCheck ? GameStatus.CHECKMATE : GameStatus.STALEMATE;
        }
        return inCheck ? GameStatus.CHECK : GameStatus.IN_PROGRESS;
    }
}
