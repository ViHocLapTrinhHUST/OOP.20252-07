package controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

import circuit.level.GoalCondition;
import circuit.level.Level;
import circuit.level.LevelCache;
import circuit.level.ProgressManager;
import circuit.objects.components.interfaces.TerminalTag;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.stage.Stage;

public class MenuController {

    @FXML
    private FlowPane levelContainer;

    @FXML
    private Button prevPageBtn;

    @FXML
    private Button nextPageBtn;

    @FXML
    private Button sandboxBtn;

    private int currentPage = 0;
    private static final int LEVELS_PER_PAGE = 6;

    @FXML
    public void initialize() {
        if (levelContainer != null) {
            populateLevels();
        }
    }

    private List<Level> getPlayableLevels() {
        List<Level> playableLevels = new ArrayList<>();
        for (Level level : LevelCache.allLevels) {
            if (!"SANDBOX".equals(level.getName())) {
                playableLevels.add(level);
            }
        }
        return playableLevels;
    }

    @FXML
    public void onPrevPageClicked(ActionEvent event) {
        if (currentPage > 0) {
            currentPage--;
            populateLevels();
        }
    }

    @FXML
    public void onNextPageClicked(ActionEvent event) {
        List<Level> playableLevels = getPlayableLevels();
        if ((currentPage + 1) * LEVELS_PER_PAGE < playableLevels.size()) {
            currentPage++;
            populateLevels();
        }
    }

    @FXML
    public void onSandboxClicked(ActionEvent event) {
        GameState.selectedLevelKey = "SANDBOX";
        GameState.selectedLevelName = "SANDBOX";
        GameState.selectedLevelDescription = "Experiment freely with all components. No limits, no goals. Build whatever you want!";
        switchScene(event, "Workspace.fxml");
    }

    private void populateLevels() {
        levelContainer.getChildren().clear();
        List<Level> playableLevels = getPlayableLevels();
        
        int startIndex = currentPage * LEVELS_PER_PAGE;
        int endIndex = Math.min(startIndex + LEVELS_PER_PAGE, playableLevels.size());

        for (int i = startIndex; i < endIndex; i++) {
            Level level = playableLevels.get(i);
            VBox card = new VBox(10.0);
            card.setPrefWidth(250.0);
            card.setStyle("-fx-background-color: white; -fx-background-radius: 18; -fx-padding: 22; -fx-border-color: #d8dde6; -fx-border-radius: 18;");
            
            Label nameLbl = new Label(level.getName());
            nameLbl.setStyle("-fx-text-fill: #4caf50; -fx-font-size: 20; -fx-font-weight: bold;");
            
            Label subLbl = new Label(level.getSubtitle());
            subLbl.setStyle("-fx-text-fill: #10213b; -fx-font-size: 16; -fx-font-weight: bold;");
            
            String description = level.getDescription();
            Map<TerminalTag, ArrayList<GoalCondition>> goals = level.getGoalConditions();
            if (goals != null && !goals.isEmpty()) {
                StringBuilder goalsText = new StringBuilder("\n\nGoals:");
                for (Map.Entry<TerminalTag, ArrayList<GoalCondition>> entry : goals.entrySet()) {
                    String componentName = entry.getKey().getClass().getSimpleName();
                    for (GoalCondition condition : entry.getValue()) {
                        goalsText.append("\n- ").append(componentName).append(" must be ");
                        switch (condition.getType()) {
                            case VOLTAGE_EQUALS:
                                goalsText.append("at ").append(condition.getTargetValue()).append("V");
                                break;
                            case CURRENT_EQUALS:
                                goalsText.append("at ").append(condition.getTargetValue()).append("A");
                                break;
                            case DIODE_ON:
                                goalsText.append("turned on");
                                break;
                            case DIODE_OFF:
                                goalsText.append("turned off");
                                break;
                            case NOT_BROKEN:
                                goalsText.append("not broken");
                                break;
                            case FREQUENCY_EQUALS:
                                goalsText.append("oscillating at ").append(condition.getTargetValue()).append("Hz");
                                break;
                        }
                    }
                }
                description += goalsText.toString();
            }
            final String finalDescription = description;
            Label descLbl = new Label(finalDescription);
            descLbl.setWrapText(true);
            descLbl.setMinHeight(Region.USE_PREF_SIZE);
            descLbl.setStyle("-fx-text-fill: #667085; -fx-font-size: 13;");
            
            Region spacer = new Region();
            VBox.setVgrow(spacer, Priority.ALWAYS);
            
            Button startBtn = new Button("Start " + level.getName());
            startBtn.setMaxWidth(Double.MAX_VALUE);
            
            int levelIndex = LevelCache.allLevels.indexOf(level);
            boolean isUnlocked = levelIndex <= ProgressManager.getMaxUnlockedLevelIndex() || "SANDBOX".equals(level.getName());
            
            if (isUnlocked) {
                startBtn.setStyle("-fx-background-color: #4caf50; -fx-text-fill: white; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 12 18 12 18;");
                startBtn.setOnAction(e -> {
                    GameState.selectedLevelKey = level.getName();
                    GameState.selectedLevelName = level.getName();
                    GameState.selectedLevelDescription = finalDescription;
                    switchScene(e, "Workspace.fxml");
                });
            } else {
                startBtn.setText("Locked");
                startBtn.setDisable(true);
                startBtn.setStyle("-fx-background-color: #aaaaaa; -fx-text-fill: white; -fx-font-size: 14; -fx-font-weight: bold; -fx-background-radius: 10; -fx-padding: 12 18 12 18;");
                nameLbl.setStyle("-fx-text-fill: #aaaaaa; -fx-font-size: 20; -fx-font-weight: bold;");
                subLbl.setStyle("-fx-text-fill: #888888; -fx-font-size: 16; -fx-font-weight: bold;");
                descLbl.setStyle("-fx-text-fill: #cccccc; -fx-font-size: 13;");
            }
            
            card.getChildren().addAll(nameLbl, subLbl, descLbl, spacer, startBtn);
            levelContainer.getChildren().add(card);
        }
    }

    private void switchScene(ActionEvent event, String fxmlFile) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/view/" + fxmlFile));
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root, 1920, 1080));
            stage.show();
        } catch (IOException e) {
            System.err.println("Cannot load file FXML: /view/" + fxmlFile);
            e.printStackTrace();
        }
    }

    @FXML
    public void onPlayClicked(ActionEvent event) {
        switchScene(event, "LevelSelect.fxml");
    }

    @FXML
    public void onBackClicked(ActionEvent event) {
        switchScene(event, "MainMenu.fxml");
    }

    @FXML
    public void onAboutClicked() {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("About");
        alert.setHeaderText(null);
        alert.setContentText("Circuit Puzzle Game\nA JavaFX sandbox for building and simulating circuits.");
        alert.showAndWait();
    }

    @FXML
    public void onLevelSelected(ActionEvent event) {
        Button btn = (Button) event.getSource();
        String levelKey = String.valueOf(btn.getUserData());
        String levelText = btn.getText();
        GameState.selectedLevelKey = levelKey;
        GameState.selectedLevelName = levelText;

        Level targetLevel = LevelCache.getLevel(levelKey);
        if (targetLevel != null) {
            GameState.selectedLevelDescription = targetLevel.getDescription();
        } else {
            GameState.selectedLevelDescription = "No description found.";
        }

        System.out.println("Selected level: " + levelKey + " / " + levelText);
        switchScene(event, "Workspace.fxml");
    }

    @FXML
    public void onExitClicked(ActionEvent event) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        stage.close();
    }
}