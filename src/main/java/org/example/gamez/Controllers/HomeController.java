package org.example.gamez.Controllers;

import javafx.fxml.FXML;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.shape.Rectangle;
import org.example.gamez.Entrypoints.GUIApplication;
import org.example.gamez.Models.Game;
import org.example.gamez.Services.GameService;

import java.io.File;

/**
 * Library screen: lists games, shows the selected one, and runs
 * the play, add, update and delete actions.
 */
public class HomeController {

    private static final String DEFAULT_SUBTITLE = "Select a game, then choose an action.";

    // Widgets injected from home.fxml
    @FXML private Label subtitleLabel;
    @FXML private VBox libraryList;
    @FXML private Label cardTitleLabel;
    @FXML private StackPane imageFrame;
    @FXML private ImageView coverImage;
    @FXML private Button playButton;
    @FXML private Button exitButton;
    @FXML private Button updateButton;
    @FXML private Button deleteButton;
    @FXML private StackPane deleteOverlay;
    @FXML private Label deleteMessageLabel;

    /** Shared service created at startup by GUIApplication. */
    private final GameService service = GUIApplication.getService();

    /** Groups the library buttons so only one game is selected at a time. */
    private final ToggleGroup libraryGroup = new ToggleGroup();

    /** The game currently selected in the library, or null if none. */
    private Game selected;

    /**
     * Called by JavaFX after home.fxml is loaded. Rounds the cover image's
     * corners, reacts to library selections, fills the library list and
     * starts with no game selected.
     */
    @FXML
    private void initialize() {
        // Clip the cover image to a rounded rectangle the size of its frame
        Rectangle clip = new Rectangle(364, 218);
        clip.setArcWidth(22);
        clip.setArcHeight(22);
        coverImage.setClip(clip);

        // When a library item is clicked, show that game in the center card
        libraryGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            // Clicking the selected item again would deselect it; keep it selected instead
            if (newToggle == null) {
                if (oldToggle != null) {
                    libraryGroup.selectToggle(oldToggle);
                }
                return;
            }
            selected = (Game) newToggle.getUserData();
            showSelected();
        });

        loadLibrary();
        showEmpty();
    }

    /**
     * Selects the game with this id, if it is in the library.
     * Used when coming back from the Add/Update screen.
     *
     * @param gameId the id of the game to select
     */
    public void select(int gameId) {
        libraryGroup.getToggles().stream()
                .filter(t -> ((Game) t.getUserData()).getId() == gameId)
                .findFirst()
                .ifPresent(libraryGroup::selectToggle);
    }

    /**
     * Rebuilds the library list from the service: one toggle button per game,
     * with the Game object stored on the button for later lookup.
     */
    private void loadLibrary() {
        libraryList.getChildren().clear();
        for (Game game : service.listGames()) {
            ToggleButton item = new ToggleButton(game.getTitle());
            item.getStyleClass().setAll("library-item");
            item.setUserData(game);
            item.setToggleGroup(libraryGroup);
            libraryList.getChildren().add(item);
        }
    }

    /** Shows the "no game selected" state: hides the cover and disables the game actions. */
    private void showEmpty() {
        selected = null;
        setSubtitle(DEFAULT_SUBTITLE, false);
        cardTitleLabel.setText("Select Game");
        show(imageFrame, false);
        show(playButton, true);
        show(exitButton, false);
        playButton.setDisable(true);
        updateButton.setDisable(true);
        deleteButton.setDisable(true);
    }

    /** Shows the selected game's title and cover, and enables Play, Update and Delete. */
    private void showSelected() {
        setSubtitle(DEFAULT_SUBTITLE, false);
        cardTitleLabel.setText(selected.getTitle());

        setCover(selected.getImagePath());
        show(imageFrame, true);
        show(playButton, true);
        show(exitButton, false);

        playButton.setDisable(false);
        updateButton.setDisable(false);
        deleteButton.setDisable(false);
    }

    /**
     * Loads the cover image from disk. If there is no path or the file is
     * missing, the cover is left blank instead of showing an error.
     *
     * @param path the image file's path, or null
     */
    private void setCover(String path) {
        File file = path == null ? null : new File(path);
        if (file == null || !file.exists()) {
            coverImage.setImage(null);
            return;
        }
        Image image = new Image(file.toURI().toString());
        coverImage.setImage(image);
        coverImage.setViewport(coverViewport(image, coverImage.getFitWidth(), coverImage.getFitHeight()));
    }

    /**
     * Works out which centered part of the image to show so it fills the frame
     * without stretching (like CSS "object-fit: cover"); the edges that don't
     * fit are cropped.
     *
     * @param image  the full image
     * @param width  the frame's width
     * @param height the frame's height
     * @return the area of the image to display
     */
    private static Rectangle2D coverViewport(Image image, double width, double height) {
        double scale = Math.max(width / image.getWidth(), height / image.getHeight());
        double w = width / scale;
        double h = height / scale;
        return new Rectangle2D((image.getWidth() - w) / 2, (image.getHeight() - h) / 2, w, h);
    }

    /**
     * Sets the message under the title, styled in red when it reports an error.
     *
     * @param text  the message
     * @param error true to use the error style
     */
    private void setSubtitle(String text, boolean error) {
        subtitleLabel.setText(text);
        subtitleLabel.getStyleClass().remove("error");
        if (error) {
            subtitleLabel.getStyleClass().add("error");
        }
    }

    /**
     * Shows or hides a node. A hidden node also stops taking up space in the layout.
     *
     * @param node    the node to change
     * @param visible true to show it, false to hide it
     */
    private static void show(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }

    /** Handles Play: launches the selected game, or shows why it couldn't be launched. */
    @FXML
    private void onPlay() {
        try {
            service.launchGame(selected.getId());
            setSubtitle("Launched " + selected.getTitle() + ".", false);
        } catch (RuntimeException e) {
            setSubtitle(e.getMessage(), true);
        }
    }

    /** Handles Exit: returns the card to its normal selected-game state. */
    @FXML
    private void onExit() {
        showSelected();
    }

    /** Handles Add: opens the edit screen in "Add Game" mode. */
    @FXML
    private void onAdd() {
        EditController edit = GUIApplication.navigate("edit.fxml");
        edit.setGame(null);
    }

    /** Handles Update: opens the edit screen filled with the selected game. */
    @FXML
    private void onUpdate() {
        EditController edit = GUIApplication.navigate("edit.fxml");
        edit.setGame(selected);
    }

    /** Handles Delete: shows the confirmation dialog; nothing is deleted yet. */
    @FXML
    private void onDelete() {
        deleteMessageLabel.setText("Are you sure you want to delete " + selected.getTitle() + "?");
        setSubtitle("Confirm deletion of the selected game.", false);
        deleteOverlay.setVisible(true);
    }

    /** Handles Cancel in the confirmation dialog: closes it without deleting. */
    @FXML
    private void onCancelDelete() {
        deleteOverlay.setVisible(false);
        setSubtitle(DEFAULT_SUBTITLE, false);
    }

    /**
     * Handles Delete in the confirmation dialog: deletes the selected game,
     * reloads the library and clears the selection.
     */
    @FXML
    private void onConfirmDelete() {
        deleteOverlay.setVisible(false);
        try {
            service.deleteGame(selected.getId());
            loadLibrary();
            showEmpty();
        } catch (RuntimeException e) {
            setSubtitle(e.getMessage(), true);
        }
    }
}
