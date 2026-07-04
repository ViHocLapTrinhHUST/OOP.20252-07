package controller;

import circuit.engine.Simulation;
import circuit.level.Level;
import circuit.level.LevelCache;
import circuit.level.ProgressManager;
import circuit.objects.components.impedant.Component;
import javafx.scene.Node;
import javafx.scene.control.Alert;
import javafx.scene.layout.Pane;
import view.VisualComponent;

/**
 * Service layer that owns all simulation-tick business logic.
 * <p>
 * WorkspaceController simply calls {@link #tick()} every frame;
 * all branching decisions (short-circuit, broken component, level-complete)
 * live here, keeping the controller a thin coordinator.
 * </p>
 */
public class SimulationService {

    private final Simulation sim;
    private final Pane sandboxPane;
    /**
     * Callback invoked whenever the service decides the simulation must stop
     * (short circuit, broken component, or level complete).
     */
    private final Runnable onStop;

    private Level currentLevel;
    private boolean levelCompleted = false;

    public SimulationService(Simulation sim, Pane sandboxPane, Runnable onStop) {
        this.sim = sim;
        this.sandboxPane = sandboxPane;
        this.onStop = onStop;
    }

    public void setCurrentLevel(Level level) {
        this.currentLevel = level;
    }

    /** Resets the level-completion flag (call after Clear Board or new game). */
    public void resetLevelCompleted() {
        this.levelCompleted = false;
    }

    /**
     * Runs one simulation tick. Called by {@link SimulationRunner} on every
     * animation frame.
     */
    public void tick() {
        updateVisuals();
        if (checkShortCircuit()) return;
        if (checkBrokenComponent()) return;
        checkLevelComplete();
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    /** Refreshes the visual state (needles, LEDs, meter readings…) of every component. */
    private void updateVisuals() {
        for (Node node : sandboxPane.getChildren()) {
            if (node instanceof VisualComponent) {
                ((VisualComponent) node).updateVisualState();
            }
        }
    }

    /**
     * @return {@code true} if a short circuit was detected (simulation stopped).
     */
    private boolean checkShortCircuit() {
        if (!sim.hasShortCircuit()) return false;

        onStop.run();
        System.err.println("Simulation paused: Short circuit detected!");
        showAlert(Alert.AlertType.ERROR,
                "Simulation Error", "Short Circuit Detected!",
                "The simulation has been paused.");
        return true;
    }

    /**
     * @return {@code true} if any component is broken (simulation stopped).
     */
    private boolean checkBrokenComponent() {
        for (Node node : sandboxPane.getChildren()) {
            if (node instanceof VisualComponent) {
                VisualComponent vc = (VisualComponent) node;
                if (vc.getBackendComponent() instanceof Component
                        && ((Component) vc.getBackendComponent()).isBroken()) {
                    onStop.run();
                    System.err.println("Simulation paused: Component broken!");
                    showAlert(Alert.AlertType.ERROR,
                            "Simulation Error", "Component Broken!",
                            "A component exceeded its current limit and broke!");
                    return true;
                }
            }
        }
        return false;
    }

    /** Checks whether all level goals are met and, if so, unlocks the next level. */
    private void checkLevelComplete() {
        if (currentLevel == null
                || "SANDBOX".equals(currentLevel.getName())
                || levelCompleted
                || !currentLevel.isComplete()) {
            return;
        }

        onStop.run();
        levelCompleted = true;
        System.out.println("Level Complete!");

        int idx = LevelCache.allLevels.indexOf(currentLevel);
        if (idx != -1 && idx < LevelCache.allLevels.size() - 1) {
            ProgressManager.unlockNextLevel(idx);
        }

        showAlert(Alert.AlertType.INFORMATION,
                "Level Complete!", "Congratulations!",
                "You have successfully completed the goals for this level!");
    }

    private void showAlert(Alert.AlertType type, String title, String header, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(content);
        alert.show();
    }
}
