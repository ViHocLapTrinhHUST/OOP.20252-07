package controller;

import circuit.engine.Simulation;
import circuit.level.Level;
import circuit.level.LevelCache;
import circuit.objects.components.interfaces.TerminalTag;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import view.VisualComponent;

import java.util.ArrayList;
import java.util.List;

public class WorkspaceController {

    // ── FXML fields ──────────────────────────────────────────────────────────

    @FXML
    private Pane sandboxPane;
    @FXML
    private VBox toolboxContainer;
    @FXML
    private VBox propertyEditorContainer;
    @FXML
    private Button btnRun;

    // ── State ─────────────────────────────────────────────────────────────────

    private boolean isRunning = false;
    private Level currentLevel;

    /** Preexisting nodes that survive a "Clear Board" action. */
    private final List<Node> preexistingVisuals = new ArrayList<>();

    // ── Collaborators ─────────────────────────────────────────────────────────

    private Simulation sim;
    private SimulationRunner simulationRunner;
    private SimulationService simulationService;
    private WiringController wiringController;
    private LevelRenderer levelRenderer;
    private ToolboxController toolboxController;
    private PropertyEditorController propertyEditorController;

    // ── Lifecycle ─────────────────────────────────────────────────────────────

    @FXML
    public void initialize() {
        sim = new Simulation();
        wiringController = new WiringController(sandboxPane);

        propertyEditorController = new PropertyEditorController(propertyEditorContainer);
        toolboxController = new ToolboxController(toolboxContainer, SpriteLoader::load, this::onAddComponent);
        levelRenderer = new LevelRenderer(sandboxPane, sim, wiringController, propertyEditorController);
        simulationService = new SimulationService(sim, sandboxPane, this::stopSimulation);
        simulationRunner = new SimulationRunner(sim, simulationService::tick);

        if (!"SANDBOX".equals(GameState.selectedLevelKey)) {
            propertyEditorContainer.setVisible(false);
            propertyEditorContainer.setManaged(false);
        }

        new NavigationHelper(sandboxPane, this::stopSimulation).registerEscapeToLevelSelect();

        loadLevelFromGameState();
        System.out.println("Workspace initialized. Simulation engine is ready.");
    }

    // ── Level loading ─────────────────────────────────────────────────────────

    private void loadLevelFromGameState() {
        String key = GameState.selectedLevelKey;
        if (key == null || key.isEmpty()) {
            System.out.println("No level selected.");
            return;
        }

        Level level = LevelCache.getLevel(key);
        if (level == null) {
            System.err.println("Level not found: " + key);
            return;
        }

        currentLevel = level;
        simulationService.setCurrentLevel(level);
        System.out.println("Loaded level: " + level.getName()
                + " (" + level.getPreexistingComponents().size() + " preexisting components)");

        List<VisualComponent> visualList = levelRenderer.renderComponents(level);
        preexistingVisuals.addAll(visualList);
        levelRenderer.renderWires(visualList);

        toolboxController.populateLevelToolbox(currentLevel);
    }

    // ── Component management ──────────────────────────────────────────────────

    public void onAddComponent(ComponentBlueprint blueprint) {
        System.out.println("Action: Add " + blueprint.name());

        Class<?> cls = blueprint.GetBackendClass();
        if (cls == null)
            return;

        TerminalTag backendComponent = currentLevel.peekFromToolbox(cls);
        if (backendComponent == null) {
            System.out.println("Toolbox is empty for: " + cls.getSimpleName());
            return;
        }
        currentLevel.addUserComponent(backendComponent);

        Image sprite = SpriteLoader.load(blueprint.GetSpritePath());
        if (sprite == null)
            return;

        sim.addItemToCircuit(backendComponent);

        double startX = 300 + (Math.random() * 100);
        double startY = 150 + (Math.random() * 100);

        VisualComponent visual = new VisualComponent(blueprint, sprite, backendComponent, startX, startY);
        visual.setOnDoubleClicked(propertyEditorController::showPropertyEditor);

        attachDeleteContextMenu(visual, backendComponent);

        wiringController.setupWiring(visual);
        sandboxPane.getChildren().add(visual);
        toolboxController.refreshCountBadge(blueprint, currentLevel);
    }

    private void attachDeleteContextMenu(VisualComponent visual, TerminalTag backendComponent) {
        ContextMenu contextMenu = new ContextMenu();
        MenuItem deleteItem = new MenuItem("Delete Component");
        deleteItem.setOnAction(e -> {
            currentLevel.removeUserComponent(backendComponent);
            backendComponent.reset();
            wiringController.removeWiresConnectedTo(visual);
            sandboxPane.getChildren().remove(visual);
            toolboxController.populateLevelToolbox(currentLevel);
            sim.removeItemFromCircuit(backendComponent);
        });
        contextMenu.getItems().add(deleteItem);
        visual.setOnContextMenuRequested(e -> {
            if (!preexistingVisuals.contains(visual))
                contextMenu.show(visual, e.getScreenX(), e.getScreenY());
        });
    }

    // ── Simulation controls ───────────────────────────────────────────────────

    @FXML
    public void onRunSimulation(ActionEvent event) {
        if (isRunning)
            stopSimulation();
        else
            startSimulation();
    }

    private void startSimulation() {
        isRunning = true;
        if (btnRun != null) {
            btnRun.setText("⏹   Stop Simulation");
            btnRun.setStyle("-fx-background-color: #e53e3e; -fx-text-fill: white; -fx-font-weight: bold;"
                    + " -fx-background-radius: 8; -fx-padding: 9 22 9 22; -fx-font-size: 13px; -fx-cursor: hand;");
        }
        simulationRunner.start();
    }

    private void stopSimulation() {
        isRunning = false;
        if (btnRun != null) {
            btnRun.setText("▶   Run Simulation");
            btnRun.setStyle("-fx-background-color: #38a169; -fx-text-fill: white; -fx-font-weight: bold;"
                    + " -fx-background-radius: 8; -fx-padding: 9 22 9 22; -fx-font-size: 13px; -fx-cursor: hand;");
        }
        if (simulationRunner != null)
            simulationRunner.stop();

        // Auto-reset so the user doesn't need "Clear Board" just to recover from a
        // fault
        if (sim != null)
            sim.resetShortCircuit();

        for (Node node : sandboxPane.getChildren()) {
            if (node instanceof VisualComponent) {
                VisualComponent vc = (VisualComponent) node;
                vc.resetVisualState();
                if (vc.getBackendComponent() != null)
                    vc.getBackendComponent().reset();
            }
        }
    }

    // ── Workspace reset ───────────────────────────────────────────────────────

    @FXML
    public void onClearWorkspace(ActionEvent event) {
        System.out.println("Action: Clearing Workspace");
        stopSimulation();

        sandboxPane.getChildren().clear();
        preexistingVisuals.clear();

        // Re-instantiate engine objects to guarantee a perfectly clean state
        sim = new Simulation();
        wiringController = new WiringController(sandboxPane);
        levelRenderer = new LevelRenderer(sandboxPane, sim, wiringController, propertyEditorController);
        simulationService = new SimulationService(sim, sandboxPane, this::stopSimulation);
        simulationRunner = new SimulationRunner(sim, simulationService::tick);

        LevelCache.initialize();
        loadLevelFromGameState();
    }
}
