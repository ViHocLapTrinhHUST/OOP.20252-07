package circuit.objects.components.meter;

import circuit.objects.components.impedant.Resistor;
import circuit.objects.components.interfaces.HasCustomHitbox;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;

public class Oscilloscope extends Resistor implements HasCustomHitbox {

    private Shape hitboxShape = new Rectangle(0, 2, 120, 60);

    public Oscilloscope() {
        super(1e9, Double.MAX_VALUE);
    }

    @Override
    public Shape getHitboxShape() {
        return hitboxShape;
    }
}
