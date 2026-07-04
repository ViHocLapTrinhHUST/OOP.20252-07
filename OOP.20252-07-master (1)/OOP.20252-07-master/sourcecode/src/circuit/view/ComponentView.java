package circuit.view;

import circuit.objects.components.impedant.Component;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Text;

import java.util.ArrayList;
import java.util.List;

public class ComponentView extends StackPane {
    private Component model;
    private Rectangle body;
    private List<Circle> pins;

    // Mouse drag coordinates
    private double startX;
    private double startY;

    public ComponentView(Component comp) {
        this.model = comp;
        this.pins = new ArrayList<>();

        String componentName = comp.getClass().getSimpleName();

        // 1. Draw a simple rectangle for the component body
        body = new Rectangle(80, 50);
        body.setStroke(Color.BLACK);
        body.setStrokeWidth(2);

        // Assign different colors based on component type for easy testing
        if (componentName.equals("Resistor")) {
            body.setFill(Color.LIGHTCORAL); // Đỏ nhạt
        } else if (componentName.equals("DC") || componentName.equals("IdealDC") || componentName.equals("AC")) {
            body.setFill(Color.LIGHTBLUE); // Xanh dương nhạt
        } else if (componentName.equals("Capacitor") || componentName.equals("Inductor")) {
            body.setFill(Color.LIGHTSEAGREEN); // Xanh lá mạ
        } else if (componentName.equals("TwoWaySwitch") || componentName.equals("ThreeWaySwitch")) {
            body.setFill(Color.LIGHTGOLDENRODYELLOW); // Vàng nhạt
        } else {
            body.setFill(Color.LIGHTGRAY); // Màu mặc định cho các linh kiện khác
        }
        
        // 2. Add text to show the component name inside the rectangle
        Text nameText = new Text(componentName);

        // 3. Create 2 pins for wiring
        Circle leftPin = new Circle(7, Color.RED);
        leftPin.setTranslateX(-40);
        
        Circle rightPin = new Circle(7, Color.RED);
        rightPin.setTranslateX(40);

        pins.add(leftPin);
        pins.add(rightPin);
        
        // 4. Combine everything into the StackPane
        this.getChildren().addAll(body, nameText, leftPin, rightPin);

        // 5. Setup drag and drop events
        this.setOnMousePressed(event -> {
            startX = event.getSceneX() - this.getLayoutX();
            startY = event.getSceneY() - this.getLayoutY();
            this.toFront(); 
        });

        this.setOnMouseDragged(event -> {
            this.setLayoutX(event.getSceneX() - startX);
            this.setLayoutY(event.getSceneY() - startY);
        });
    }

    public Circle getPinCircle(int index) {
        return pins.get(index);
    }

    public Component getModel() {
        return model;
    }
    
    // Highlight component when selected
    public void setHighlight(boolean isSelected) {
        if (isSelected) {
            body.setStroke(Color.BLUE);
            body.setStrokeWidth(4);
        } else {
            body.setStroke(Color.BLACK);
            body.setStrokeWidth(2);
        }
    }
}