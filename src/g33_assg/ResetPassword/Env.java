package g33_assg.ResetPassword;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class Env {
    private static final Map<String, String> VALUES = load(Path.of(".env"));

    private Env() {
    }

    private static Map<String, String> load(Path file) {
        Map<String, String> values = new HashMap<>();
        if (!Files.exists(file)) {return values;}
        try {
            for (String line : Files.readAllLines(file)) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) { continue;}
                int eq = trimmed.indexOf('=');
                if (eq <= 0) {continue;}
                String key = trimmed.substring(0, eq).trim();
                String value = trimmed.substring(eq + 1).trim();
                if (value.length() >= 2 && ((value.startsWith("\"") && value.endsWith("\"")) || (value.startsWith("'") && value.endsWith("'")))) {
                    value = value.substring(1, value.length() - 1);
                }
                values.put(key, value);
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read .env", e);
        }
        return values;
    }
 
    public static String get(String key) {
        String fromSystem = System.getenv(key);
        if (fromSystem != null && !fromSystem.isBlank()) {
            return fromSystem;
        }
        return VALUES.get(key);
    }

    public static String require(String key) {
        String value = get(key);
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing " + key + " in .env");
        }
        return value;
    }

}