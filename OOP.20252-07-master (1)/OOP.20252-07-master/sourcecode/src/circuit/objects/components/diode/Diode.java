package circuit.objects.components.diode;

import circuit.objects.components.impedant.Component;
import circuit.objects.components.other.Terminal;

public class Diode extends Component {

    private boolean isOn;
    private double forwardVoltageMin;
    private double backwardVoltageMax;

    public Diode(double forwardVoltageMin, double backwardVoltageMax, double currentLimit) {
        super(1e-9, currentLimit);
        this.isOn = false;
        this.forwardVoltageMin = forwardVoltageMin;
        this.backwardVoltageMax = backwardVoltageMax;
    }

    public boolean isOn() {
        return isOn;
    }

    @Override
    public void updateCurrent(double deltaTime) {
        if (isBroken()) {
            this.current = 0;
            isOn = false;
            return;
        }

        if (voltage < -backwardVoltageMax) {
            broken();
            this.current = 0;
            return;
        }

        // Simulates the piecewise linear model of a real diode
        if (voltage >= forwardVoltageMin - 1e-6) {
            if (!isOn) {
                isOn = true;
                this.current = 0; // Wait for the next simulation tick to stabilize current to avoid infinite spikes
                return;
            }
            this.current = (voltage - forwardVoltageMin) / getResistance();

        } else {
            // Reverse biased: block current flow
            this.current = 0;
            isOn = false;
        }

        if (checkShortCircuit()) {
            broken();
            // TODO: implement short circuit actions
        }

        updateSignalHistory(deltaTime);
    }

    @Override
    public void broken() {
        isOn = false;
        isBroken = true;
    }

    @Override
    public void reset() {
        super.reset();
        isOn = false;
    }

    public double getForwardVoltageMin() {
        return forwardVoltageMin;
    }

    public void setForwardVoltageMin(double forwardVoltageMin) {
        this.forwardVoltageMin = forwardVoltageMin;
    }

    public double getBackwardVoltageMax() {
        return backwardVoltageMax;
    }

    public void setBackwardVoltageMax(double backwardVoltageMax) {
        this.backwardVoltageMax = backwardVoltageMax;
    }

    public Terminal getAnode() {
        return getTerminalOne();
    }

    public Terminal getCathode() {
        return getTerminalTwo();
    }

    @Override
    public Terminal getTerminalByName(String name) {
        switch (name) {
            case "anode":
                return getAnode();
            case "cathode":
                return getCathode();
            default:
                throw new IllegalArgumentException(
                        getClass().getSimpleName() + " has no terminal named '" + name + "'");
        }
    }
}
