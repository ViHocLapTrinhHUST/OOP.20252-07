package circuit.objects.components.power_source;

import java.util.ArrayList;

import circuit.objects.components.impedant.Resistor;
import circuit.objects.components.interfaces.Composite;
import circuit.objects.components.interfaces.HasCustomHitbox;
import circuit.objects.components.interfaces.PowerSource;
import circuit.objects.components.interfaces.TerminalTag;
import circuit.objects.components.other.Connection;
import circuit.objects.components.other.Terminal;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;

public class DC implements Composite, PowerSource, HasCustomHitbox {

    private IdealDC idealDC;
    private Resistor internalResistor;
    private Shape hitboxShape;

    public DC(double voltage) {
        this.idealDC = new IdealDC(voltage);
        this.hitboxShape = new Rectangle(0, 15, 60, 34);

        this.internalResistor = new Resistor(1e-6, 11.0);

        new Connection(idealDC.getPositiveTerminal(), internalResistor.getTerminalTwo());
    }

    protected DC(double voltage, double resistance, double currentLimit) {
        this.idealDC = new IdealDC(voltage);
        this.hitboxShape = new Rectangle(0, 22, 60, 23);

        this.internalResistor = new Resistor(resistance, currentLimit);

        new Connection(idealDC.getPositiveTerminal(), internalResistor.getTerminalTwo());
    }

    @Override
    public Shape getHitboxShape() {
        return hitboxShape;
    }
    
    public double getVoltage() {
        return idealDC.getVoltage();
    }

    public void setVoltage(double voltage) {
        idealDC.setVoltage(voltage);
    }

    public void updateVoltage(double time) {
        idealDC.updateVoltage(time);
    }

    @Override
    public void reset() {
        idealDC.reset();
        internalResistor.reset();
    }

    public Terminal getPositiveTerminal() {
        return internalResistor.getTerminalOne();
    }

    public Terminal getNegativeTerminal() {
        return idealDC.getNegativeTerminal();
    }

    public double getCurrent() {
        return idealDC.getCurrent();
    }

    public void setCurrent(double current) {
        internalResistor.setCurrent(current);
        idealDC.setCurrent(current);
    }

    public double getCurrentLimit() {
        return internalResistor.getCurrentLimit();
    }

    public void setCurrentLimit(double limit) {
        internalResistor.setCurrentLimit(limit);
    }

    public boolean checkShortCircuit() {
        return idealDC.checkShortCircuit();
    }

    public ArrayList<Terminal> getTerminals() {
        ArrayList<Terminal> terminals = new ArrayList<>();
        terminals.add(getPositiveTerminal());
        terminals.add(getNegativeTerminal());
        return terminals;
    }

    public ArrayList<TerminalTag> getComponents() {
        ArrayList<TerminalTag> components = new ArrayList<>();
        components.add(idealDC);
        components.add(internalResistor);
        return components;
    }

    @Override
    public Terminal getTerminalByName(String name) {
        switch (name) {
            case "positive":
                return getPositiveTerminal();
            case "negative":
                return getNegativeTerminal();
            default:
                throw new IllegalArgumentException(
                        getClass().getSimpleName() + " has no terminal named '" + name + "'");
        }
    }
}
