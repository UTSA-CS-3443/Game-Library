package org.example.gamez.Controllers;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.FileChooser;
import org.example.gamez.Entrypoints.GUIApplication;
import org.example.gamez.Models.Game;
import org.example.gamez.Services.GameService;

import java.io.File;

/**
 * Controller for the Add/Update Game screen (edit.fxml).
 * The same screen is used for both actions: with no game set it adds a new game,
 * and after {@link #setGame(Game)} it edits that game instead.
 * All saving and validation is done by {@link GameService}; this class only
 * moves data between the form fields and the service.
 */
public class EditController {

    // Form widgets injected from edit.fxml
    @FXML private Label titleLabel;
    @FXML private Label subtitleLabel;
    @FXML private TextField titleField;
    @FXML private TextField descriptionField;
    @FXML private TextField authorField;
    @FXML private Label errorLabel;
    @FXML private Button submitButton;
    @FXML private TextField selectedLocation;
    @FXML private TextField selectedImage;



    /** Shared service created at startup by GUIApplication. */
    private final GameService service = GUIApplication.getService();

    /** The game being edited, or null when adding a new game. */
    private Game game;

    /**
     * Chooses the screen's mode. Passing null keeps the "Add Game" form empty;
     * passing a game switches the labels to "Update Game" and fills the
     * fields with that game's current values.
     *
     * @param game the game to edit, or null to add a new one
     */
    public void setGame(Game game) {
        this.game = game;
        if (game == null) {
            return;
        }
        titleLabel.setText("Update Game");
        subtitleLabel.setText("Edit the selected game's information.");
        submitButton.setText("Update Game");
        titleField.setText(game.getTitle());
        descriptionField.setText(game.getDescription());
        authorField.setText(game.getAuthor());
        selectedLocation.setText(game.getLocation());
        selectedImage.setText(game.getImagePath());
    }

    /**
     * Handles the Create/Update button. Builds a Game from the form fields and
     * asks the service to add or update it. If the service rejects the input
     * (for example, a blank title or location), its message is shown under the
     * form and the user stays on this screen. On success, returns to the
     * library with the saved game selected.
     */
    @FXML
    private void onSubmit() {
        Game form = new Game(titleField.getText(), descriptionField.getText(), authorField.getText(),
                selectedLocation.getText(), selectedImage.getText());

        try {
            if (game == null) {
                // Add mode: the service returns the game with its new database id
                form = service.addGame(form);
            } else {
                // Update mode: keep the original id so the right row is updated
                form.setId(game.getId());
                service.updateGame(form);
            }
        } catch (RuntimeException e) {
            errorLabel.setText(e.getMessage());
            errorLabel.setManaged(true);
            errorLabel.setVisible(true);
            return;
        }
        backToLibrary(form.getId());
    }

    /**
     * Handles the Back button: discards the form and returns to the library,
     * re-selecting the game that was being edited (if any).
     */
    @FXML
    private void onBack() {
        backToLibrary(game == null ? 0 : game.getId());
    }

    /** Opens a file picker for the game's executable, starting in data/games. */
    @FXML
    private void onBrowseLocation() {
        browse(selectedLocation, "Select a game executable", "data/games",
                new FileChooser.ExtensionFilter("Windows executables", "*.exe"));
    }

    /** Opens a file picker for the cover image, starting in data/images. */
    @FXML
    private void onBrowseImage() {
        browse(selectedImage, "Select a cover image", "data/images",
                new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg", "*.gif", "*.bmp"));
    }

    /**
     * Shows a file chooser and writes the chosen file's absolute path into a text field.
     * The chooser opens in the folder of the path already in the field if that
     * folder exists; otherwise it opens in the given default folder.
     *
     * @param pathLabel     the text field to read the current path from and write the result to
     * @param title         the dialog's title
     * @param defaultFolder folder to start in, relative to the project root
     * @param filter        which file types the dialog shows
     */
    private void browse(TextField pathLabel, String title, String defaultFolder,
                        FileChooser.ExtensionFilter filter) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle(title);
        chooser.getExtensionFilters().add(filter);

        File directory = new File(defaultFolder).getAbsoluteFile();
        String currentPath = pathLabel.getText();

        // Prefer the folder of the file that is already selected
        if (currentPath != null && !currentPath.isBlank()) {
            File parent = new File(currentPath.trim()).getAbsoluteFile().getParentFile();
            if (parent != null && parent.isDirectory()) {
                directory = parent;
            }
        }

        if (directory.isDirectory()) {
            chooser.setInitialDirectory(directory);
        }

        // chosen is null if the user cancelled the dialog
        File chosen = chooser.showOpenDialog(GUIApplication.getStage());
        if (chosen != null) {
            pathLabel.setText(chosen.getAbsolutePath());
        }
    }

    /**
     * Switches back to the library screen and selects a game there.
     *
     * @param gameId the game to select, or 0 to select nothing
     */
    private void backToLibrary(int gameId) {
        HomeController home = GUIApplication.navigate("home.fxml");
        home.select(gameId);
    }
}
