package fr.seb.chess.model;

import java.util.Map;
import java.util.Set;

/** Empreinte d'une position : deux positions identiques au sens des règles ont des empreintes égales. */
public record PositionKey(
        Map<Position, Piece> pieces,
        Color turn,
        Set<String> castlingRights,
        Set<Move> enPassantMoves) {

    // copies immuables : l'empreinte ne peut plus changer une fois créée
    public PositionKey {
        pieces = Map.copyOf(pieces);
        castlingRights = Set.copyOf(castlingRights);
        enPassantMoves = Set.copyOf(enPassantMoves);
    }
}
