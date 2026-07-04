package circuit.objects.components.interfaces;

import javafx.scene.shape.Shape;

public interface HasCustomHitbox { // Some sprites have irregular texture, so we need to define a custom hitbox for them. 
    Shape hitboxShape = null;
    public Shape getHitboxShape();
    
}



