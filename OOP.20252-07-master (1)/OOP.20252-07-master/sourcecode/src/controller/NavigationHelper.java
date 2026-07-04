package controller;

import circuit.level.LevelCache;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import java.io.IOException;

/**
 * Handles scene-navigation concerns (keyboard shortcuts, screen transitions).
 * Keeps WorkspaceController free of any FXMLLoader / Stage boilerplate.
 */
public class NavigationHelper {

    private final Pane sandboxPane;
    /** Called before the navigation actually happens (e.g. stop simulation). */
    private final Runnable beforeNavigate;

    public NavigationHelper(Pane sandboxPane, Runnable beforeNavigate) {
        this.sandboxPane = sandboxPane;
        this.beforeNavigate = beforeNavigate;
    }

    /**
     * Registers an ESC key listener on the scene that contains {@code sandboxPane}.
     * When ESC is pressed, {@link #beforeNavigate} is invoked, the level cache is
     * reset and the player is returned to the Level Select screen.
     */
    public void registerEscapeToLevelSelect() {
        sandboxPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene == null) return;

            newScene.setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.ESCAPE) {
                    System.out.println("ESC pressed: returning to Level Select.");
                    beforeNavigate.run();
                    LevelCache.initialize();
                    navigateTo("/view/LevelSelect.fxml");
                }
            });

            sandboxPane.setFocusTraversable(true);
            sandboxPane.requestFocus();
        });
    }

    private void navigateTo(String fxmlPath) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource(fxmlPath));
            Stage stage = (Stage) sandboxPane.getScene().getWindow();
            stage.setScene(new Scene(root, 1920, 1080));
            stage.show();
        } catch (IOException ex) {
            System.err.println("NavigationHelper: could not load " + fxmlPath);
            ex.printStackTrace();
        }
    }
}
