package controller;

import javafx.scene.image.Image;
import java.io.FileInputStream;
import java.io.InputStream;

/**
 * Utility class for loading sprite images from the filesystem.
 * Centralises sprite-loading so no controller needs to handle raw I/O.
 */
public final class SpriteLoader {

    private SpriteLoader() {}

    /**
     * Loads an Image from the given file path.
     * Leading slashes are stripped so the path can be used with FileInputStream.
     *
     * @param path Relative or absolute file path to the image.
     * @return The loaded Image, or {@code null} if loading fails.
     */
    public static Image load(String path) {
        String filePath = path.startsWith("/") ? path.substring(1) : path;
        try (InputStream stream = new FileInputStream(filePath)) {
            return new Image(stream);
        } catch (Exception e) {
            System.err.println("SpriteLoader: failed to read sprite at '" + filePath + "' — " + e.getMessage());
            return null;
        }
    }
}
