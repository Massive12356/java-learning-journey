package com.group9.mealwise.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.UUID;

/**
 * Copies a meal photo into a folder on this computer.
 * MySQL stores only the saved file path, not the picture bytes.
 *
 * Folder: C:\Users\<you>\Mealwise\meal-images
 */
public final class MealImageStore {

    private MealImageStore() {
    }

    public static Path imageFolder() {
        return Path.of(System.getProperty("user.home"), "Mealwise", "meal-images");
    }

    public static boolean isSupportedImage(File file) {
        if (file == null || !file.isFile()) {
            return false;
        }
        String name = file.getName().toLowerCase(Locale.ENGLISH);
        return name.endsWith(".png") || name.endsWith(".jpg")
                || name.endsWith(".jpeg") || name.endsWith(".gif");
    }

    /**
     * Copies the chosen file and returns the new absolute path.
     * A unique name stops two meals from overwriting each other.
     */
    public static String saveCopy(File source) throws IOException {
        if (!isSupportedImage(source)) {
            throw new IOException("Please choose a PNG, JPG, JPEG, or GIF photo.");
        }

        Files.createDirectories(imageFolder());
        String extension = extensionOf(source.getName());
        Path destination = imageFolder().resolve(UUID.randomUUID() + extension);
        Files.copy(source.toPath(), destination, StandardCopyOption.REPLACE_EXISTING);
        return destination.toAbsolutePath().toString();
    }

    private static String extensionOf(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot < 0 ? ".jpg" : fileName.substring(dot).toLowerCase(Locale.ENGLISH);
    }
}
