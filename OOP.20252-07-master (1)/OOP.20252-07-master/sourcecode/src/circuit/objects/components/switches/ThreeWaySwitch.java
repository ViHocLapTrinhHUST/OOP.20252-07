package circuit.objects.components.switches;

import java.util.ArrayList;

import Constants.SpritePath;
import circuit.objects.components.impedant.Resistor;
import circuit.objects.components.interfaces.Composite;
import circuit.objects.components.interfaces.Switch;
import circuit.objects.components.interfaces.TerminalTag;
import circuit.objects.components.other.Connection;
import circuit.objects.components.other.Terminal;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;

public class ThreeWaySwitch implements Switch, Composite {

    private Resistor r1;
    private Resistor r2;
    private Terminal commonTerminal;
    private Shape hitboxShape;

    private final String OPEN_SPRITE_PATH = SpritePath.ThreeWaySwitch_OPEN;
    private final String CLOSED_SPRITE_PATH = SpritePath.ThreeWaySwitch_CLOSED;
    private String  currentSpritePath = CLOSED_SPRITE_PATH;
    private boolean isClosed = true;


    public ThreeWaySwitch() {
        this.r1 = new Resistor(1e-9, Double.MAX_VALUE);
        this.r2 = new Resistor(Double.MAX_VALUE, Double.MAX_VALUE);
        this.commonTerminal = new Terminal(this);
        new Connection(r1.getTerminalTwo(), commonTerminal);
        new Connection(r2.getTerminalOne(), commonTerminal);
        this.hitboxShape = new Rectangle(0, 22, 60, 23);
    }

    @Override
    public Shape getHitboxShape() {
        return hitboxShape;
    }

    @Override
    public boolean turnSwitch() {

        if (r1.getResistance() == 1e-9f) {
            r1.setResistance(Float.MAX_VALUE);
            r2.setResistance(1e-9f);
            isClosed = true;
            currentSpritePath = CLOSED_SPRITE_PATH;
            return true;
        } else {
            r1.setResistance(1e-9f);
            r2.setResistance(Float.MAX_VALUE);
            isClosed = false;
            currentSpritePath = OPEN_SPRITE_PATH;
            return false;
        }
    }

    @Override
    public double getCurrentLimit() {
        return r1.getCurrentLimit();
    }

    @Override
    public void reset() {
        r1.reset();
        r2.reset();
    }

    @Override
    public boolean checkShortCircuit() {
        return false;
    }

    public Terminal getTerminalOne() {
        return r1.getTerminalOne();
    }

    public Terminal getTerminalTwo() {
        return commonTerminal;
    }

    public Terminal getTerminalThree() {
        return r2.getTerminalTwo();
    }

    public ArrayList<Terminal> getTerminals() {
        ArrayList<Terminal> terminals = new ArrayList<>();
        terminals.add(r1.getTerminalOne());
        terminals.add(commonTerminal);
        terminals.add(r2.getTerminalTwo());
        return terminals;
    }

    @Override
    public ArrayList<TerminalTag> getComponents() {
        ArrayList<TerminalTag> components = new ArrayList<>();
        components.add(r1);
        components.add(r2);
        return components;
    }

    @Override
    public String getCurrentSpritePath() {
        return currentSpritePath;
    }

    public boolean isClosed()
    {
        return isClosed;
    }

    @Override
    public Terminal getTerminalByName(String name) {
        switch (name) {
            case "terminal1":
                return getTerminalOne();
            case "terminal2":
                return getTerminalTwo();
            case "terminal3":
                return getTerminalThree();
            default:
                throw new IllegalArgumentException(
                        getClass().getSimpleName() + " has no terminal named '" + name + "'");
        }
    }
}
