package circuit.objects.toolbox;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.HashSet;

import circuit.objects.components.diode.Diode;
import circuit.objects.components.diode.LED;
import circuit.objects.components.impedant.Capacitor;
import circuit.objects.components.impedant.Inductor;
import circuit.objects.components.impedant.Resistor;
import circuit.objects.components.interfaces.TerminalTag;
import circuit.objects.components.power_source.AC;
import circuit.objects.components.power_source.DC;
import circuit.objects.components.switches.ThreeWaySwitch;
import circuit.objects.components.switches.TwoWaySwitch;
import controller.ComponentBlueprint;

public class Toolbox {

    private Map<Class<? extends TerminalTag>, ArrayList<TerminalTag>> components;
    private Set<Class<? extends TerminalTag>> infiniteComponents;

    public Toolbox() {
        this.components = new HashMap<>();
        this.infiniteComponents = new HashSet<>();
        this.components.put(Resistor.class, new ArrayList<>());
        this.components.put(Capacitor.class, new ArrayList<>());
        this.components.put(Inductor.class, new ArrayList<>());
        this.components.put(Diode.class, new ArrayList<>());
        this.components.put(LED.class, new ArrayList<>());
        this.components.put(AC.class, new ArrayList<>());
        this.components.put(DC.class, new ArrayList<>());
        this.components.put(ThreeWaySwitch.class, new ArrayList<>());
        this.components.put(TwoWaySwitch.class, new ArrayList<>());
    }

    private ArrayList<TerminalTag> getListFor(Class<?> cls) {
        Class<?> current = cls;
        while (current != null) {
            ArrayList<TerminalTag> list = components.get(current);
            if (list != null)
                return list;
            current = current.getSuperclass();
        }
        return null;
    }

    public void add(TerminalTag component) {
        if (infiniteComponents.contains(component.getClass())) {
            return;
        }
        ArrayList<TerminalTag> list = getListFor(component.getClass());
        if (list != null) {
            list.add(component);
        } else {
            System.out.println("Unsupported component type: " + component.getClass().getSimpleName());
        }
    }

    public boolean remove(TerminalTag component) {
        if (infiniteComponents.contains(component.getClass())) {
            return true;
        }
        ArrayList<TerminalTag> list = getListFor(component.getClass());
        boolean removed = (list != null) && list.remove(component);
        if (!removed)
            System.out.println("Component " + component.toString() + " is not in the toolbox");
        return removed;
    }

    public void setInfinite(Class<? extends TerminalTag> componentClass) {
        infiniteComponents.add(componentClass);
    }

    public int getNumberOfComponents(Class<?> cls) {
        if (infiniteComponents.contains(cls)) {
            return -1;
        }
        ArrayList<TerminalTag> list = components.get(cls);
        return (list != null) ? list.size() : -1;
    }

    public Map<Class<?>, Integer> getComponentCounts() {
        Map<Class<?>, Integer> counts = new HashMap<>();
        for (Map.Entry<Class<? extends TerminalTag>, ArrayList<TerminalTag>> entry : components.entrySet()) {
            counts.put(entry.getKey(), entry.getValue().size());
        }
        for (Class<? extends TerminalTag> cls : infiniteComponents) {
            counts.put(cls, -1);
        }
        return counts;
    }

    // Return (but do not remove) a component instance matching the requested class, or null if none available
    public TerminalTag peek(Class<?> cls) {
        if (infiniteComponents.contains(cls)) {
            ComponentBlueprint blueprint = ComponentBlueprint.fromClass(cls);
            return blueprint != null ? blueprint.CreateBackendComponent() : null;
        }
        ArrayList<TerminalTag> list = getListFor(cls);
        if (list != null && !list.isEmpty()) {
            return list.get(0);
        }
        return null;
    }

    public ArrayList<TerminalTag> getAllComponents() {
        ArrayList<TerminalTag> all = new ArrayList<>();
        for (ArrayList<TerminalTag> list : components.values()) {
            all.addAll(list);
        }
        return all;
    }
}
