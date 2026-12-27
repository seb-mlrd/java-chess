package fr.seb.chess.ui;

import fr.seb.chess.model.Color;
import fr.seb.chess.model.Game;
import fr.seb.chess.model.IllegalMoveException;
import fr.seb.chess.model.Move;

import java.util.Scanner;

public class ConsoleGame {

    private final Game game = new Game();
    private final ConsoleRenderer renderer = new ConsoleRenderer();
    private final Scanner scanner = new Scanner(System.in);

    public void run() {
        System.out.println("Tape un coup (ex : e2e4) ou 'quit' pour quitter.");

        while (true) {
            System.out.println();
            System.out.println(renderer.render(game.board()));
            System.out.print("Trait aux " + (game.currentTurn() == Color.WHITE ? "blancs" : "noirs") + " > ");

            if (!scanner.hasNextLine()) {
                break;
            }
            String input = scanner.nextLine().trim();

            if (input.equals("quit")) {
                break;
            }

            switch (game.status()) {
                case CHECK -> System.out.println("Échec !");
                case CHECKMATE -> {
                    System.out.println("Échec et mat ! Victoire des " + game.currentTurn().opposite());
                    return;
                }
                case STALEMATE -> {
                    System.out.println("Pat ! Partie nulle.");
                    return;
                }
                case INSUFFICIENT_MATERIAL -> {
                    System.out.println("Partie nulle : matériel insuffisant.");
                    return;
                }
                case FIFTY_MOVE_RULE -> {
                    System.out.println("Partie nulle : règle des 50 coups.");
                    return;
                }
                case THREEFOLD_REPETITION -> {
                    System.out.println("Partie nulle : triple répétition.");
                    return;
                }
                case IN_PROGRESS -> { }
            }

            try {
                game.play(Move.of(input));
            } catch (IllegalArgumentException | IllegalMoveException e) {
                System.out.println("Erreur : " + e.getMessage());
            }
        }
    }
}