package circuit.level;

import java.io.IOException;
import java.util.ArrayList;

public class LevelCache {

    public static ArrayList<Level> allLevels = new ArrayList<>();

    public static void initialize() {
        try {
            ProgressManager.loadProgress();
            allLevels = LevelLoader.loadAll("resource/levels");
            System.out.println("Loaded " + allLevels.size() + " levels from disk.");
        } catch (IOException e) {
            System.out.println("Error loading levels: " + e.getMessage());
        }
    }

    public static Level getLevel(String name) {
        for (Level level : allLevels) {
            if (level.getName().equals(name))
                return level;
        }
        return null;
    }
}
