package fr.seb.chess.ui;

import fr.seb.chess.model.Board;
import fr.seb.chess.model.Piece;
import fr.seb.chess.model.Position;

public class ConsoleRenderer {

    public String render(Board board) {
        StringBuilder sb = new StringBuilder();

        for (int rank = 7; rank >= 0; rank--) {

            sb.append(rank + 1);

            for (int file = 0; file < 8; file++) {

                char symbol = board.pieceAt(new Position(file , rank))
                       .map(Piece::symbol)
                       .orElse('.');

                sb.append(' ').append(symbol);
            }
            sb.append('\n');
        }
        sb.append("  a b c d e f g h\n");
        return sb.toString();
    }
}
