package circuit.objects.components.other;

import java.util.ArrayList;

public class Connection {

    private Terminal terminal1;
    private Terminal terminal2;

    public Connection(Terminal terminal1, Terminal terminal2) {
        this.terminal1 = terminal1;
        this.terminal2 = terminal2;

        this.terminal1.addExternallyConnectedWire(this);
        this.terminal2.addExternallyConnectedWire(this);
    }

    public void disconnect() {

        terminal1.removeExternallyConnectedWire(this);
        terminal2.removeExternallyConnectedWire(this);

        terminal1 = null;
        terminal2 = null;
    }

    public Terminal getTerminal1() {
        return terminal1;
    }

    public Terminal getTerminal2() {
        return terminal2;
    }

    public ArrayList<Terminal> getTerminals() {
        ArrayList<Terminal> terminals = new ArrayList<>();
        terminals.add(terminal1);
        terminals.add(terminal2);
        return terminals;
    }
}
