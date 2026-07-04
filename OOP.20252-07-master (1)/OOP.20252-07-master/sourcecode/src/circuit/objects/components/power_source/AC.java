package circuit.objects.components.power_source;

import java.util.ArrayList;

import circuit.objects.components.impedant.Resistor;
import circuit.objects.components.interfaces.Composite;
import circuit.objects.components.interfaces.HasCustomHitbox;
import circuit.objects.components.interfaces.PowerSource;
import circuit.objects.components.interfaces.TerminalTag;
import circuit.objects.components.other.Connection;
import circuit.objects.components.other.Terminal;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Shape;

public class AC implements PowerSource, Composite, HasCustomHitbox {

    private IdealAC idealAC;
    private Resistor internalResistor;
    private Shape hitboxShape;

    public AC(double maxVoltage, double frequency, double phase) {
        this.idealAC = new IdealAC(maxVoltage, frequency, phase);
        this.internalResistor = new Resistor(1e-6f, 11f);
        this.hitboxShape = new Circle(30, 30, 28);

        new Connection(idealAC.getPositiveTerminal(), internalResistor.getTerminalTwo());
    }

    @Override
    public Shape getHitboxShape() {
        return hitboxShape;
    }
    @Override
    public double getVoltage() {
        return idealAC.getVoltage();
    }

    @Override
    public void reset() {
        idealAC.reset();
        internalResistor.reset();
    }

    @Override
    public void updateVoltage(double time) {
        idealAC.updateVoltage(time);
    }

    public double getMaxVoltage() {
        return idealAC.getMaxVoltage();
    }

    public void setMaxVoltage(double maxVoltage) {
        idealAC.setMaxVoltage(maxVoltage);
    }

    public double getFrequency() {
        return idealAC.getFrequency();
    }

    public void setFrequency(double frequency) {
        idealAC.setFrequency(frequency);
    }

    public double getPhase() {
        return idealAC.getPhase();
    }

    public void setPhase(double phase) {
        idealAC.setPhase(phase);
    }

    @Override
    public Terminal getPositiveTerminal() {
        return internalResistor.getTerminalOne();
    }

    @Override
    public Terminal getNegativeTerminal() {
        return idealAC.getNegativeTerminal();
    }

    @Override
    public void setCurrent(double current) {
        internalResistor.setCurrent(current);
        idealAC.setCurrent(current);
    }

    @Override
    public double getCurrent() {
        return idealAC.getCurrent();
    }

    @Override
    public double getCurrentLimit() {
        return internalResistor.getCurrentLimit();
    }

    public void setCurrentLimit(double limit) {
        internalResistor.setCurrentLimit(limit);
    }

    @Override
    public boolean checkShortCircuit() {
        return false;
    }

    @Override
    public ArrayList<Terminal> getTerminals() {
        ArrayList<Terminal> terminals = new ArrayList<>();
        terminals.add(getPositiveTerminal());
        terminals.add(getNegativeTerminal());
        return terminals;
    }

    @Override
    public ArrayList<TerminalTag> getComponents() {
        ArrayList<TerminalTag> components = new ArrayList<>();
        components.add(idealAC);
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
