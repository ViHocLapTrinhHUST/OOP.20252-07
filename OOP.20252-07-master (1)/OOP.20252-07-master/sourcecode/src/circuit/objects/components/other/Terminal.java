package circuit.objects.components.other;

import circuit.objects.components.interfaces.TerminalTag;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Terminal {

    private TerminalTag parent;
    private Terminal connection;
    private ArrayList<Connection> wires;
    private double voltage;

    public Terminal(TerminalTag parent) {

        this.parent = parent;
        this.wires = new ArrayList<>();
        this.voltage = 0;
    }

    public void setInternallyConnectedTerminal(Terminal terminal) {
        this.connection = terminal;
    }

    public void addExternallyConnectedWire(Connection wire) {
        this.wires.add(wire);
    }

    public void removeExternallyConnectedWire(Connection wire) {
        this.wires.remove(wire);
    }

    public boolean isInternallyConnected() {
        return connection != null;
    }

    public TerminalTag getParent() {
        return parent;
    }

    public Terminal getConnection() {
        return connection;
    }

    public List<Connection> getWires() {
        return Collections.unmodifiableList(wires);
    }

    public double getVoltage() {
        return voltage;
    }

    public void setVoltage(double voltage) {
        this.voltage = voltage;
    }
}