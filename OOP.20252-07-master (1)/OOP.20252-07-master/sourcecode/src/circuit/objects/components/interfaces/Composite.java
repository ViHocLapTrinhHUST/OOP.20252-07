package circuit.objects.components.interfaces;

import java.util.ArrayList;

public interface Composite extends TerminalTag {

    public ArrayList<TerminalTag> getComponents();
}
