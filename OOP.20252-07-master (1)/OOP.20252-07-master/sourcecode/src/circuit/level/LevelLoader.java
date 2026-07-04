package circuit.level;

import java.io.File;
import java.io.FileReader;
import java.io.FilenameFilter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import circuit.objects.components.diode.Diode;
import circuit.objects.components.diode.LED;
import circuit.objects.components.impedant.Capacitor;
import circuit.objects.components.impedant.Inductor;
import circuit.objects.components.impedant.Resistor;
import circuit.objects.components.interfaces.TerminalTag;
import circuit.objects.components.other.Connection;
import circuit.objects.components.other.Terminal;
import circuit.objects.components.power_source.AC;
import circuit.objects.components.power_source.DC;
import circuit.objects.components.switches.ThreeWaySwitch;
import circuit.objects.components.switches.TwoWaySwitch;
import circuit.objects.components.meter.AmpereMeter;
import circuit.objects.components.meter.Oscilloscope;
import circuit.objects.components.meter.VoltageMeter;
import circuit.objects.toolbox.Toolbox;

public class LevelLoader {

    // Factory pattern: Maps component type strings from JSON directly to their instantiation functions
    private static final Map<String, Function<JsonObject, TerminalTag>> componentsTypeDatabase = new HashMap<>();

    private static double getDoubleOpt(JsonObject obj, String key, double defaultValue) {
        return obj.has(key) ? obj.get(key).getAsDouble() : defaultValue;
    }

    static {
        // Power sources
        registerComponent("DC", obj -> new DC(getDoubleOpt(obj, "voltage", 9.0)));
        registerComponent("AC", obj -> new AC(
                getDoubleOpt(obj, "maxVoltage", 9.0), 
                getDoubleOpt(obj, "frequency", 1.0),
                getDoubleOpt(obj, "phase", 0.0)));

        // Impedant components
        registerComponent("Resistor",
                obj -> new Resistor(getDoubleOpt(obj, "resistance", 10.0), 
                        getDoubleOpt(obj, "currentLimit", Double.MAX_VALUE)));
        registerComponent("Capacitor",
                obj -> new Capacitor(getDoubleOpt(obj, "capacitance", 0.01), 
                        getDoubleOpt(obj, "currentLimit", Double.MAX_VALUE)));
        registerComponent("Inductor",
                obj -> new Inductor(getDoubleOpt(obj, "inductance", 0.01), 
                        getDoubleOpt(obj, "currentLimit", Double.MAX_VALUE)));

        // Diodes
        registerComponent("Diode", obj -> new Diode(
                getDoubleOpt(obj, "forwardVoltageMin", 0.7),
                getDoubleOpt(obj, "backwardVoltageMax", 50.0), 
                getDoubleOpt(obj, "currentLimit", Double.MAX_VALUE)));
        registerComponent("LED", obj -> new LED(
                getDoubleOpt(obj, "forwardVoltageMin", 2.0),
                getDoubleOpt(obj, "backwardVoltageMax", 50.0), 
                getDoubleOpt(obj, "currentLimit", Double.MAX_VALUE)));

        // Switches
        registerComponent("TwoWaySwitch", obj -> new TwoWaySwitch());
        registerComponent("ThreeWaySwitch", obj -> new ThreeWaySwitch());

        // Meters
        registerComponent("VoltageMeter", obj -> new VoltageMeter());
        registerComponent("AmpereMeter", obj -> new AmpereMeter());
        registerComponent("Oscilloscope", obj -> new Oscilloscope());
    }

    public static void registerComponent(String typeName, Function<JsonObject, TerminalTag> factory) {
        componentsTypeDatabase.put(typeName, factory);
    }

    private static final Map<String, Function<JsonObject, GoalCondition>> goalsTypeDatabase = new HashMap<>();

    static {
        registerGoalCondition("VOLTAGE_EQUALS", obj -> {
            double value = obj.get("value").getAsDouble();
            if (obj.has("tolerance")) {
                return GoalCondition.voltageEquals(value, obj.get("tolerance").getAsDouble());
            }
            return GoalCondition.voltageEquals(value);
        });

        registerGoalCondition("CURRENT_EQUALS", obj -> {
            double value = obj.get("value").getAsDouble();
            if (obj.has("tolerance")) {
                return GoalCondition.currentEquals(value, obj.get("tolerance").getAsDouble());
            }
            return GoalCondition.currentEquals(value);
        });

        registerGoalCondition("DIODE_ON", obj -> GoalCondition.diodeOn());
        registerGoalCondition("DIODE_OFF", obj -> GoalCondition.diodeOff());
        registerGoalCondition("NOT_BROKEN", obj -> GoalCondition.notBroken());
        registerGoalCondition("FREQUENCY_EQUALS", obj -> {
            double value = obj.get("value").getAsDouble();
            if (obj.has("tolerance")) {
                return GoalCondition.frequencyEquals(value, obj.get("tolerance").getAsDouble());
            }
            return GoalCondition.frequencyEquals(value);
        });
    }

    public static void registerGoalCondition(String conditionName, Function<JsonObject, GoalCondition> factory) {
        goalsTypeDatabase.put(conditionName, factory);
    }

    public static ArrayList<Level> loadAll(String directoryPath) throws IOException {
        File dir = new File(directoryPath);
        if (!dir.isDirectory()) {
            throw new IllegalArgumentException("Not a directory: " + directoryPath);
        }

        File[] jsonFiles = dir.listFiles(new FilenameFilter() {
            @Override
            public boolean accept(File dir, String name) {
                return name.endsWith(".json");
            }
        });

        if (jsonFiles == null || jsonFiles.length == 0) {
            return new ArrayList<>();
        }

        ArrayList<Level> levels = new ArrayList<>();
        for (File file : jsonFiles) {
            try {
                levels.add(load(file.getPath()));
            } catch (Exception e) {
                System.err.println("Error loading level " + file.getPath() + ": " + e.getMessage());
            }
        }

        levels.sort((a, b) -> Integer.compare(a.getOrder(), b.getOrder()));
        return levels;
    }

    public static Level load(String jsonPath) throws IOException {
        JsonObject root;
        try (FileReader reader = new FileReader(jsonPath)) {
            root = JsonParser.parseReader(reader).getAsJsonObject();
        }

        String name = root.get("name").getAsString();
        String subtitle = root.has("subtitle") ? root.get("subtitle").getAsString() : "Custom Level";
        String description = root.has("description") ? root.get("description").getAsString() : "No description provided.";
        int order = root.get("order").getAsInt();

        Map<String, TerminalTag> componentMap = new HashMap<>();
        JsonArray componentsArray = root.getAsJsonArray("components");
        for (JsonElement elem : componentsArray) {
            JsonObject obj = elem.getAsJsonObject();
            String id = obj.get("id").getAsString();
            String type = obj.get("type").getAsString();

            Function<JsonObject, TerminalTag> factory = componentsTypeDatabase.get(type);
            if (factory == null) {
                throw new IllegalArgumentException("Unknown component type: " + type
                        + ". Register it with LevelLoader.registerComponent().");
            }
            componentMap.put(id, factory.apply(obj));
        }

        JsonArray connectionsArray = root.getAsJsonArray("connections");
        for (JsonElement elem : connectionsArray) {
            JsonObject obj = elem.getAsJsonObject();
            Terminal terminal1 = resolveTerminal(obj.get("from").getAsString(), componentMap);
            Terminal terminal2 = resolveTerminal(obj.get("to").getAsString(), componentMap);
            new Connection(terminal1, terminal2);
        }

        Toolbox toolbox = new Toolbox();
        if (root.has("toolbox")) {
            JsonArray toolboxArray = root.getAsJsonArray("toolbox");
            for (JsonElement elem : toolboxArray) {
                JsonObject obj = elem.getAsJsonObject();
                String type = obj.get("type").getAsString();
                int count = obj.get("count").getAsInt();

                Function<JsonObject, TerminalTag> factory = componentsTypeDatabase.get(type);
                if (factory == null) {
                    throw new IllegalArgumentException("Unknown toolbox component type: " + type
                            + ". Register it with LevelLoader.registerComponent().");
                }
                if (name.equals("SANDBOX") || count == -1) {
                    toolbox.setInfinite(factory.apply(obj).getClass());
                } else {
                    for (int i = 0; i < count; i++) {
                        toolbox.add(factory.apply(obj));
                    }
                }
            }
        }

        // Add infinite meters to every level
        toolbox.setInfinite(VoltageMeter.class);
        toolbox.setInfinite(AmpereMeter.class);
        toolbox.setInfinite(Oscilloscope.class);

        ArrayList<TerminalTag> preexisting = new ArrayList<>(componentMap.values());
        Level level = new Level(name, subtitle, description, order, preexisting, toolbox);

        if (root.has("goals")) {
            JsonArray goalsArray = root.getAsJsonArray("goals");
            for (JsonElement elem : goalsArray) {
                JsonObject obj = elem.getAsJsonObject();
                String componentId = obj.get("componentId").getAsString();
                String condition = obj.get("condition").getAsString();

                TerminalTag target = componentMap.get(componentId);
                if (target == null) {
                    throw new IllegalArgumentException(
                            "Goal references unknown component: " + componentId);
                }

                Function<JsonObject, GoalCondition> goalFactory = goalsTypeDatabase.get(condition);
                if (goalFactory == null) {
                    throw new IllegalArgumentException("Unknown goal condition: " + condition
                            + ". Register it with LevelLoader.registerGoalCondition().");
                }
                level.addGoalCondition(target, goalFactory.apply(obj));
            }
        }

        return level;
    }

    public static Level load(InputStream inputStream) throws IOException {
        JsonObject root;
        try (InputStreamReader reader = new InputStreamReader(inputStream)) {
            root = JsonParser.parseReader(reader).getAsJsonObject();
        }

        String name = root.get("name").getAsString();
        String subtitle = root.has("subtitle") ? root.get("subtitle").getAsString() : "Custom Level";
        String description = root.has("description") ? root.get("description").getAsString() : "No description provided.";
        int order = root.get("order").getAsInt();

        Map<String, TerminalTag> componentMap = new HashMap<>();
        JsonArray componentsArray = root.getAsJsonArray("components");
        for (JsonElement elem : componentsArray) {
            JsonObject obj = elem.getAsJsonObject();
            String id = obj.get("id").getAsString();
            String type = obj.get("type").getAsString();

            Function<JsonObject, TerminalTag> factory = componentsTypeDatabase.get(type);
            if (factory == null) {
                throw new IllegalArgumentException("Unknown component type: " + type
                        + ". Register it with LevelLoader.registerComponent().");
            }
            componentMap.put(id, factory.apply(obj));
        }

        JsonArray connectionsArray = root.getAsJsonArray("connections");
        for (JsonElement elem : connectionsArray) {
            JsonObject obj = elem.getAsJsonObject();
            Terminal terminal1 = resolveTerminal(obj.get("from").getAsString(), componentMap);
            Terminal terminal2 = resolveTerminal(obj.get("to").getAsString(), componentMap);
            new Connection(terminal1, terminal2);
        }

        Toolbox toolbox = new Toolbox();
        if (root.has("toolbox")) {
            JsonArray toolboxArray = root.getAsJsonArray("toolbox");
            for (JsonElement elem : toolboxArray) {
                JsonObject obj = elem.getAsJsonObject();
                String type = obj.get("type").getAsString();
                int count = obj.get("count").getAsInt();

                Function<JsonObject, TerminalTag> factory = componentsTypeDatabase.get(type);
                if (factory == null) {
                    throw new IllegalArgumentException("Unknown toolbox component type: " + type
                            + ". Register it with LevelLoader.registerComponent().");
                }
                for (int i = 0; i < count; i++) {
                    toolbox.add(factory.apply(obj));
                }
            }
        }

        ArrayList<TerminalTag> preexisting = new ArrayList<>(componentMap.values());
        Level level = new Level(name, subtitle, description, order, preexisting, toolbox);

        if (root.has("goals")) {
            JsonArray goalsArray = root.getAsJsonArray("goals");
            for (JsonElement elem : goalsArray) {
                JsonObject obj = elem.getAsJsonObject();
                String componentId = obj.get("componentId").getAsString();
                String condition = obj.get("condition").getAsString();

                TerminalTag target = componentMap.get(componentId);
                if (target == null) {
                    throw new IllegalArgumentException(
                            "Goal references unknown component: " + componentId);
                }

                Function<JsonObject, GoalCondition> goalFactory = goalsTypeDatabase.get(condition);
                if (goalFactory == null) {
                    throw new IllegalArgumentException("Unknown goal condition: " + condition
                            + ". Register it with LevelLoader.registerGoalCondition().");
                }
                level.addGoalCondition(target, goalFactory.apply(obj));
            }
        }

        return level;
    }

    private static Terminal resolveTerminal(String string, Map<String, TerminalTag> componentMap) {
        int periodIndex = string.lastIndexOf('.');
        if (periodIndex == -1) {
            throw new IllegalArgumentException(
                    "Invalid terminal reference (expected 'componentId.terminalName'): " + string);
        }

        String componentId = string.substring(0, periodIndex);
        String terminalName = string.substring(periodIndex + 1);

        TerminalTag component = componentMap.get(componentId);
        if (component == null) {
            throw new IllegalArgumentException(
                    "Connection references unknown component: " + componentId);
        }

        return component.getTerminalByName(terminalName);
    }
}
