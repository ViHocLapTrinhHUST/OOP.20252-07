package circuit.objects.components.impedant;

import circuit.objects.components.other.Terminal;
import circuit.objects.components.interfaces.BasicImpedantComponentOperations;
import java.util.LinkedList;
import java.util.ArrayList;

public abstract class Component implements BasicImpedantComponentOperations {

    public static class DataPoint {
        public double time;
        public double voltage;

        public DataPoint(double time, double voltage) {
            this.time = time;
            this.voltage = voltage;
        }
    }

    private LinkedList<DataPoint> history = new LinkedList<>();
    private double simulatedTime = 0;

    public enum FailureMode {
        OPEN, SHORT
    }

    protected double currentLimit;
    protected boolean isBroken;
    protected FailureMode failureMode;
    protected double resistance;
    protected double idealResistance;
    protected double voltage;
    protected double current;

    protected Terminal terminalOne;
    protected Terminal terminalTwo;

    protected Component(double resistance, double currentLimit, FailureMode failureMode) {

        if (resistance < 0)
            throw new IllegalArgumentException("Resistance must not be negative!");

        if (resistance == 0 && this instanceof Resistor) {
            throw new IllegalArgumentException("Resistor resistance must be greater than 0!");
        }

        if (currentLimit <= 0)
            throw new IllegalArgumentException("Current limit must not be negative!");

        this.idealResistance = resistance;
        this.resistance = resistance;
        this.currentLimit = currentLimit;
        this.failureMode = failureMode;
        terminalOne = new Terminal(this);
        terminalTwo = new Terminal(this);

        this.voltage = 0;
        this.current = 0;

        terminalOne.setInternallyConnectedTerminal(terminalTwo);
        terminalTwo.setInternallyConnectedTerminal(terminalOne);
    }

    protected Component(double resistance, double currentLimit) {
        this(resistance, currentLimit, FailureMode.OPEN);
    }

    @Override
    public double getResistance() {
        return resistance;
    };

    @Override
    public double getVoltage() {
        return voltage;
    };

    @Override
    public double getCurrent() {
        return current;
    };

    @Override
    public void setVoltage(double voltage) {
        this.voltage = voltage;
    }

    public void setCurrent(double current) {
        this.current = current;
    }

    public void updateCurrent(double deltaTime) {
        if (isBroken) {
            if (failureMode == FailureMode.OPEN) {
                this.current = voltage / 1e9;
            } else {
                this.current = voltage / 1e-9;
            }
        } else if (resistance != 0) {
            this.current = voltage / resistance;
        }
        updateSignalHistory(deltaTime);
    }

    protected void updateSignalHistory(double deltaTime) {
        history.add(new DataPoint(simulatedTime, voltage));
        simulatedTime += deltaTime;
        if (history.size() > 1000) {
            history.removeFirst();
        }
    }

    public LinkedList<DataPoint> getHistory() {
        return history;
    }

    // Analyzes historical voltage data points to estimate AC frequency by finding zero-crossing intervals
    public double getEstimatedFrequency() {
        if (history.size() < 2)
            return 0;

        double sum = 0;
        for (DataPoint dp : history) {
            sum += dp.voltage;
        }
        double dcOffset = sum / history.size();

        int posCrossings = 0;
        double firstPosCrossing = -1;
        double lastPosCrossing = -1;
        boolean wasPositive = (history.getFirst().voltage - dcOffset) > 0;
        DataPoint prevDp = history.getFirst();

        for (DataPoint dp : history) {
            double currV = dp.voltage - dcOffset;
            boolean isPositive = currV > 0;
            if (isPositive && !wasPositive) {
                posCrossings++;
                double prevV = prevDp.voltage - dcOffset;
                double t_ratio = -prevV / (currV - prevV);
                double crossingTime = prevDp.time + t_ratio * (dp.time - prevDp.time);
                
                if (firstPosCrossing < 0)
                    firstPosCrossing = crossingTime;
                lastPosCrossing = crossingTime;
            }
            wasPositive = isPositive;
            prevDp = dp;
        }

        if (posCrossings >= 2) {
            double totalTime = lastPosCrossing - firstPosCrossing;
            double periods = posCrossings - 1;
            if (totalTime > 0) {
                double f = periods / totalTime;
                return Math.round(f * 10.0) / 10.0;
            }
        }
        return 0;
    }

    // Calculates the phase shift based on the estimated frequency and the timing of the last positive zero-crossing
    public double getEstimatedPhase() {
        if (history.size() < 2) return 0;
        double f = getEstimatedFrequency();
        if (f <= 0) return 0;
        
        double sum = 0;
        for (DataPoint dp : history) {
            sum += dp.voltage;
        }
        double dcOffset = sum / history.size();
        
        double lastPosCrossing = -1;
        boolean wasPositive = (history.getFirst().voltage - dcOffset) > 0;
        DataPoint prevDp = history.getFirst();
        for (DataPoint dp : history) {
            double currV = dp.voltage - dcOffset;
            boolean isPositive = currV > 0;
            if (isPositive && !wasPositive) {
                double prevV = prevDp.voltage - dcOffset;
                double t_ratio = -prevV / (currV - prevV);
                lastPosCrossing = prevDp.time + t_ratio * (dp.time - prevDp.time);
            }
            wasPositive = isPositive;
            prevDp = dp;
        }
        
        if (lastPosCrossing < 0) return 0;
        
        double phase = -360.0 * (f * lastPosCrossing);
        phase = phase % 360.0;
        if (phase <= -180) phase += 360.0;
        if (phase > 180) phase -= 360.0;
        
        return phase;
    }

    public Terminal getTerminalOne() {
        return terminalOne;
    }

    public Terminal getTerminalTwo() {
        return terminalTwo;
    }

    @Override
    public boolean checkShortCircuit() {
        return Math.abs(current) > currentLimit + 1e-6;
    }

    @Override
    public double getCurrentLimit() {
        return currentLimit;
    }

    public void setCurrentLimit(double currentLimit) {
        this.currentLimit = currentLimit;
    }

    @Override
    public ArrayList<Terminal> getTerminals() {
        ArrayList<Terminal> terminals = new ArrayList<>();
        terminals.add(terminalOne);
        terminals.add(terminalTwo);
        return terminals;
    }

    public void setResistance(double resistance) {
        if (resistance < 0)
            throw new IllegalArgumentException("Resistance must not be negative!");

        if (resistance == 0 && this instanceof Resistor) {
            throw new IllegalArgumentException("Resistor resistance must be greater than 0!");
        }
        this.resistance = resistance;
    }

    public boolean isBroken() {
        return isBroken;
    }

    public FailureMode getFailureMode() {
        return failureMode;
    }

    public void broken() {
        isBroken = true;
    }

    public void reset() {
        isBroken = false;
        current = 0;
        voltage = 0;
    }

    public Terminal getTerminalByName(String name) {
        ArrayList<Terminal> terminals = getTerminals();
        switch (name) {
            case "terminal1":
                return terminals.get(0);
            case "terminal2":
                return terminals.get(1);
            default:
                throw new IllegalArgumentException(
                        getClass().getSimpleName() + " has no terminal named '" + name + "'");
        }
    }
}
