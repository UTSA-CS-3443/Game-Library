package org.example.gamez.Controllers;


import org.example.gamez.Models.Game;
import org.example.gamez.Services.GameService;


import java.util.List;
import java.util.Scanner;


/**
 * Controller for the console version of GameZ (started by {@code ./gradlew consoleApplication}).
 * Shows a numbered menu, reads the user's input and calls {@link GameService}
 * for every action. It never touches the database directly.
 * Errors from the service are caught and printed, so bad input never crashes the app.
 */
public class GameController {


    /** Business logic for games; all reads and writes go through it. */
    private final GameService gameService;

    /** Source of user input (System.in when run from the console). */
    private final Scanner scanner;


    /**
     * @param gameService the service used for every action
     * @param scanner     where user input is read from
     */
    public GameController(GameService gameService, Scanner scanner) {
        this.gameService = gameService;
        this.scanner = scanner;
    }


    /**
     * Main menu loop. Shows the menu, runs the chosen action and repeats
     * until the user picks 0 (Exit).
     */
    public void run() {
        boolean running = true;


        while (running) {
            printMenu();


            int choice = readInt("Choose an option: ");


            try {
                switch (choice) {
                    case 1 -> listGames();
                    case 2 -> viewGame();
                    case 3 -> addGame();
                    case 4 -> updateGame();
                    case 5 -> deleteGame();
                    case 6 -> launchGame();
                    case 0 -> {
                        System.out.println("Exiting...");
                        running = false;
                    }
                    default -> System.out.println("Invalid option. Please choose 0-6.");
                }
            } catch (Exception e) {
                // Show the service's message (e.g. "Game with id 9 not found") and keep running
                System.out.println("Error: " + e.getMessage());
            }
        }
    }


    /** Prints the list of menu options. */
    private void printMenu() {
        System.out.println();
        System.out.println("===== GAME LIBRARY =====");
        System.out.println("1. List games");
        System.out.println("2. View game details");
        System.out.println("3. Add game");
        System.out.println("4. Update game");
        System.out.println("5. Delete game");
        System.out.println("6. Launch game");
        System.out.println("0. Exit");
        System.out.println("========================");
    }


    /**
     * Asks for a whole number, re-prompting until the input is valid.
     *
     * @param prompt text shown before the input
     * @return the number the user typed
     */
    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();


            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }


    /**
     * Asks for text that can't be left empty, re-prompting until something is typed.
     *
     * @param prompt text shown before the input
     * @return the trimmed text
     */
    private String readRequired(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();


            if (!input.isEmpty()) {
                return input;
            }


            System.out.println("This value is required.");
        }
    }


    /**
     * Asks for a new value while showing the current one. Pressing Enter keeps
     * the current value (used when updating a game).
     *
     * @param prompt       name of the field
     * @param currentValue the value kept if nothing is typed
     * @return the new value, or currentValue if the input was empty
     */
    private String readOptional(String prompt, String currentValue) {
        System.out.print(prompt + " [" + currentValue + "]: ");
        String input = scanner.nextLine().trim();


        if (input.isEmpty()) {
            return currentValue;
        }


        return input;
    }


    /** Menu option 1: prints the id and title of every game. */
    private void listGames() {
        List<Game> games = gameService.listGames();


        if (games.isEmpty()) {
            System.out.println("No games found.");
            return;
        }


        System.out.printf("%-5s %-30s%n", "ID", "Title");
        System.out.println("-----------------------------------");


        for (Game game : games) {
            System.out.printf("%-5d %-30s%n",
                    game.getId(),
                    game.getTitle());
        }
    }


    /** Menu option 2: asks for an id and prints all of that game's details. */
    private void viewGame() {
        int id = readInt("Enter game ID: ");


        Game game = gameService.getGame(id);


        printGame(game);
    }


    /**
     * Prints every field of a game, one per line.
     *
     * @param game the game to print
     */
    private void printGame(Game game) {
        System.out.println();
        System.out.println("ID:          " + game.getId());
        System.out.println("Title:       " + game.getTitle());
        System.out.println("Description: " + game.getDescription());
        System.out.println("Author:      " + game.getAuthor());
        System.out.println("Location:    " + game.getLocation());
        System.out.println("Image Path:  " + game.getImagePath());
    }


    /** Menu option 3: asks for each field, saves the new game and prints its id. */
    private void addGame() {
        String title = readRequired("Title: ");
        String description = readRequired("Description: ");
        String author = readRequired("Author: ");
        String location = readRequired("Location: ");
        String imagePath = readRequired("Image path: ");


        Game game = new Game(
                title,
                description,
                author,
                location,
                imagePath
        );


        Game addedGame = gameService.addGame(game);


        System.out.println(
                "Game added successfully with ID " + addedGame.getId() + "."
        );
    }


    /**
     * Menu option 4: loads a game by id, asks for each field (Enter keeps the
     * current value) and saves the changes.
     */
    private void updateGame() {
        int id = readInt("Enter game ID to update: ");


        Game game = gameService.getGame(id);


        System.out.println(
                "Press Enter without typing anything to keep the current value."
        );


        game.setTitle(
                readOptional("Title", game.getTitle())
        );


        game.setDescription(
                readOptional("Description", game.getDescription())
        );


        game.setAuthor(
                readOptional("Author", game.getAuthor())
        );


        game.setLocation(
                readOptional("Location", game.getLocation())
        );


        game.setImagePath(
                readOptional("Image path", game.getImagePath())
        );


        gameService.updateGame(game);


        System.out.println("Game updated successfully.");
    }


    /** Menu option 5: deletes a game by id after the user confirms with "y". */
    private void deleteGame() {
        int id = readInt("Enter game ID to delete: ");


        Game game = gameService.getGame(id);


        System.out.println(
                "You are about to delete: " + game.getTitle()
        );


        System.out.print("Are you sure? (y/n): ");
        String confirmation = scanner.nextLine().trim();


        if (confirmation.equalsIgnoreCase("y")) {
            gameService.deleteGame(id);
            System.out.println("Game deleted successfully.");
        } else {
            System.out.println("Delete cancelled.");
        }
    }


    /** Menu option 6: launches a game's file by id. */
    private void launchGame() {
        int id = readInt("Enter game ID to launch: ");


        gameService.launchGame(id);


        System.out.println("Game launched successfully.");
    }
}

