package circuit.objects.components.meter;

import circuit.objects.components.power_source.DC;

public class AmpereMeter extends DC {

    public AmpereMeter() {
        super(0.0, 1e-6, Double.MAX_VALUE);
    }
}
