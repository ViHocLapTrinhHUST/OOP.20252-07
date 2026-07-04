package controller;

import circuit.engine.Simulation;
import javafx.animation.AnimationTimer;

public class SimulationRunner {
    private Simulation simulation;
    private AnimationTimer timer;
    private Runnable onTickCallback;

    public SimulationRunner(Simulation simulation, Runnable onTickCallback) {
        this.simulation = simulation;
        this.onTickCallback = onTickCallback;

        this.timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                simulation.tick();
                onTickCallback.run();
            }
        };
    }

    public void start() {
        timer.start();
    }

    public void stop() {
        timer.stop();
    }
}
