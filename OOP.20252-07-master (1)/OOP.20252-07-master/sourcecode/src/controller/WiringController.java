package controller;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

import circuit.objects.components.other.Connection;
import circuit.objects.components.other.Terminal;
import javafx.geometry.Bounds;
import javafx.scene.Node;
import javafx.scene.layout.Pane;
import javafx.scene.shape.Circle;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.MenuItem;
import view.VisualComponent;
import view.VisualWire;

public class WiringController {

    private Pane sandboxPane;
    private VisualWire currentWire;
    private Terminal startBackendTerminal;
    private List<VisualWire> activeWires;
    private List<VisualWire> preexistingWires;
    private Map<VisualWire, Connection> backendConnectionsMap;

    public WiringController(Pane sandboxPane) { 
        this.sandboxPane = sandboxPane;
        this.activeWires = new ArrayList<>();
        this.preexistingWires = new ArrayList<>();
        this.backendConnectionsMap = new HashMap<>();
    }

    public void setupWiring(VisualComponent vc) {
        if (vc.getVisualTerminal1() != null) {
            attachTerminalEvents(vc.getVisualTerminal1(), vc.getBackendTerminal1(), vc);
        }
        if (vc.getVisualTerminal2() != null) {
            attachTerminalEvents(vc.getVisualTerminal2(), vc.getBackendTerminal2(), vc);
        }

        // Listen for drag movements to redraw wires
        vc.layoutXProperty().addListener((obs, oldVal, newVal) -> refreshWires());
        vc.layoutYProperty().addListener((obs, oldVal, newVal) -> refreshWires());
    }

    private void attachTerminalEvents(Circle visualTerm, Terminal backendTerm, VisualComponent parentComponent) {
        visualTerm.setOnMousePressed(e -> {
            System.out.println("Terminal clicked! Starting wire..."); 
            currentWire = new VisualWire(visualTerm, sandboxPane);
            sandboxPane.getChildren().add(0, currentWire); 
            startBackendTerminal = backendTerm;
            e.consume(); // Prevent event from propagating to parent component's drag handler
        });

        visualTerm.setOnMouseDragged(e -> {
            if (currentWire != null) {
                currentWire.setEndPosition(e.getSceneX(), e.getSceneY());
            }
            e.consume(); // Prevent event from propagating to parent component's drag handler
        });

        visualTerm.setOnMouseReleased(e -> {
            if (currentWire == null) return;

            boolean successfullyConnected = false;

            for (Node node : sandboxPane.getChildren()) {
                if (node instanceof VisualComponent && node != parentComponent) {
                    VisualComponent targetVC = (VisualComponent) node;

                    if (isHit(targetVC.getVisualTerminal1(), e.getSceneX(), e.getSceneY())) {
                        finalizeConnection(targetVC.getVisualTerminal1(), targetVC.getBackendTerminal1());
                        successfullyConnected = true;
                        break;
                    }
                    else if (isHit(targetVC.getVisualTerminal2(), e.getSceneX(), e.getSceneY())) {
                        finalizeConnection(targetVC.getVisualTerminal2(), targetVC.getBackendTerminal2());
                        successfullyConnected = true;
                        break;
                    }
                }
            }

            if (!successfullyConnected) {
                sandboxPane.getChildren().remove(currentWire);
                System.out.println("Wire dropped in empty space. Removed.");
            }

            currentWire = null;
            startBackendTerminal = null;
            e.consume(); // Prevent event from propagating to parent component's drag handler
        });
    }

    private void finalizeConnection(Circle targetVisual, Terminal targetBackend) {
        if (startBackendTerminal != null && targetBackend != null) {
            currentWire.attachEndNode(targetVisual);
            activeWires.add(currentWire);
            Connection conn = new Connection(startBackendTerminal, targetBackend);
            backendConnectionsMap.put(currentWire, conn);
            setupWireDeletion(currentWire);
            System.out.println("Wire connected successfully!");
        } else {
            System.err.println("Visual connection made, but a backend terminal was null!");
        }
    }

    // Checks if the user dropped the wire end within an expanded hitbox (15px radius) of a terminal
    private boolean isHit(Circle target, double sceneX, double sceneY) {
        if (target == null) return false;
        Bounds bounds = target.localToScene(target.getBoundsInLocal());
        return bounds.contains(sceneX, sceneY) || 
               (Math.abs(bounds.getCenterX() - sceneX) < 15 && Math.abs(bounds.getCenterY() - sceneY) < 15);
    }

    private void refreshWires() {
        for (VisualWire wire : activeWires) {
            wire.updateCoordinates();
        }
    }

    public void clearWires() {
        activeWires.clear();
        backendConnectionsMap.clear();
        activeWires.addAll(preexistingWires);
    }

    public void setupWireDeletion(VisualWire wire) {
        wire.setOnContextMenuRequested(e -> {
            if (preexistingWires.contains(wire)) return;
            ContextMenu menu = new ContextMenu();
            MenuItem deleteItem = new MenuItem("Delete Wire");
            deleteItem.setOnAction(event -> {
                removeWire(wire);
            });
            menu.getItems().add(deleteItem);
            menu.show(wire, e.getScreenX(), e.getScreenY());
        });
    }

    public void removeWire(VisualWire wire) {
        activeWires.remove(wire);
        sandboxPane.getChildren().remove(wire);
        Connection conn = backendConnectionsMap.remove(wire);
        if (conn != null) {
            conn.disconnect();
        }
    }

    public void removeWiresConnectedTo(VisualComponent vc) {
        List<VisualWire> toRemove = new ArrayList<>();
        for (VisualWire wire : activeWires) {
            if (wire.getStartNode() == vc.getVisualTerminal1() || wire.getStartNode() == vc.getVisualTerminal2() ||
                wire.getEndNode() == vc.getVisualTerminal1() || wire.getEndNode() == vc.getVisualTerminal2()) {
                toRemove.add(wire);
            }
        }
        for (VisualWire wire : toRemove) {
            removeWire(wire);
        }
    }

    public void addPreexistingWire(Circle t1, Circle t2) {
        VisualWire wire = new VisualWire(t1, sandboxPane);
        wire.attachEndNode(t2);
        wire.setPreexisting();
        sandboxPane.getChildren().add(0, wire);
        activeWires.add(wire);
        preexistingWires.add(wire);
    }

    public List<VisualWire> getPreexistingWires() {
        return preexistingWires;
    }
}