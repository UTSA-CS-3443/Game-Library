package org.example.gamez.Entrypoints;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import org.example.gamez.Infrastructure.Database;
import org.example.gamez.Repositories.GameRepository;
import org.example.gamez.Services.GameService;
import javafx.application.Platform;
import javafx.geometry.Rectangle2D;
import javafx.stage.Screen;

import java.io.IOException;
import java.io.UncheckedIOException;


/**
 * JavaFX entry point for GameZ (started by {@code ./gradlew run}).
 * Prepares the database, creates the single shared {@link GameService},
 * opens the main window and handles switching between FXML views.
 * Controllers reach the service and window through the static getters below.
 */
public class GUIApplication extends Application {

    /** Root of the app's resources (views, styles, fonts) on the classpath. */
    private static final String BASE = "/org/example/gamez/";

    /** Bundled font files, loaded at startup so main.css can use them by name. */
    private static final String[] FONTS = {
            "Inter-Regular.ttf", "Inter-Medium.ttf", "Inter-SemiBold.ttf", "SpaceGrotesk-Bold.ttf"
    };

    /** The main window; every view is shown inside it. */
    private static Stage stage;

    /** The one GameService instance shared by all controllers. */
    private static GameService service;

    /**
     * Called by JavaFX at launch. Creates or updates the database (seeding the
     * sample games on first run), wires repository → service, loads fonts,
     * sets up the window and shows the library screen centered on the display.
     *
     * @param primaryStage the window JavaFX created for the app
     * @throws Exception if the database can't be opened or migrated
     */
    @Override
    public void start(Stage primaryStage) throws Exception {
        Database.migrate();
        service = new GameService(new GameRepository());
        for (String font : FONTS) {
            Font.loadFont(GUIApplication.class.getResourceAsStream(BASE + "fonts/" + font), 14);
        }

        // One scene for the whole app; navigate() swaps its root to change screens
        stage = primaryStage;
        Scene scene = new Scene(new Pane(), 960, 620, Color.web("#090B0F"));
        stage.setScene(scene);
        stage.setTitle("GameZ");
        stage.setMinWidth(960);
        stage.setMinHeight(620);
        navigate("home.fxml");
        // Center the window once its real size is known
        stage.setOnShown(event -> Platform.runLater(() -> {
            Rectangle2D bounds = Screen.getPrimary().getVisualBounds();
            stage.setX(bounds.getMinX() + (bounds.getWidth() - stage.getWidth()) / 2);
            stage.setY(bounds.getMinY() + (bounds.getHeight() - stage.getHeight()) / 2);
        }));
        stage.show();
    }

    /** @return the shared game service, for controllers to call */
    public static GameService getService() {
        return service;
    }

    /** @return the main window, e.g. as the owner of file dialogs */
    public static Stage getStage() {
        return stage;
    }

    /**
     * Loads an FXML view and shows it in the main window.
     *
     * @param view the FXML file name in the views folder, e.g. "home.fxml"
     * @param <T>  the type of that view's controller
     * @return the controller of the loaded view, so the caller can pass it data
     * @throws UncheckedIOException if the view can't be loaded
     */
    public static <T> T navigate(String view) {
        FXMLLoader loader = new FXMLLoader(GUIApplication.class.getResource(BASE + "views/" + view));
        try {
            Parent root = loader.load();
            stage.getScene().setRoot(root);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not load view " + view, e);
        }
        return loader.getController();
    }
}
