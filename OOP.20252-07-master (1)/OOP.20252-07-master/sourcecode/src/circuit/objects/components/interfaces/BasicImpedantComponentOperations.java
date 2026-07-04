package circuit.objects.components.interfaces;

public interface BasicImpedantComponentOperations extends TerminalTag {

    public double getResistance();

    public double getVoltage();

    public double getCurrent();

    public void setVoltage(double voltage);
}
