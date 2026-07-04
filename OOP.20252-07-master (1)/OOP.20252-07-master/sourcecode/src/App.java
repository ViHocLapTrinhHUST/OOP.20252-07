import java.io.File;
import java.io.InputStream;
import java.net.URL;

import circuit.engine.Simulation;
import circuit.objects.components.impedant.Resistor;
import circuit.objects.components.other.Connection;
import circuit.objects.components.power_source.AC;
import circuit.objects.components.power_source.DC;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import circuit.level.LevelCache;

public class App extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {

        LevelCache.initialize();

        URL fxmlLocation = null;

        try {
            fxmlLocation = getClass().getResource("/view/MainMenu.fxml");
            boolean empty = false;
            if (fxmlLocation != null) {
                try (InputStream is = fxmlLocation.openStream()) {
                    empty = is.read() == -1;
                } catch (Exception ex) {
                    empty = true;
                }
            }

            if (fxmlLocation == null || empty) {
                // fallback to source file during development
                File srcFxml = new File("src/view/MainMenu.fxml");
                if (srcFxml.exists()) {
                    fxmlLocation = srcFxml.toURI().toURL();
                }
            }

            if (fxmlLocation == null) {
                throw new RuntimeException("FXML file not found at /view/MainMenu.fxml");
            }
        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to load FXML file: " + e.getMessage());
        }

        Parent root = FXMLLoader.load(fxmlLocation);

        Scene scene = new Scene(root, 1920, 1080);

        primaryStage.setTitle("Circuit Puzzle Game");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(800);
        primaryStage.setMinHeight(600);
        primaryStage.show();
    }

    public static void main(String[] args) {

        try {
            // System.out.println("=== Testing MNA Limitations ===");
            // testRealtimeSimulation();
            // testParallelVoltageSources();
            // testFloatingNode();
            // testPowerSourceShortCircuit();
            launch(args);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void testRealtimeSimulation() {
        System.out.println("\n--- Test 4: Realtime AC Simulation (Dynamic Delta Time) ---");
        Simulation sim = new Simulation();

        // 9V, 60Hz AC Source
        AC acSource = new AC(9.0, 60.0, 0.0);
        Resistor load = new Resistor(100.0, 5.0);

        sim.addItemToCircuit(acSource);
        sim.addItemToCircuit(load);

        new Connection(acSource.getPositiveTerminal(), load.getTerminalOne());
        new Connection(load.getTerminalTwo(), acSource.getNegativeTerminal());

        System.out.println("Running 20 simulation ticks for a 60Hz AC Source...");

        for (int i = 0; i < 20; i++) {
            sim.tick();
            System.out.printf("Tick %2d | Voltage: %6.2f V | Current: %7.4f A\n",
                    (i + 1), acSource.getVoltage(), acSource.getCurrent());
        }
    }

    private static void testPowerSourceShortCircuit() {
        System.out.println("\n--- Test 3: Power Source Short Circuit ---");
        Simulation sim = new Simulation();

        DC battery = new DC(9.0);
        sim.addItemToCircuit(battery);

        // Connect positive directly to negative (Short Circuit)
        new Connection(battery.getPositiveTerminal(), battery.getNegativeTerminal());

        System.out.println("Simulating a direct short circuit on a 9V battery...");

        sim.tick();
        System.out.println("Tick 1 Current: " + battery.getCurrent() + " A");
        System.out.println("Did the engine detect a short circuit? " + sim.hasShortCircuit());

        sim.tick();
        System.out.println("Tick 2 Current: " + battery.getCurrent() + " A");
        System.out.println(
                "Has the current dropped to 0? (Meaning the battery is broken): " + (battery.getCurrent() < 1e-8));
    }

    private static void testParallelVoltageSources() {
        System.out.println("\n--- Test 1: Parallel Ideal Voltage Sources ---");
        Simulation sim = new Simulation();

        DC bat1 = new DC(9.0);
        DC bat2 = new DC(5.0); // Different voltage!

        sim.addItemToCircuit(bat1);
        sim.addItemToCircuit(bat2);

        // Connect them directly in parallel (Positive to Positive, Negative to
        // Negative)
        new Connection(bat1.getPositiveTerminal(), bat2.getPositiveTerminal());
        new Connection(bat1.getNegativeTerminal(), bat2.getNegativeTerminal());

        System.out.println("Simulating parallel batteries...");
        sim.tick();
        System.out.println("Bat1 Current: " + bat1.getCurrent() + " A");
        System.out.println("Bat2 Current: " + bat2.getCurrent() + " A");
        System.out.println("Did Java crash? No. Did the math fail? Yes, it returned Infinity!");
    }

    private static void testFloatingNode() {
        System.out.println("\n--- Test 2: Floating Sub-Circuit ---");
        Simulation sim = new Simulation();

        // Circuit A: Grounded by the battery
        DC battery = new DC(9.0);
        Resistor r1 = new Resistor(100.0, 5.0);
        sim.addItemToCircuit(battery);
        sim.addItemToCircuit(r1);
        new Connection(battery.getPositiveTerminal(), r1.getTerminalOne());
        new Connection(r1.getTerminalTwo(), battery.getNegativeTerminal());

        // Circuit B: Completely Floating
        Resistor r2 = new Resistor(100.0, 5.0);
        Resistor r3 = new Resistor(100.0, 5.0);
        sim.addItemToCircuit(r2);
        sim.addItemToCircuit(r3);
        new Connection(r2.getTerminalTwo(), r3.getTerminalOne());
        // Note: They form a node, but have NO connection to Circuit A (ground)

        System.out.println("Simulating doubleing node...");
        sim.tick();
        System.out.println("R2 Terminal 2 Voltage: " + r2.getTerminalTwo().getVoltage() + " V");
        System.out.println("R3 Terminal 1 Voltage: " + r3.getTerminalOne().getVoltage() + " V");
        System.out.println("Did Java crash? No. Did the math fail? Yes, it returned NaN (Not a Number)!");
    }
}
