package circuit.objects.components.interfaces;

import java.util.ArrayList;
import circuit.objects.components.other.Terminal;

public interface TerminalTag {

    public double getCurrentLimit();

    // TODO: implement texture update for components capable of short-circuiting
    public boolean checkShortCircuit();

    public ArrayList<Terminal> getTerminals();

    public Terminal getTerminalByName(String name);

    public void reset();
}