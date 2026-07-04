package circuit.objects.components.switches;

import Constants.SpritePath;
import circuit.objects.components.impedant.Resistor;
import circuit.objects.components.interfaces.Switch;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;

public class TwoWaySwitch extends Resistor implements Switch {
    
    private final String OPEN_SPRITE_PATH = SpritePath.TwoWaySwitch_OPEN;
    private final String CLOSED_SPRITE_PATH = SpritePath.TwoWaySwitch_CLOSED;

    private Shape hitboxShape = new Rectangle(0, 14, 60, 23);
    private boolean isClosed = false;
    private String currentSpritePath = OPEN_SPRITE_PATH;

    public TwoWaySwitch() {
        super(Double.MAX_VALUE, Double.MAX_VALUE);
        this.isClosed = false;
    }

    @Override
    public Shape getHitboxShape() {
        return hitboxShape;
    }

    @Override
    public boolean turnSwitch() {
        if (isClosed) {
            this.setResistance(Double.MAX_VALUE);
            isClosed = false;
            currentSpritePath = OPEN_SPRITE_PATH;
        } else {
            this.setResistance(1e-9);
            isClosed = true;
            currentSpritePath = CLOSED_SPRITE_PATH;
        }
        return isClosed;
    }

    public boolean isClosed() {
        return isClosed;
    }

    public String getCurrentSpritePath() {
        return currentSpritePath;
    }
}
