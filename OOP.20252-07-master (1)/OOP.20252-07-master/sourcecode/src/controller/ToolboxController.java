package controller;

import circuit.level.Level;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

public class ToolboxController {

    private final VBox toolboxContainer;
    private final Map<ComponentBlueprint, Label> countLabels = new LinkedHashMap<>();
    
    private final Function<String, Image> spriteLoader;
    private final Consumer<ComponentBlueprint> onAddComponent;

    public ToolboxController(VBox toolboxContainer, Function<String, Image> spriteLoader, Consumer<ComponentBlueprint> onAddComponent) {
        this.toolboxContainer = toolboxContainer;
        this.spriteLoader = spriteLoader;
        this.onAddComponent = onAddComponent;
    }

    public void populateLevelToolbox(Level level) {
        toolboxContainer.getChildren().clear();
        countLabels.clear();

        Map<Class<?>, Integer> toolboxCounts = level.getToolbox();

        if (toolboxCounts.isEmpty()) {
            Label empty = new Label("No items available");
            empty.setStyle("-fx-text-fill: #888; -fx-font-size: 12;");
            toolboxContainer.getChildren().add(empty);
            return;
        }

        Label header = new Label("Available Components");
        header.setStyle("-fx-text-fill: #555; -fx-font-size: 11; -fx-font-style: italic;");
        toolboxContainer.getChildren().add(header);

        for (Map.Entry<Class<?>, Integer> entry : toolboxCounts.entrySet()) {
            Class<?> cls = entry.getKey();
            int count = entry.getValue();

            ComponentBlueprint blueprint = ComponentBlueprint.fromClass(cls);
            if (blueprint == null) {
                System.err.println("No blueprint for toolbox class: " + cls.getSimpleName());
                continue;
            }

            Button btn = buildToolboxButton(blueprint, count);
            toolboxContainer.getChildren().add(btn);
        }
    }

    private Button buildToolboxButton(ComponentBlueprint blueprint, int count) {
        Image sprite = spriteLoader.apply(blueprint.GetSpritePath());
        HBox content = new HBox(8);
        content.setStyle("-fx-alignment: center-left;");

        if (sprite != null) {
            ImageView icon = new ImageView(sprite);
            icon.setFitWidth(28);
            icon.setFitHeight(28);
            icon.setPreserveRatio(true);
            content.getChildren().add(icon);
        }

        Label nameLbl = new Label(blueprint.GetFriendlyName());
        nameLbl.setStyle("-fx-font-size: 12; -fx-text-fill: #10213b;");
        HBox.setHgrow(nameLbl, Priority.ALWAYS);
        nameLbl.setMaxWidth(Double.MAX_VALUE);

        String countText = (count == -1) ? "∞" : "×" + count;
        boolean hasItems = (count == -1 || count > 0);

        Label countLbl = new Label(countText);
        countLbl.setStyle(
                "-fx-background-color: " + (hasItems ? "#4caf50" : "#ccc") + ";"
                        + "-fx-text-fill: white; -fx-font-size: 11; -fx-font-weight: bold;"
                        + "-fx-background-radius: 10; -fx-padding: 1 6 1 6;");

        content.getChildren().addAll(nameLbl, countLbl);
        countLabels.put(blueprint, countLbl);

        Button btn = new Button();
        btn.setGraphic(content);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setUserData(blueprint.name());
        btn.setDisable(!hasItems);
        btn.setOnAction(e -> onAddComponent.accept(blueprint));
        btn.setStyle(
                "-fx-background-color: " + (hasItems ? "#f0f4ff" : "#f5f5f5") + ";"
                        + "-fx-border-color: " + (hasItems ? "#c5d5f5" : "#ddd") + ";"
                        + "-fx-border-radius: 8; -fx-background-radius: 8;"
                        + "-fx-padding: 6 10 6 10; -fx-cursor: hand;");

        return btn;
    }

    public void refreshCountBadge(ComponentBlueprint blueprint, Level currentLevel) {
        if (currentLevel == null) return;
        Label lbl = countLabels.get(blueprint);
        if (lbl == null) return;

        Map<Class<?>, Integer> counts = currentLevel.getToolbox();
        Class<?> cls = blueprint.GetBackendClass();
        int remaining = (cls != null && counts.containsKey(cls)) ? counts.get(cls) : 0;

        String countText = (remaining == -1) ? "∞" : "×" + remaining;
        boolean hasItems = (remaining == -1 || remaining > 0);

        lbl.setText(countText);
        lbl.setStyle(
                "-fx-background-color: " + (hasItems ? "#4caf50" : "#ccc") + ";"
                        + "-fx-text-fill: white; -fx-font-size: 11; -fx-font-weight: bold;"
                        + "-fx-background-radius: 10; -fx-padding: 1 6 1 6;");

        Button btn = (Button) lbl.getParent().getParent();
        btn.setDisable(!hasItems);
        btn.setStyle(
                "-fx-background-color: " + (hasItems ? "#f0f4ff" : "#f5f5f5") + ";"
                        + "-fx-border-color: " + (hasItems ? "#c5d5f5" : "#ddd") + ";"
                        + "-fx-border-radius: 8; -fx-background-radius: 8;"
                        + "-fx-padding: 6 10 6 10; -fx-cursor: hand;");
    }
}
