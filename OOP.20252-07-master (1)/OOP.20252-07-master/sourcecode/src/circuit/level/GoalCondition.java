package circuit.level;

import java.util.function.Predicate;

import circuit.objects.components.diode.Diode;
import circuit.objects.components.impedant.Component;
import circuit.objects.components.interfaces.BasicImpedantComponentOperations;
import circuit.objects.components.interfaces.PowerSource;
import circuit.objects.components.interfaces.TerminalTag;

public class GoalCondition {

    public enum ConditionType {
        VOLTAGE_EQUALS,
        CURRENT_EQUALS,
        DIODE_ON,
        DIODE_OFF,
        NOT_BROKEN,
        FREQUENCY_EQUALS
    }

    // Floating-point precision error margin for matching simulation physics calculations
    private static final double DEFAULT_TOLERANCE = 0.01;

    private final ConditionType type;
    private final double targetValue;
    private final double tolerance;
    private final Predicate<TerminalTag> checker;

    private GoalCondition(ConditionType type, double targetValue, double tolerance, Predicate<TerminalTag> checker) {
        this.type = type;
        this.targetValue = targetValue;
        this.tolerance = tolerance;
        this.checker = checker;
    }

    public static GoalCondition voltageEquals(double targetVoltage) {
        return voltageEquals(targetVoltage, DEFAULT_TOLERANCE);
    }

    public static GoalCondition voltageEquals(double targetVoltage, double tolerance) {
        return new GoalCondition(ConditionType.VOLTAGE_EQUALS, targetVoltage, tolerance,
                component -> checkVoltage(component, targetVoltage, tolerance));
    }

    public static GoalCondition currentEquals(double targetCurrent) {
        return currentEquals(targetCurrent, DEFAULT_TOLERANCE);
    }

    public static GoalCondition currentEquals(double targetCurrent, double tolerance) {
        return new GoalCondition(ConditionType.CURRENT_EQUALS, targetCurrent, tolerance,
                component -> checkCurrent(component, targetCurrent, tolerance));
    }

    public static GoalCondition diodeOn() {
        return new GoalCondition(ConditionType.DIODE_ON, 0, 0,
                component -> checkDiode(component, true));
    }

    public static GoalCondition diodeOff() {
        return new GoalCondition(ConditionType.DIODE_OFF, 0, 0,
                component -> checkDiode(component, false));
    }

    public static GoalCondition frequencyEquals(double targetFrequency) {
        return frequencyEquals(targetFrequency, DEFAULT_TOLERANCE);
    }

    public static GoalCondition frequencyEquals(double targetFrequency, double tolerance) {
        return new GoalCondition(ConditionType.FREQUENCY_EQUALS, targetFrequency, tolerance,
                component -> checkFrequency(component, targetFrequency, tolerance));
    }

    public static GoalCondition notBroken() {
        return new GoalCondition(ConditionType.NOT_BROKEN, 0, 0,
                component -> checkNotBroken(component));
    }

    public boolean isSatisfied(TerminalTag component) {
        return checker.test(component);
    }

    private static boolean checkVoltage(TerminalTag component, double targetValue, double tolerance) {

        if (component instanceof Component && ((Component) component).isBroken()) {
            return false;
        }

        if (component instanceof BasicImpedantComponentOperations) {
            double voltage = ((BasicImpedantComponentOperations) component).getVoltage();
            return Math.abs(Math.abs(voltage) - Math.abs(targetValue)) <= tolerance;
        } else if (component instanceof PowerSource) {
            double voltage = ((PowerSource) component).getVoltage();
            return Math.abs(Math.abs(voltage) - Math.abs(targetValue)) <= tolerance;
        }
        throw new IllegalArgumentException(
                "VOLTAGE_EQUALS condition cannot be applied to component of type "
                        + component.getClass().getSimpleName());
    }

    private static boolean checkCurrent(TerminalTag component, double targetValue, double tolerance) {

        if (component instanceof Component && ((Component) component).isBroken()) {
            return false;
        }

        if (component instanceof BasicImpedantComponentOperations) {
            double current = ((BasicImpedantComponentOperations) component).getCurrent();
            return Math.abs(Math.abs(current) - Math.abs(targetValue)) <= tolerance;
        } else if (component instanceof PowerSource) {
            double current = ((PowerSource) component).getCurrent();
            return Math.abs(Math.abs(current) - Math.abs(targetValue)) <= tolerance;
        }
        throw new IllegalArgumentException(
                "CURRENT_EQUALS condition cannot be applied to component of type "
                        + component.getClass().getSimpleName());
    }

    private static boolean checkFrequency(TerminalTag component, double targetValue, double tolerance) {
        if (component instanceof Component) {
            double freq = ((Component) component).getEstimatedFrequency();
            return Math.abs(freq - targetValue) <= tolerance;
        }
        throw new IllegalArgumentException(
                "FREQUENCY_EQUALS condition cannot be applied to component of type "
                        + component.getClass().getSimpleName());
    }

    private static boolean checkDiode(TerminalTag component, boolean On) {

        if (component instanceof Component && ((Component) component).isBroken()) {
            return false;
        }

        if (component instanceof Diode) {
            Diode diode = (Diode) component;
            if (On) {
                // To avoid false positives on the first simulation tick when the diode
                // just turned on but hasn't calculated its stable current or short-circuited yet
                return diode.isOn() && Math.abs(diode.getCurrent()) > 0;
            } else {
                return !diode.isOn();
            }
        }
        if (On) {
            throw new IllegalArgumentException(
                    "DIODE_ON condition cannot be applied to component of type "
                            + component.getClass().getSimpleName());
        } else {
            throw new IllegalArgumentException(
                    "DIODE_OFF condition cannot be applied to component of type "
                            + component.getClass().getSimpleName());
        }
    }

    private static boolean checkNotBroken(TerminalTag component) {
        if (component instanceof Component) {
            return !((Component) component).isBroken();
        }
        return true;
    }

    public ConditionType getType() {
        return type;
    }

    public double getTargetValue() {
        return targetValue;
    }

    public double getTolerance() {
        return tolerance;
    }
}
