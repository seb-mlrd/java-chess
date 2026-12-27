package fr.seb.chess.model;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public class Game {

    // 50 coups = 100 demi-coups (un coup blanc + un coup noir)
    private static final int FIFTY_MOVE_LIMIT = 100;
    private static final int REPETITION_LIMIT = 3;

    private final Board board;
    private final List<Move> history = new ArrayList<>();
    private final List<PositionKey> positions = new ArrayList<>();
    private Color currentTurn = Color.WHITE;
    private int halfmoveClock = 0;
    
    public Game() {
        this(Board.initial());
    }

    public Game(Board board) {
        this(board, 0);
    }

    public Game(Board board, int halfmoveClock) {
        this.board = board;
        this.halfmoveClock = halfmoveClock;
        positions.add(currentKey());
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

    public int halfmoveClock() {
        return halfmoveClock;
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

        // Règle des 50 coups : à calculer AVANT de jouer, tant que la case d'arrivée
        // contient encore la pièce capturée (ou est encore vide).
        boolean pawnMove = piece instanceof Pawn;
        boolean capture = board.pieceAt(move.to()).isPresent();

        board.move(move);
        halfmoveClock = pawnMove || capture ? 0 : halfmoveClock + 1;
        history.add(move);
        currentTurn = currentTurn.opposite();

        // En dernier : l'empreinte dépend du plateau, de l'historique et du joueur au trait
        positions.add(currentKey());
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
        if (board.hasInsufficientMaterial()) {
            return GameStatus.INSUFFICIENT_MATERIAL;
        }
        if (halfmoveClock >= FIFTY_MOVE_LIMIT) {
            return GameStatus.FIFTY_MOVE_RULE;
        }
        if (isThreefoldRepetition()) {
            return GameStatus.THREEFOLD_REPETITION;
        }
        return inCheck ? GameStatus.CHECK : GameStatus.IN_PROGRESS;
    }

    private boolean isThreefoldRepetition() {
        PositionKey current = currentKey();
        return positions.stream().filter(current::equals).count() >= REPETITION_LIMIT;
    }

    private PositionKey currentKey() {
        // Une prise en passant qui laisserait le roi en échec n'est pas réellement possible
        Set<Move> enPassant = new HashSet<>(enPassantMoves());
        enPassant.removeIf(this::leavesKingInCheck);

        return new PositionKey(board.snapshot(), currentTurn, castlingRights(), enPassant);
    }

    // Notation FEN : majuscules pour les blancs, K = petit roque, Q = grand roque
    private Set<String> castlingRights() {
        Set<String> rights = new HashSet<>();
        if (hasCastlingRight(Color.WHITE, 7)) {
            rights.add("K");
        }
        if (hasCastlingRight(Color.WHITE, 0)) {
            rights.add("Q");
        }
        if (hasCastlingRight(Color.BLACK, 7)) {
            rights.add("k");
        }
        if (hasCastlingRight(Color.BLACK, 0)) {
            rights.add("q");
        }
        return rights;
    }

    // Le droit au roque existe si le roi et la tour sont à leur place et n'ont jamais bougé
    private boolean hasCastlingRight(Color color, int rookFile) {
        int rank = color == Color.WHITE ? 0 : 7;
        Position kingStart = new Position(4, rank);
        Position rookStart = new Position(rookFile, rank);

        if (!board.pieceAt(kingStart).equals(Optional.of(new King(color)))
                || !board.pieceAt(rookStart).equals(Optional.of(new Rook(color)))) {
            return false;
        }

        return !hasBeenTouched(kingStart) && !hasBeenTouched(rookStart);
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

        // 1. Le droit au roque n'a pas été perdu
        if (!hasCastlingRight(currentTurn, rookStart.file())) {
            return false;
        }

        // 2. Les cases entre le roi et la tour sont vides
        for (int file : filesThatMustBeEmpty) {
            if (board.pieceAt(new Position(file, rank)).isPresent()) {
                return false;
            }
        }

        // 3. Le roi n'est pas en échec et ne traverse aucune case attaquée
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
