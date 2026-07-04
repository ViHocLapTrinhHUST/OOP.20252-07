package circuit.objects.components.impedant;

public class Capacitor extends Component {

    private double capacitance;
    private double previousVoltage;

    public Capacitor(double capacitance, double currentLimit) {
        super(1e-9, currentLimit, FailureMode.SHORT);
        if (capacitance <= 0)
            throw new IllegalArgumentException("Capacitance must be positive!");
        this.capacitance = capacitance;
        this.previousVoltage = 0;
    }

    public double getCapacitance() {
        return capacitance;
    }

    public void setCapacitance(double capacitance) {
        if (capacitance <= 0)
            throw new IllegalArgumentException("Capacitance must be positive!");
        this.capacitance = capacitance;
    }

    @Override
    public void setVoltage(double voltage) {
        this.previousVoltage = this.voltage;
        super.setVoltage(voltage);
    }

    @Override
    public void updateCurrent(double deltaTime) {
        if (isBroken()) {
            super.updateCurrent(deltaTime);
            return;
        }
        // Approximates the differential equation I = C * (dV/dt) using backward Euler numerical integration
        this.current = this.capacitance * (voltage - previousVoltage) / deltaTime;

        if (checkShortCircuit()) {
            broken();
        }

        updateSignalHistory(deltaTime);
    }

}
