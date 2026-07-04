package circuit.objects.components.interfaces;

import circuit.objects.components.other.Terminal;

public interface PowerSource extends TerminalTag {

    public double getVoltage();

    public void updateVoltage(double deltaTime);

    public Terminal getPositiveTerminal();

    public Terminal getNegativeTerminal();

    public double getCurrent();

    public void setCurrent(double current);
}
