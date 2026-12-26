package fr.seb.chess.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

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

        if (!legalMoves().contains(move)) {
            boolean possible = piece.pseudoLegalMoves(board, move.from()).contains(move);
            throw new IllegalMoveException(possible
                    ? "Ce coup laisserait ton roi en échec"
                    : "Coup invalide : " + move);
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

        List<Move> candidates = new ArrayList<>(board.pseudoLegalMoves(currentTurn));
        candidates.addAll(enPassantMoves());

        for (Move move : candidates) {
            if (!leavesKingInCheck(move)) {
                legalMoves.add(move);
            }
        }

        legalMoves.addAll(castlingMoves());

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

    private List<Move> castlingMoves() {
        List<Move> moves = new ArrayList<>();
        int rank = currentTurn == Color.WHITE ? 0 : 7;
        Position kingStart = new Position(4, rank);

        // Petit roque : f et g vides, e, f et g non attaquées
        if (canCastle(kingStart, new Position(7, rank), new int[] {5, 6}, new int[] {4, 5, 6})) {
            moves.add(new Move(kingStart, new Position(6, rank)));
        }

        // Grand roque : b, c et d vides, e, d et c non attaquées
        if (canCastle(kingStart, new Position(0, rank), new int[] {1, 2, 3}, new int[] {4, 3, 2})) {
            moves.add(new Move(kingStart, new Position(2, rank)));
        }

        return moves;
    }

    private boolean canCastle(Position kingStart, Position rookStart,
                          int[] filesThatMustBeEmpty, int[] filesThatMustBeSafe) {
        int rank = kingStart.rank();

        // 1. Le roi et la tour sont à leur place
        if (!board.pieceAt(kingStart).equals(Optional.of(new King(currentTurn)))
                || !board.pieceAt(rookStart).equals(Optional.of(new Rook(currentTurn)))) {
            return false;
        }

        // 2. Ni le roi ni la tour n'ont bougé
        if (hasBeenTouched(kingStart) || hasBeenTouched(rookStart)) {
            return false;
        }

        // 3. Les cases entre le roi et la tour sont vides
        for (int file : filesThatMustBeEmpty) {
            if (board.pieceAt(new Position(file, rank)).isPresent()) {
                return false;
            }
        }

        // 4. Le roi n'est pas en échec et ne traverse aucune case attaquée
        for (int file : filesThatMustBeSafe) {
            if (board.isAttacked(new Position(file, rank), currentTurn.opposite())) {
                return false;
            }
        }

        return true;
    }

    private boolean hasBeenTouched(Position square) {
        return history.stream().anyMatch(m -> m.from().equals(square) || m.to().equals(square));
    }

    private List<Move> enPassantMoves() {
        List<Move> moves = new ArrayList<>();
        if (history.isEmpty()) {
            return moves;
        }

        Move last = history.getLast();

        // 1. Le dernier coup est un double pas de pion adverse
        boolean lastMoveWasPawnDoubleStep =
                board.pieceAt(last.to()).equals(Optional.of(new Pawn(currentTurn.opposite())))
                && last.from().file() == last.to().file()
                && Math.abs(last.to().rank() - last.from().rank()) == 2;

        if (!lastMoveWasPawnDoubleStep) {
            return moves;
        }

        // 2. La case "sautée" par le pion adverse : c'est là qu'on arrive
        Position target = new Position(last.to().file(), (last.from().rank() + last.to().rank()) / 2);

        // 3. Nos pions juste à gauche et à droite du pion adverse peuvent le prendre
        for (int side : new int[] {-1, 1}) {
            last.to().offset(side, 0).ifPresent(neighbor -> {
                if (board.pieceAt(neighbor).equals(Optional.of(new Pawn(currentTurn)))) {
                    moves.add(new Move(neighbor, target));
                }
            });
        }

        return moves;
    }
}
