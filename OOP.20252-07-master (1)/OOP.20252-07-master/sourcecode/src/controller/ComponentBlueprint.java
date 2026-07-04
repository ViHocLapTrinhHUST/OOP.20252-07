package controller;

import java.util.function.Supplier;

import Constants.SpritePath;
import circuit.objects.components.diode.Diode;
import circuit.objects.components.diode.LED;
import circuit.objects.components.impedant.Capacitor;
import circuit.objects.components.impedant.Inductor;
import circuit.objects.components.impedant.Resistor;
import circuit.objects.components.interfaces.TerminalTag;
import circuit.objects.components.meter.AmpereMeter;
import circuit.objects.components.meter.VoltageMeter;
import circuit.objects.components.power_source.AC;
import circuit.objects.components.power_source.DC;
import circuit.objects.components.switches.ThreeWaySwitch;
import circuit.objects.components.switches.TwoWaySwitch;
import circuit.objects.components.meter.Oscilloscope;
import view.ExtraVisualDetail;
import java.util.EnumSet;
import java.util.Arrays;

public enum ComponentBlueprint {

    DC(SpritePath.DC, DC.class, "Battery (DC)", () -> new DC(9.0f),
            65.0, 29.0, -5.0, 29.0),

    AC(SpritePath.AC, AC.class, "AC Source", () -> new AC(9.0f, 60.0f, 0.0f),
            2.0, 29.0, 58.0, 29.0),

    RESISTOR(SpritePath.RESISTOR, Resistor.class, "Resistor", () -> new Resistor(100.0f, 5.0f),
            3.0, 41.0, 57.0, 41.0),

    CAPACITOR(SpritePath.CAPACITOR, Capacitor.class, "Capacitor", () -> new Capacitor(0.001f, 5.0f),
            24.0, 48.0, 34.0, 52.0),

    INDUCTOR(SpritePath.INDUCTOR, Inductor.class, "Inductor", () -> new Inductor(0.01f, 5.0f),
            9.0, 44.0, 51.0, 44.0),

    DIODE(SpritePath.DIODE, Diode.class, "Diode", () -> new Diode(0.7f, 50.0f, 1.0f),
            -5.0, 30.0, 60.0, 30.0),

    LED(SpritePath.LED, LED.class, "LED", () -> new LED(2.0f, 5.0f, 0.02f),
            36.0, 50.0, 24.0, 45.0, ExtraVisualDetail.LED_LIGHT),

    TWO_WAY_SWITCH(SpritePath.TwoWaySwitch_OPEN, TwoWaySwitch.class, "Two-Way Switch", TwoWaySwitch::new,
            0.0, 32.0, 60.0, 32.0, ExtraVisualDetail.EXTENDED_HITBOX, ExtraVisualDetail.STATE_INDICATOR,
            ExtraVisualDetail.SWITCH_CLICKABLE),

    // TODO: Add a different sprite and adjust offsets for 3-way switch
    THREE_WAY_SWITCH(SpritePath.ThreeWaySwitch_OPEN, ThreeWaySwitch.class, "Three-Way Switch", ThreeWaySwitch::new,
            -5.0, 20.0, 65.0, 20.0, ExtraVisualDetail.STATE_INDICATOR, ExtraVisualDetail.SWITCH_CLICKABLE),

    VOLTAGEMETER(SpritePath.VOLTAGEMETER, VoltageMeter.class, "Voltage Meter", VoltageMeter::new,
            4.0, 15.0, 56.0, 15.0, ExtraVisualDetail.METER_SCREEN, ExtraVisualDetail.VOLTAGE_METER_TEXT),

    AMPEREMETER(SpritePath.AMPEREMETER, AmpereMeter.class, "Ampere Meter", AmpereMeter::new,
            5.0, 5.0, 55.0, 5.0, ExtraVisualDetail.METER_SCREEN, ExtraVisualDetail.AMPERE_METER_TEXT),

    OSCILLOSCOPE(SpritePath.OSCILLOSCOPE, Oscilloscope.class, "Oscilloscope", Oscilloscope::new,
            5.0, 30.0, 115.0, 30.0, ExtraVisualDetail.OSCILLOSCOPE_SCREEN);

    private final String spritePath;
    private final Class<?> backendClass;
    private final String friendlyName;
    private final Supplier<TerminalTag> backendSupplier;
    private final double t1X, t1Y, t2X, t2Y;
    private final EnumSet<ExtraVisualDetail> adornments;

    ComponentBlueprint(String spritePath, Class<?> backendClass, String friendlyName,
            Supplier<TerminalTag> backendSupplier, double t1X, double t1Y, double t2X, double t2Y,
            ExtraVisualDetail... adornments) {
        this.spritePath = spritePath;
        this.backendClass = backendClass;
        this.friendlyName = friendlyName;
        this.backendSupplier = backendSupplier;
        this.t1X = t1X;
        this.t1Y = t1Y;
        this.t2X = t2X;
        this.t2Y = t2Y;
        this.adornments = adornments.length > 0 ? EnumSet.copyOf(Arrays.asList(adornments))
                : EnumSet.noneOf(ExtraVisualDetail.class);
    }

    public String GetSpritePath() {
        return spritePath;
    }

    public Class<?> GetBackendClass() {
        return backendClass;
    }

    public String GetFriendlyName() {
        return friendlyName;
    }

    public TerminalTag CreateBackendComponent() {
        return backendSupplier.get();
    }

    public double GetT1X() {
        return t1X;
    }

    public double GetT1Y() {
        return t1Y;
    }

    public double GetT2X() {
        return t2X;
    }

    public double GetT2Y() {
        return t2Y;
    }

    public static ComponentBlueprint fromClass(Class<?> cls) {
        for (ComponentBlueprint bp : values()) {
            if (bp.GetBackendClass().equals(cls)) {
                return bp;
            }
        }
        return null;
    }

    public boolean hasAdornment(ExtraVisualDetail adornment) {
        return adornments.contains(adornment);
    }
}