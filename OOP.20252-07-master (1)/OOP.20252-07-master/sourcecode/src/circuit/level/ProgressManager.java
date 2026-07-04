package circuit.level;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class ProgressManager {
    
    private static final String PROGRESS_FILE = "resource/progress.json";
    private static int maxUnlockedLevelIndex = 0; // 0 means only Level 1 is unlocked (index 0)

    public static void loadProgress() {
        File file = new File(PROGRESS_FILE);
        if (!file.exists()) {
            saveProgress();
            return;
        }

        try (FileReader reader = new FileReader(file)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            if (json.has("maxUnlockedLevelIndex")) {
                maxUnlockedLevelIndex = json.get("maxUnlockedLevelIndex").getAsInt();
            }
        } catch (Exception e) {
            System.err.println("Failed to load progress: " + e.getMessage());
        }
    }

    public static void saveProgress() {
        JsonObject json = new JsonObject();
        json.addProperty("maxUnlockedLevelIndex", maxUnlockedLevelIndex);

        try (FileWriter writer = new FileWriter(PROGRESS_FILE)) {
            Gson gson = new Gson();
            gson.toJson(json, writer);
        } catch (IOException e) {
            System.err.println("Failed to save progress: " + e.getMessage());
        }
    }

    public static int getMaxUnlockedLevelIndex() {
        return maxUnlockedLevelIndex;
    }

    public static void unlockNextLevel(int currentLevelIndex) {
        if (currentLevelIndex >= maxUnlockedLevelIndex) {
            maxUnlockedLevelIndex = currentLevelIndex + 1;
            saveProgress();
            System.out.println("Unlocked next level! Max unlocked index is now: " + maxUnlockedLevelIndex);
        }
    }
}
