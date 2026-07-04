package circuit.objects.components.impedant;

public class Inductor extends Component {

    private double inductance;

    public Inductor(double inductance, double maxCurrent) {
        super(1e-9, maxCurrent, FailureMode.SHORT);
        if (inductance <= 0)
            throw new IllegalArgumentException("Inductance must be positive!");
        this.inductance = inductance;
    }

    public double getInductance() {
        return inductance;
    }

    public void setInductance(double inductance) {
        if (inductance <= 0)
            throw new IllegalArgumentException("Inductance must be positive!");
        this.inductance = inductance;
    }

    @Override
    public void updateCurrent(double deltaTime) {
        if (isBroken()) {
            super.updateCurrent(deltaTime);
            return;
        }
        // Approximates the differential equation V = L * (dI/dt) by integrating voltage over time
        this.current = this.current + (this.voltage * deltaTime) / this.inductance;
        
        if (checkShortCircuit()) {
            broken();
        }
        
        updateSignalHistory(deltaTime);
    }
}
