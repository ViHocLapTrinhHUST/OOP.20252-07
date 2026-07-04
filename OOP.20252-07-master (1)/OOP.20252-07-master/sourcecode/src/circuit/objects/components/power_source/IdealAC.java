package circuit.objects.components.power_source;

import circuit.objects.components.interfaces.PowerSource;
import circuit.objects.components.other.Terminal;
import java.util.ArrayList;

public class IdealAC implements PowerSource {

    private double voltage;
    private double maxVoltage;
    private double frequency;
    private double phase;
    private double current;

    private final Terminal positiveTerminal;
    private final Terminal negativeTerminal;

    IdealAC(double maxVoltage, double frequency, double phase) {

        this.maxVoltage = maxVoltage;
        this.frequency = frequency;
        this.phase = phase;
        this.positiveTerminal = new Terminal(this);
        this.negativeTerminal = new Terminal(this);

        positiveTerminal.setInternallyConnectedTerminal(negativeTerminal);
        negativeTerminal.setInternallyConnectedTerminal(positiveTerminal);
    }

    public void updateVoltage(double time) {

        this.voltage = (double) (maxVoltage * Math.sin(2 * Math.PI * frequency * time + phase));
    }

    public double getMaxVoltage() {
        return maxVoltage;
    }

    public void setMaxVoltage(double maxVoltage) {
        this.maxVoltage = maxVoltage;
    }

    public double getFrequency() {
        return frequency;
    }

    @Override
    public void reset() {
        // IdealAC maintains its internal state.
    }

    public void setFrequency(double frequency) {
        this.frequency = frequency;
    }

    public double getPhase() {
        return phase;
    }

    public void setPhase(double phase) {
        this.phase = phase;
    }

    public double getVoltage() {
        return voltage;
    }

    public Terminal getPositiveTerminal() {
        return positiveTerminal;
    }

    public Terminal getNegativeTerminal() {
        return negativeTerminal;
    }

    @Override
    public double getCurrent() {
        return current;
    }

    @Override
    public void setCurrent(double current) {
        this.current = current;
    }

    @Override
    public double getCurrentLimit() {
        return Double.MAX_VALUE;
    }

    @Override
    public boolean checkShortCircuit() {
        return false;
    }

    public ArrayList<Terminal> getTerminals() {
        ArrayList<Terminal> terminals = new ArrayList<>();
        terminals.add(positiveTerminal);
        terminals.add(negativeTerminal);
        return terminals;
    }

    @Override
    public Terminal getTerminalByName(String name) {
        ArrayList<Terminal> terminals = getTerminals();
        switch (name) {
            case "positive":
                return terminals.get(0);
            case "negative":
                return terminals.get(1);
            default:
                throw new IllegalArgumentException(
                        getClass().getSimpleName() + " has no terminal named '" + name + "'");
        }
    }
}
