package circuit.objects.components.diode;

public class LED extends Diode {

    public LED(double forwardVoltageMin, double backwardVoltageMax, double currentLimit) {
        super(forwardVoltageMin, backwardVoltageMax, currentLimit);
    }
}
