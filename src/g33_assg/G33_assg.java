/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package g33_assg;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.stream.Stream;
/**
 *
 * @author cwz
 */
public class G33_assg {
    public static void main(String[] args) {
        DataSetup.folderCheck();
        new login().setVisible(true);
    }
}


class DataSetup {
    private static final Path SOURCE_DIR = Paths.get("src", "data");
    private static final Path TARGET_DIR = Paths.get("data");

    public static void folderCheck() {
        if (Files.isDirectory(TARGET_DIR)) {
            System.out.println("Folder exists");
            return;
        }

        System.out.println("Folder not found...\nRebuilding data files");

        if (!Files.isDirectory(SOURCE_DIR)) {
            System.out.println("Source folder missing: " + SOURCE_DIR.toAbsolutePath());
            return;
        }

        try (Stream<Path> paths = Files.walk(SOURCE_DIR)) {
            for (Path source : paths.toList()) {
                Path destination = TARGET_DIR.resolve(SOURCE_DIR.relativize(source));
                if (Files.isDirectory(source)) {
                    Files.createDirectories(destination);
                } else {
                    Files.createDirectories(destination.getParent());
                    Files.copy(source, destination, StandardCopyOption.REPLACE_EXISTING);
                }
            }
            System.out.println("Rebuild complete");
        } catch (IOException e) {
            System.out.println("Failed to rebuild data folder: " + e.getMessage());
        }
    }
}
