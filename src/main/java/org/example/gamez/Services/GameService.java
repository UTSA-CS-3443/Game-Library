package org.example.gamez.Services;

import org.example.gamez.Models.Game;
import org.example.gamez.Repositories.GameRepository;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Business logic for games: validates input, reports games that don't exist,
 * and launches game files. Sits between GameController and GameRepository.
 */
public class GameService {

    private final GameRepository repository;

    /**
     * @param repository where games are loaded from and saved to
     */
    public GameService(GameRepository repository) {
        this.repository = repository;
    }

    /**
     * @return a list of all games
     * @throws RuntimeException if the database can't be read
     */
    public List<Game> listGames() {

        try {

            return repository.findAll();

        } catch (SQLException e) {
            throw new RuntimeException("Could not load games", e);
        }
    }

    /**
     * @param id the game's id
     * @return the game with that id
     * @throws IllegalArgumentException if not found
     */
    public Game getGame(int id) {

        try {

            Optional<Game> game = repository.findById(id);
            // Turn "no row" into an error message the user can read
            if (game.isEmpty()) {
                throw new IllegalArgumentException("Game with id " + id + " not found");
            }
            return game.get();
        } catch (SQLException e) {
            throw new RuntimeException("Could not load game " + id, e);
        }
    }

    /**
     * Validates the game and saves it as a new entry.
     *
     * @param game the game to add; its text fields are trimmed
     * @return the same game with its new id set
     * @throws IllegalArgumentException if the title or location is blank
     */
    public Game addGame(Game game) {

        // Trim fields and reject a missing title or location before touching the database
        validateGame(game);

        try {
            game.setId(repository.insert(game));
        } catch (SQLException e) {
            throw new RuntimeException("Could not insert game", e);
        }

        return game;
    }

    /**
     * Validates the game and saves changes to the existing entry with the same id.
     *
     * @param game the game with its updated fields and existing id
     * @throws IllegalArgumentException if invalid or not found
     */
    public void updateGame(Game game) {

        validateGame(game);

        try {
            // update() returns false when no row has this game's id
            if (!repository.update(game)) {
                throw new IllegalArgumentException("Game with id " + game.getId() + " not found");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not update game", e);
        }
    }

    /**
     * Removes a game from the library. The game's files on disk are not touched.
     *
     * @param id the id of the game to remove
     * @throws IllegalArgumentException if not found
     */
    public void deleteGame(int id) {

        try {
            // delete() returns false when no row has this id
            if (!repository.delete(id)) {
                throw new IllegalArgumentException("Game with id " + id + " not found");
            }
        } catch (SQLException e) {
            throw new RuntimeException("Could not delete game", e);
        }
    }

    /**
     * Starts the game's file. On macOS the file is handed to the {@code open}
     * command (which picks the app for that file type); on other systems
     * (Windows) the file itself is run as a program.
     *
     * @param id the id of the game to launch
     * @throws IllegalArgumentException if no game has that id
     * @throws IllegalStateException if the file is missing or can't be opened
     */
    public void launchGame(int id) {

        Game game = getGame(id);
        File file = new File(game.getLocation());

        try {
            boolean mac = System.getProperty("os.name").toLowerCase().contains("mac");

            ProcessBuilder pb = mac ?
                    new ProcessBuilder("open", file.getAbsolutePath()) :
                    new ProcessBuilder(file.getAbsolutePath());

            pb.start();
        } catch (IOException e) {
            throw new IllegalStateException("Could not launch game: " + e.getMessage(), e);
        }

    }

    /**
     * Trims the game's text fields and checks that the required ones are present.
     *
     * @param game the game to clean up and check
     * @throws IllegalArgumentException if the title or location is missing or blank
     */
    private void validateGame(Game game) {

        game.setTitle(trimOrNull(game.getTitle()));
        if (game.getTitle() == null || game.getTitle().isEmpty()) {
            throw new IllegalArgumentException("Title cannot null or empty");
        }
        game.setLocation(trimOrNull(game.getLocation()));
        if (game.getLocation() == null || game.getLocation().isEmpty()) {
            throw new IllegalArgumentException("Location cannot null or empty");
        }

        game.setDescription(trimOrNull(game.getDescription()));
        game.setAuthor(trimOrNull(game.getAuthor()));
        game.setImagePath(trimOrNull(game.getImagePath()));
    }

    /**
     * @return the value with surrounding spaces removed, or null if it was null
     */
    private String trimOrNull(String value) {
        return value == null ? null : value.trim();
    }
}
