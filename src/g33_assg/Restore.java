package g33_assg;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * Copies the default data files from src/data/ to data/ (the folder the program reads and writes).
 *
 *   src/data/*.json  = default / seed data (edit these by hand)
 *   data/*.json      = runtime data (Utility.load() / save() use these)
 *
 * Run this file on its own (Shift+F6) to reset data/, or call Restore.restore() at startup.
 */
public class Restore {

    private static final Path SOURCE_DIR = Paths.get("src", "data");
    private static final Path TARGET_DIR = Paths.get("data");

    /** Copy every .json from src/data/ to data/, overwriting what is there. */
    public static void restore() {
        copyAll(true);
    }

    /** Copy only the .json files that do not exist in data/ yet (keeps saved data). */
    public static void restoreMissing() {
        copyAll(false);
    }

    private static void copyAll(boolean overwrite) {
        File[] files = SOURCE_DIR.toFile().listFiles((dir, name) -> name.toLowerCase().endsWith(".json"));
        if (files == null) {
            System.out.println("[Restore] Source folder not found: " + SOURCE_DIR.toAbsolutePath());
            return;
        }
        try {
            Files.createDirectories(TARGET_DIR);
            for (File src : files) {
                Path target = TARGET_DIR.resolve(src.getName());
                if (!overwrite && Files.exists(target)) {
                    System.out.println("[Restore] Skipped (exists): " + target);
                    continue;
                }
                Files.copy(src.toPath(), target, StandardCopyOption.REPLACE_EXISTING);
                System.out.println("[Restore] Copied: " + src.getPath() + " -> " + target);
            }
        } catch (IOException e) {
            System.out.println("[Restore] Failed: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        restore();
    }
}
