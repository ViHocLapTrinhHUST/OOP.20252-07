package view;

import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;

public class VisualWire extends Line {

    private Circle startNode;
    private Circle endNode;
    private Pane parentPane;

    public VisualWire(Circle startNode, Pane parentPane) {
        this.startNode = startNode;
        this.parentPane = parentPane;

        this.setStrokeWidth(3);
        this.setStroke(Color.DARKGREEN);

        // Snap the start of the line to the initial terminal
        updateStartCoordinates();
        this.setEndX(this.getStartX());
        this.setEndY(this.getStartY());
    }

    public void setPreexisting() {
        this.setStroke(Color.GREY);
    }

    // Called when dragging the mouse in empty space
    public void setEndPosition(double sceneX, double sceneY) {
        Point2D paneCoords = parentPane.sceneToLocal(sceneX, sceneY);
        this.setEndX(paneCoords.getX());
        this.setEndY(paneCoords.getY());
    }

    // Called once the wire is successfully dropped on a valid target terminal
    public void attachEndNode(Circle endNode) {
        this.endNode = endNode;
        updateCoordinates();
    }

    // Called whenever components are dragged to keep the wire snapped to both
    // terminals
    public void updateCoordinates() {
        updateStartCoordinates();
        if (endNode != null) {
            Bounds endBounds = endNode.localToScene(endNode.getBoundsInLocal());
            Point2D endPaneCoords = parentPane.sceneToLocal(endBounds.getCenterX(), endBounds.getCenterY());
            this.setEndX(endPaneCoords.getX());
            this.setEndY(endPaneCoords.getY());
        }
    }

    private void updateStartCoordinates() {
        if (startNode != null) {
            Bounds startBounds = startNode.localToScene(startNode.getBoundsInLocal());
            Point2D startPaneCoords = parentPane.sceneToLocal(startBounds.getCenterX(), startBounds.getCenterY());
            this.setStartX(startPaneCoords.getX());
            this.setStartY(startPaneCoords.getY());
        }
    }

    public Circle getStartNode() {
        return startNode;
    }

    public Circle getEndNode() {
        return endNode;
    }
}