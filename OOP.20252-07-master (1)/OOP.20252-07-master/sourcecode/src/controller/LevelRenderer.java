package controller;

import circuit.engine.Simulation;
import circuit.level.Level;
import circuit.objects.components.interfaces.TerminalTag;
import circuit.objects.components.other.Connection;
import circuit.objects.components.other.Terminal;
import javafx.scene.image.Image;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import view.VisualComponent;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Responsible for rendering a {@link Level}'s preexisting components and wires
 * onto the sandbox {@link Pane}.
 * <p>
 * Separating this from {@code WorkspaceController} keeps the controller free
 * of layout/positioning logic and makes it easy to unit-test rendering in
 * isolation.
 * </p>
 */
public class LevelRenderer {

    private final Pane sandboxPane;
    private final Simulation sim;
    private final WiringController wiringController;
    private final PropertyEditorController propertyEditorController;

    public LevelRenderer(Pane sandboxPane,
                         Simulation sim,
                         WiringController wiringController,
                         PropertyEditorController propertyEditorController) {
        this.sandboxPane = sandboxPane;
        this.sim = sim;
        this.wiringController = wiringController;
        this.propertyEditorController = propertyEditorController;
    }

    /**
     * Creates and places a {@link VisualComponent} for every preexisting
     * component in {@code level}, registers wiring events, and adds each visual
     * to the sandbox.
     *
     * @param level The level whose preexisting components should be rendered.
     * @return The ordered list of rendered {@link VisualComponent} instances.
     */
    public List<VisualComponent> renderComponents(Level level) {
        double startX = 150, startY = 150;
        double xStep  = 130, yStep  = 120;
        int maxCols = 3, col = 0;
        double x = startX, y = startY;

        List<VisualComponent> visualList = new ArrayList<>();

        for (TerminalTag component : level.getPreexistingComponents()) {
            ComponentBlueprint blueprint = ComponentBlueprint.fromClass(component.getClass());
            if (blueprint == null) {
                System.err.println("LevelRenderer: no blueprint for "
                        + component.getClass().getSimpleName() + " — skipping.");
                continue;
            }

            Image sprite = SpriteLoader.load(blueprint.GetSpritePath());
            if (sprite == null) continue;

            sim.addItemToCircuit(component);

            VisualComponent visual = new VisualComponent(blueprint, sprite, component, x, y);
            visual.setOnDoubleClicked(propertyEditorController::showPropertyEditor);
            visualList.add(visual);
            sandboxPane.getChildren().add(visual);

            col++;
            if (col >= maxCols) { col = 0; x = startX; y += yStep; }
            else                 { x += xStep; }
        }

        // Register drag-wiring events for every rendered component
        for (VisualComponent visual : visualList) {
            wiringController.setupWiring(visual);
        }

        return visualList;
    }

    /**
     * Draws preexisting wire visuals between components by inspecting the
     * backend {@link Connection} objects that were set up when the level was
     * loaded.
     *
     * @param visualList The components returned by {@link #renderComponents}.
     */
    public void renderWires(List<VisualComponent> visualList) {
        Set<Connection> drawn = new HashSet<>();
        for (VisualComponent vc : visualList) {
            drawTerminalWires(vc.getBackendTerminal1(), vc.getVisualTerminal1(), visualList, drawn);
            drawTerminalWires(vc.getBackendTerminal2(), vc.getVisualTerminal2(), visualList, drawn);
        }
    }

    // ── Private helpers ──────────────────────────────────────────────────────

    private void drawTerminalWires(Terminal terminal, Circle visualTerm,
                                   List<VisualComponent> visualList, Set<Connection> drawn) {
        if (terminal == null) return;
        for (Connection conn : terminal.getWires()) {
            if (!drawn.add(conn)) continue; // already drawn from the other end
            Terminal other = (conn.getTerminal1() == terminal) ? conn.getTerminal2() : conn.getTerminal1();
            Circle otherCircle = findVisualTerminal(visualList, other);
            if (visualTerm != null && otherCircle != null) {
                wiringController.addPreexistingWire(visualTerm, otherCircle);
            }
        }
    }

    private Circle findVisualTerminal(List<VisualComponent> visualList, Terminal target) {
        if (target == null) return null;
        for (VisualComponent vc : visualList) {
            if (vc.getBackendTerminal1() == target) return vc.getVisualTerminal1();
            if (vc.getBackendTerminal2() == target) return vc.getVisualTerminal2();
        }
        return null;
    }
}
