package circuit.objects.components.power_source;

import circuit.objects.components.other.Terminal;
import circuit.objects.components.interfaces.PowerSource;
import java.util.ArrayList;

class IdealDC implements PowerSource {

    private double voltage;
    private double current;

    private final Terminal positiveTerminal;
    private final Terminal negativeTerminal;

    public IdealDC(double voltage) {
        this.voltage = voltage;
        this.positiveTerminal = new Terminal(this);
        this.negativeTerminal = new Terminal(this);

        positiveTerminal.setInternallyConnectedTerminal(negativeTerminal);
        negativeTerminal.setInternallyConnectedTerminal(positiveTerminal);
    }

    public double getVoltage() {
        return voltage;
    }

    public void setVoltage(double voltage) {
        this.voltage = voltage;
    }

    public void updateVoltage(double time) {
        // IdealDC does not change with time
    }

    @Override
    public void reset() {
        // IdealDC maintains its internal state.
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
