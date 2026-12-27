package fr.seb.chess.model;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class Board {

    private final Map<Position, Piece> pieces = new HashMap<>();

    public Board() {
    }

    private Board(Board other) {
        this.pieces.putAll(other.pieces);
    }

    public Board copy() {
        return new Board(this);
    }

    public Optional<Piece> pieceAt(Position position) {
        return Optional.ofNullable(pieces.get(position));
    }

    public void place(Piece piece, Position position) {
        pieces.put(position, piece);
    }

    public void remove(Position position) {
        pieces.remove(position);
    }

    public int pieceCount() {
        return pieces.size();
    }

    public Map<Position, Piece> snapshot() {
        return Map.copyOf(pieces);
    }

    private void placeBackRank(Color color, int rank) {
        place(new Rook(color), new Position(0, rank));
        place(new Knight(color), new Position(1, rank));
        place(new Bishop(color), new Position(2, rank));
        place(new Queen(color), new Position(3, rank));
        place(new King(color), new Position(4, rank));
        place(new Bishop(color), new Position(5, rank));
        place(new Knight(color), new Position(6, rank));
        place(new Rook(color), new Position(7, rank));
        
    }

    public static Board initial() {
        var board = new Board();

        for (int file = 0; file < 8; file++) {
            board.place(new Pawn(Color.WHITE), new Position(file, 1));
            board.place(new Pawn(Color.BLACK), new Position(file, 6));
        }

        board.placeBackRank(Color.WHITE, 0);
        board.placeBackRank(Color.BLACK, 7);

        return board;
    }

    public void move(Move move) {
        Piece piece = pieceAt(move.from()).orElseThrow();

        // Prise en passant : un pion change de colonne pour arriver sur une case vide.
        // À calculer AVANT de déplacer quoi que ce soit, tant que la case d'arrivée est encore vide.
        boolean enPassant = piece instanceof Pawn
                && move.from().file() != move.to().file()
                && pieceAt(move.to()).isEmpty();

        remove(move.from());

        Piece placed = move.isPromotion()
                ? move.promotion().create(piece.color())
                : piece;
        place(placed, move.to());

        // Prise en passant : le pion capturé est sur la colonne d'arrivée, mais sur la rangée de départ
        if (enPassant) {
            remove(new Position(move.to().file(), move.from().rank()));
        }

        // Roque : le roi bouge de deux colonnes, la tour saute par-dessus
        if (piece instanceof King && Math.abs(move.to().file() - move.from().file()) == 2) {
            int rank = move.from().rank();
            boolean kingside = move.to().file() == 6;

            Position rookFrom = new Position(kingside ? 7 : 0, rank);
            Position rookTo = new Position(kingside ? 5 : 3, rank);

            Piece rook = pieceAt(rookFrom).orElseThrow();
            remove(rookFrom);
            place(rook, rookTo);
        }
    }
    
    public boolean isAttacked(Position target, Color byColor) {
        for (Map.Entry<Position, Piece> entry : pieces.entrySet()) {
            Position position = entry.getKey();
            Piece piece = entry.getValue();

            if (piece.color() != byColor) {
                continue;
            }

            if (piece instanceof Pawn) {
                if (pawnAttacks(position, byColor, target)) {
                    return true;
                }
            } else if (piece.pseudoLegalMoves(this, position).stream()
                    .anyMatch(move -> move.to().equals(target))) {
                return true;
            }
        }
        return false;
    }
    
    private boolean pawnAttacks(Position pawn, Color color, Position target) {
        int direction = color.forward();
        return pawn.offset(-1, direction).equals(Optional.of(target))
                || pawn.offset(1, direction).equals(Optional.of(target));
    }
    public Position kingPosition(Color color) {
        for (Map.Entry<Position, Piece> entry : pieces.entrySet()) {
            if (entry.getValue() instanceof King king && king.color() == color) {
                return entry.getKey();
            }
        }
        throw new IllegalStateException("Aucun roi " + color + " sur le plateau");
    }

    public boolean isInCheck(Color color) {
        if (isAttacked(kingPosition(color), color.opposite())) {
            return true;
        }
        return false;
    }

    public List<Move> pseudoLegalMoves(Color color) {
        List<Move> moves = new ArrayList<>();
        for (Map.Entry<Position, Piece> entry : pieces.entrySet()) {
            Position position = entry.getKey();
            Piece piece = entry.getValue();

            if(piece.color() == color) {
                moves.addAll(piece.pseudoLegalMoves(this, position));
            }
        }
        return moves;
    }

    public boolean hasInsufficientMaterial() {
        List<Map.Entry<Position, Piece>> others = pieces.entrySet().stream()
                .filter(entry -> !(entry.getValue() instanceof King))
                .toList();

        // Roi contre roi
        if (others.isEmpty()) {
            return true;
        }

        // Roi et une seule pièce mineure (fou ou cavalier) contre roi
        if (others.size() == 1) {
            Piece piece = others.getFirst().getValue();
            return piece instanceof Bishop || piece instanceof Knight;
        }

        if (others.size() > 2) {
            return false;
        }

        // Roi et fou contre roi et fou, les deux fous sur des cases de même couleur
        Map.Entry<Position, Piece> first = others.getFirst();
        Map.Entry<Position, Piece> second = others.getLast();

        return first.getValue() instanceof Bishop
                && second.getValue() instanceof Bishop
                && first.getValue().color() != second.getValue().color()
                && squareColor(first.getKey()) == squareColor(second.getKey());
    }

    private static int squareColor(Position position) {
        return (position.file() + position.rank()) % 2;
    }
}
