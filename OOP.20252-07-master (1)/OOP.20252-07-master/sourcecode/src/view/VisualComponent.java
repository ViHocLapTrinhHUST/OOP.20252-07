package view;

import javafx.scene.control.Tooltip;
import javafx.util.Duration;
import java.io.InputStream;
import java.util.function.Consumer;
import java.lang.reflect.Method;

import circuit.objects.components.impedant.Component;
import circuit.objects.components.interfaces.PowerSource;
import circuit.objects.components.interfaces.Switch;
import circuit.objects.components.interfaces.TerminalTag;
import circuit.objects.components.other.Terminal;
import circuit.objects.components.switches.TwoWaySwitch;
import circuit.objects.components.meter.AmpereMeter;
import circuit.objects.components.meter.Oscilloscope;
import circuit.objects.components.meter.VoltageMeter;
import circuit.objects.components.diode.LED;
import controller.ComponentBlueprint;
import javafx.scene.Cursor;
import javafx.scene.Group;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import static javafx.scene.input.MouseEvent.MOUSE_CLICKED;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.transform.Rotate;
import javafx.scene.shape.Polyline;
import javafx.scene.text.Text;
import java.util.LinkedList;

public class VisualComponent extends Group {

    private ImageView imageView;
    private TerminalTag backendComponent;

    private Circle terminalOne;
    private Circle terminalTwo;
    private Rectangle stateIndicator; // Visual indicator for switch state
    private Text meterText; // For displaying meter values
    private Polyline waveformLine; // For oscilloscope
    private Text infoText; // For oscilloscope frequency/phase

    private double mouseAnchorX;
    private double mouseAnchorY;
    private Rotate rotateTransform;

    private Consumer<VisualComponent> onDoubleClicked;

    private ComponentBlueprint blueprint;

    public VisualComponent(ComponentBlueprint blueprint, Image sprite, TerminalTag backendComponent, double startX,
            double startY) {
        this.blueprint = blueprint;
        this.backendComponent = backendComponent;
        // Setup the sprite Image
        this.imageView = new ImageView(sprite);
        this.imageView.setFitWidth(60);
        this.imageView.setPreserveRatio(true);
        // Ignore transparent pixels, so clicks only register on the visible part of the
        // sprite
        this.imageView.setPickOnBounds(false);

        // TwoWaySwitch's sprite has a lot of transparent space, so use a hitbox to make
        // it easier to click
        Rectangle hitbox = new Rectangle(0, 22, 60, 23);
        if (blueprint.hasAdornment(ExtraVisualDetail.EXTENDED_HITBOX)) {
            hitbox.setFill(Color.rgb(0, 0, 0, 0)); // change opacity to != 0 to visualize the hitbox for debugging
        }

        // Create a state indicator for switches (green=closed, red=open) for bugfixing
        this.stateIndicator = new Rectangle(2, 2, 6, 6);
        if (blueprint.hasAdornment(ExtraVisualDetail.STATE_INDICATOR)) {
            Switch switchComponent = (Switch) backendComponent;
            updateSwitchStateIndicator(switchComponent);
            this.getChildren().add(this.stateIndicator);
        }

        // Offsets are used to line up the terminals with the visual representation of
        // the component
        this.terminalOne = new Circle(blueprint.GetT1X(), blueprint.GetT1Y(), 6, Color.DARKRED);
        this.terminalOne.setStroke(Color.BLACK);
        this.terminalOne.setOnMouseEntered(e -> this.terminalOne.setCursor(Cursor.CROSSHAIR));

        this.terminalTwo = new Circle(blueprint.GetT2X(), blueprint.GetT2Y(), 6, Color.BLACK);
        this.terminalTwo.setStroke(Color.BLACK);
        this.terminalTwo.setOnMouseEntered(e -> this.terminalTwo.setCursor(Cursor.CROSSHAIR));

        if (blueprint.hasAdornment(ExtraVisualDetail.METER_SCREEN)
                || blueprint.hasAdornment(ExtraVisualDetail.OSCILLOSCOPE_SCREEN)) {

            boolean isOsc = blueprint.hasAdornment(ExtraVisualDetail.OSCILLOSCOPE_SCREEN);
            double rectWidth = isOsc ? 120 : 60;
            Rectangle meterRect = new Rectangle(0, 10, rectWidth, 40);

            if (isOsc) {
                meterRect.setFill(Color.rgb(20, 30, 20)); // dark green screen
                meterRect.setStroke(Color.DARKGRAY);
            } else {
                meterRect.setFill(Color.LIGHTCYAN);
                meterRect.setStroke(Color.DARKBLUE);
            }
            meterRect.setStrokeWidth(2);
            meterRect.setArcWidth(10);
            meterRect.setArcHeight(10);

            this.getChildren().add(meterRect);

            if (isOsc) {
                waveformLine = new Polyline();
                waveformLine.setStroke(Color.LIMEGREEN);
                waveformLine.setStrokeWidth(1.5);

                infoText = new Text();
                infoText.setX(15);
                infoText.setY(20);
                infoText.setFill(Color.LIMEGREEN);
                infoText.setStyle("-fx-font-family: monospace; -fx-font-size: 9;");

                this.getChildren().addAll(waveformLine, infoText);
            } else {
                meterText = new Text();
                if (blueprint.hasAdornment(ExtraVisualDetail.VOLTAGE_METER_TEXT)) {
                    meterText.setText("0.00 V");
                } else if (blueprint.hasAdornment(ExtraVisualDetail.AMPERE_METER_TEXT)) {
                    meterText.setText("0.00 A");
                }
                meterText.setX(12);
                meterText.setY(35);
                meterText.setStyle("-fx-font-family: monospace; -fx-font-weight: bold; -fx-font-size: 13;");
                this.getChildren().add(meterText);
            }

            this.getChildren().addAll(this.terminalOne, this.terminalTwo);
        } else {
            this.getChildren().addAll(this.imageView, this.terminalOne, this.terminalTwo);
        }

        this.setLayoutX(startX);
        this.setLayoutY(startY);

        makeDraggable();
        makeRotatable();

        if (blueprint.hasAdornment(ExtraVisualDetail.SWITCH_CLICKABLE)) {
            makeSwitchClickable();
        }

        setupTooltip();
        resetVisualState();
    }

    private void setupTooltip() {
        Tooltip tooltip = new Tooltip();
        tooltip.setShowDelay(Duration.millis(300));

        this.setOnMouseEntered(e -> {
            if (e.getTarget() instanceof Circle) {
                return;
            }
            this.setCursor(Cursor.HAND);

            // Build info string
            StringBuilder info = new StringBuilder();
            info.append(backendComponent.getClass().getSimpleName()).append("\n");

            // Iterate over getters via reflection
            for (Method method : backendComponent.getClass().getMethods()) {
                if (method.getName().startsWith("get") && method.getParameterCount() == 0) {
                    Class<?> returnType = method.getReturnType();
                    if (returnType == double.class || returnType == int.class) {
                        String propertyName = method.getName().substring(3);
                        try {
                            info.append(propertyName).append(": ").append(method.invoke(backendComponent)).append("\n");
                        } catch (Exception ex) {
                            // ignore
                        }
                    }
                }
            }
            tooltip.setText(info.toString().trim());
        });

        this.setOnMouseExited(e -> {
            this.setCursor(Cursor.DEFAULT);
        });

        Tooltip.install(this, tooltip);
    }

    public void makeRotatable() {
        // Allow this node to receive key events
        this.setFocusTraversable(true);

        // Create and add a Rotate transform that we'll update when rotating
        rotateTransform = new Rotate(0, 0, 0);
        this.getTransforms().add(rotateTransform);

        // Update pivot when terminal coordinates change
        // (ob) represents the Observable source that merely signals that the property
        // has become invalid or changed value
        // we don't need it but the listener requires it as a parameter
        if (terminalOne != null && terminalTwo != null) {
            terminalOne.centerXProperty().addListener((ob) -> updatePivot());
            terminalOne.centerYProperty().addListener((ob) -> updatePivot());
            terminalTwo.centerXProperty().addListener((ob) -> updatePivot());
            terminalTwo.centerYProperty().addListener((ob) -> updatePivot());
        }

        this.addEventHandler(MOUSE_CLICKED, e -> {
            if (e.getTarget() instanceof Circle)
                return;
            this.requestFocus();

            // Fire our callback on double-click
            if (e.getClickCount() == 2 && onDoubleClicked != null) {
                onDoubleClicked.accept(this);
                e.consume();
            }
        });

        this.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.R) {
                double newAngle = (rotateTransform.getAngle() + 45) % 360;
                rotateTransform.setAngle(newAngle);
                event.consume();
            } else if (event.getCode() == KeyCode.DELETE || event.getCode() == KeyCode.BACK_SPACE) {
                if (onDeleted != null) {
                    onDeleted.accept(this);
                }
                event.consume();
            }
        });
    }

    private void updatePivot() {
        if (terminalOne != null && terminalTwo != null) {
            double pivotX = (terminalOne.getCenterX() + terminalTwo.getCenterX()) / 2.0;
            double pivotY = (terminalOne.getCenterY() + terminalTwo.getCenterY()) / 2.0;
            rotateTransform.setPivotX(pivotX);
            rotateTransform.setPivotY(pivotY);
        }
    }

    private void makeDraggable() {
        this.setOnMouseEntered(e -> this.setCursor(Cursor.HAND));
        this.setOnMouseExited(e -> this.setCursor(Cursor.DEFAULT));

        this.setOnMousePressed(event -> {
            // If the user clicked a terminal, don't drag
            if (event.getTarget() instanceof Circle) {
                return;
            }

            // Capture the exact mouse click offset relative to the component's top-left origin
            mouseAnchorX = event.getSceneX() - this.getLayoutX();
            mouseAnchorY = event.getSceneY() - this.getLayoutY();
            this.toFront();
        });

        this.setOnMouseDragged(event -> {
            // If the drag started on a terminal, don't drag
            if (event.getTarget() instanceof Circle) {
                return;
            }

            this.setLayoutX(event.getSceneX() - mouseAnchorX);
            this.setLayoutY(event.getSceneY() - mouseAnchorY);
        });
    }

    public TerminalTag getBackendComponent() {
        return backendComponent;
    }

    public Circle getVisualTerminal1() {
        return terminalOne;
    }

    public Circle getVisualTerminal2() {
        return terminalTwo;
    }

    public Terminal getBackendTerminal1() {
        if (backendComponent instanceof PowerSource) {
            return ((PowerSource) backendComponent).getPositiveTerminal();
        } else if (backendComponent instanceof Component) {
            return ((Component) backendComponent).getTerminalOne();
        }
        return null;
    }

    public Terminal getBackendTerminal2() {
        if (backendComponent instanceof PowerSource) {
            return ((PowerSource) backendComponent).getNegativeTerminal();
        } else if (backendComponent instanceof Component) {
            return ((Component) backendComponent).getTerminalTwo();
        }
        return null;
    }

    public void makeSwitchClickable() {
        // Use addEventHandler to prevent overwriting the focus/double-click logic
        this.addEventHandler(MOUSE_CLICKED, e -> {
            if (e.getTarget() == terminalOne || e.getTarget() == terminalTwo) {
                return;
            }

            // Only toggle on a single click to avoid double-toggling on a double-click
            if (e.getClickCount() == 1) {
                boolean newSwitchState = ((Switch) backendComponent).turnSwitch();
                String spritePath = ((Switch) backendComponent).getCurrentSpritePath();
                Image sprite = loadSprite(spritePath);
                if (sprite != null) {
                    this.imageView.setImage(sprite);
                }
                // Visual indicator for bugfixing
                updateSwitchStateIndicator((Switch) backendComponent);
                System.out.println("Switch toggled: closed=" + newSwitchState);
            }
        });
    }

    private void updateSwitchStateIndicator(Switch switchComponent) {
        if (switchComponent.isClosed()) {
            stateIndicator.setFill(Color.GREEN);
        } else {
            stateIndicator.setFill(Color.RED);
        }
    }

    public Image loadSprite(String path) {
        try (InputStream imageStream = getClass().getResourceAsStream(path)) {
            if (imageStream == null) {
                System.err.println("Error: Sprite not found: " + path);
                return null;
            }
            return new Image(imageStream);
        } catch (Exception e) {
            System.err.println("Error reading sprite: " + e.getMessage());
            return null;
        }
    }

    private Consumer<VisualComponent> onDeleted;

    public void setOnDeleted(Consumer<VisualComponent> handler) {
        this.onDeleted = handler;
    }

    public void setOnDoubleClicked(Consumer<VisualComponent> handler) {
        this.onDoubleClicked = handler;
    }

    public void updateVisualState() {
        if (blueprint.hasAdornment(ExtraVisualDetail.LED_LIGHT)) {
            LED led = (LED) backendComponent;
            if (led.isOn()) {
                this.imageView.setOpacity(1.0);
            } else {
                this.imageView.setOpacity(0.3);
            }
        } else if (blueprint.hasAdornment(ExtraVisualDetail.VOLTAGE_METER_TEXT)) {
            double v = ((VoltageMeter) backendComponent).getVoltage();
            meterText.setText(String.format("%.2f V", v));
        } else if (blueprint.hasAdornment(ExtraVisualDetail.AMPERE_METER_TEXT)) {
            double i = ((AmpereMeter) backendComponent).getCurrent();
            meterText.setText(String.format("%.2f A", i));
        } else if (blueprint.hasAdornment(ExtraVisualDetail.OSCILLOSCOPE_SCREEN)) {
            Oscilloscope osc = (Oscilloscope) backendComponent;
            LinkedList<Component.DataPoint> hist = osc.getHistory();

            if (hist.size() > 1) {
                double minV = Double.MAX_VALUE;
                double maxV = -Double.MAX_VALUE;
                for (Component.DataPoint dp : hist) {
                    if (dp.voltage < minV)
                        minV = dp.voltage;
                    if (dp.voltage > maxV)
                        maxV = dp.voltage;
                }

                double range = maxV - minV;
                if (range < 0.001)
                    range = 0.001;
                double paddedMin = minV - range * 0.1;
                double paddedMax = maxV + range * 0.1;
                double newRange = paddedMax - paddedMin;

                waveformLine.getPoints().clear();

                double width = 120.0;
                double height = 40.0;
                double startY = 10.0;

                double firstTime = hist.getFirst().time;
                double lastTime = hist.getLast().time;
                double timeRange = lastTime - firstTime;
                if (timeRange <= 0)
                    timeRange = 1;

                double f = osc.getEstimatedFrequency();
                if (f > 0) {
                    double period = 1.0 / f;
                    // Sync to the global simulation clock to visualize phase perfectly!
                    firstTime = Math.ceil(hist.getFirst().time / period) * period;
                    timeRange = period * 1.25; // exactly 1.25 periods to see a bit past the end
                }

                for (Component.DataPoint dp : hist) {
                    if (dp.time < firstTime)
                        continue;
                    if (dp.time > firstTime + timeRange)
                        break;

                    double x = ((dp.time - firstTime) / timeRange) * width;
                    double y = startY + height - (((dp.voltage - paddedMin) / newRange) * height);
                    waveformLine.getPoints().addAll(x, y);
                }

                if (f > 0) {
                    infoText.setText(String.format("f:%.1fHz Phase:%.0f deg", f, osc.getEstimatedPhase()));
                } else {
                    infoText.setText("DC / No Sync");
                }
            }
        }
    }

    public void resetVisualState() {
        if (blueprint.hasAdornment(ExtraVisualDetail.LED_LIGHT)) {
            this.imageView.setOpacity(0.3);
        } else {
            this.imageView.setOpacity(1.0);
        }

        if (blueprint.hasAdornment(ExtraVisualDetail.VOLTAGE_METER_TEXT)) {
            meterText.setText("0.00 V");
        } else if (blueprint.hasAdornment(ExtraVisualDetail.AMPERE_METER_TEXT)) {
            meterText.setText("0.00 A");
        } else if (blueprint.hasAdornment(ExtraVisualDetail.OSCILLOSCOPE_SCREEN)) {
            waveformLine.getPoints().clear();
            infoText.setText("");
        }
    }
}