package fr.seb.chess.ui;

import fr.seb.chess.model.Bishop;
import fr.seb.chess.model.Color;
import fr.seb.chess.model.Game;
import fr.seb.chess.model.King;
import fr.seb.chess.model.Knight;
import fr.seb.chess.model.Move;
import fr.seb.chess.model.Pawn;
import fr.seb.chess.model.Piece;
import fr.seb.chess.model.Position;
import fr.seb.chess.model.Promotion;
import fr.seb.chess.model.Queen;
import fr.seb.chess.model.Rook;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ChoiceDialog;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class ChessApp extends Application {

    private static final int SQUARE_SIZE = 80;

    private Game game = new Game();
    private final GridPane grid = new GridPane();
    private final Label statusLabel = new Label();
    private Position selected;

    @Override
    public void start(Stage stage) {
        statusLabel.setStyle("-fx-font-size: 18px; -fx-padding: 10px;");

        Button newGameButton = new Button("Nouvelle partie");
        newGameButton.setStyle("-fx-font-size: 14px;");
        newGameButton.setOnAction(event -> newGame());

        HBox bottomBar = new HBox(20, statusLabel, newGameButton);
        bottomBar.setAlignment(Pos.CENTER);

        BorderPane root = new BorderPane();
        root.setCenter(grid);
        root.setBottom(bottomBar);

        refresh();

        stage.setTitle("Java Chess");
        stage.setScene(new Scene(root));
        stage.setResizable(false);
        stage.show();
    }

    private void newGame() {
        game = new Game();
        selected = null;
        refresh();
    }

    private void refresh() {
        grid.getChildren().clear();
        Set<Position> targets = targets();

        for (int rank = 7; rank >= 0; rank--) {
            for (int file = 0; file < 8; file++) {
                Position position = new Position(file, rank);
                grid.add(createSquare(position, targets), file, 7 - rank);
            }
        }
        statusLabel.setText(statusText());
    }

    private StackPane createSquare(Position position, Set<Position> targets) {
        StackPane square = new StackPane();
        square.setPrefSize(SQUARE_SIZE, SQUARE_SIZE);

        boolean light = (position.file() + position.rank()) % 2 == 1;

        String color = light ? "#f0d9b5" : "#b58863";
        if (position.equals(selected)) {
            color = "#f6f669";
        }
        if (targets.contains(position)) {
            color = "#cdd26a";
        }

        square.setStyle("-fx-background-color: " + color + ";");

        game.board().pieceAt(position).ifPresent(piece -> {
            Label label = new Label(glyph(piece));
            label.setStyle("-fx-font-size: 56px;");
            square.getChildren().add(label);
        });

        square.setOnMouseClicked(event -> onSquareClicked(position));

        return square;
    }

    private static String glyph(Piece piece) {
        boolean white = piece.color() == Color.WHITE;
        return switch (piece) {
            case King _   -> white ? "\u2654" : "\u265A";
            case Queen _  -> white ? "\u2655" : "\u265B";
            case Rook _   -> white ? "\u2656" : "\u265C";
            case Bishop _ -> white ? "\u2657" : "\u265D";
            case Knight _ -> white ? "\u2658" : "\u265E";
            case Pawn _   -> white ? "\u2659" : "\u265F\uFE0E";
        };
    }

    private String statusText() {
        String player = game.currentTurn() == Color.WHITE ? "blancs" : "noirs";
        String opponent = game.currentTurn() == Color.WHITE ? "noirs" : "blancs";
        return switch (game.status()) {
            case IN_PROGRESS -> "Trait aux " + player;
            case CHECK -> "Échec ! Trait aux " + player;
            case CHECKMATE -> "Échec et mat ! Victoire des " + opponent;
            case STALEMATE -> "Pat ! Partie nulle";
            case INSUFFICIENT_MATERIAL -> "Partie nulle : matériel insuffisant";
            case FIFTY_MOVE_RULE -> "Partie nulle : règle des 50 coups";
            case THREEFOLD_REPETITION -> "Partie nulle : triple répétition";
        };
    }

    private void onSquareClicked(Position clicked) {
        if (game.status().isOver()) {
            return;
        }

        if (selected != null) {
            Optional<Move> move = findMove(selected, clicked);
            if (move.isPresent()) {
                game.play(move.get());
                selected = null;
                refresh();
                return;
            }
        }

       boolean ownPiece = game.board().pieceAt(clicked)
            .map(piece -> piece.color() == game.currentTurn())
            .orElse(false);
        
        selected = ownPiece ? clicked : null;
        refresh();
    }

    private Optional<Move> findMove(Position from, Position to) {
        Optional<Move> found = game.legalMoves().stream()
                .filter(move -> move.from().equals(from) && move.to().equals(to))
                .findFirst();

        if (found.isPresent() && found.get().isPromotion()) {
            return Optional.of(new Move(from, to, askPromotion()));
        }

        return found;
    }

    private Set<Position> targets() {
        if (selected == null) {
            return Set.of();
        }
        return game.legalMoves().stream()
            .filter(move -> move.from().equals(selected))
            .map(Move::to)
            .collect(Collectors.toSet());
    }

    private Promotion askPromotion() {
        ChoiceDialog<Promotion> dialog = new ChoiceDialog<>(Promotion.QUEEN, Promotion.values());
        return dialog.showAndWait().orElse(Promotion.QUEEN);
    }
}