package hospital;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * Finds the "data" folder no matter where the program is started from
 * (project root, "code", "code/src", an IDE output folder...).
 */
public class DataFiles {

    private static Path folder;   // found once, then reused

    private DataFiles() { }

    public static synchronized Path file(String name) {
        if (folder == null) folder = findFolder();
        return folder.resolve(name);
    }

    private static Path findFolder() {
        // 1) start from the working directory, then from where the compiled classes are
        Path start = Paths.get("").toAbsolutePath();
        Path found = searchUp(start);
        if (found != null) return found;

        try {
            Path classes = Paths.get(DataFiles.class.getProtectionDomain().getCodeSource().getLocation().toURI());
            found = searchUp(classes);
            if (found != null) return found;
        } catch (Exception ignored) {
            // no code source (rare): fall through to the default
        }
        return Paths.get("data");   // default: created next to the working directory
    }

    /** Looks in this folder and its parents (up to 5 levels) for data/users.txt, also inside a "code" sibling. */
    private static Path searchUp(Path from) {
        Path dir = from;
        for (int i = 0; i < 6 && dir != null; i++) {
            Path direct = dir.resolve("data");
            if (Files.exists(direct.resolve("users.txt"))) return direct;
            dir = dir.getParent();
        }
        // fall back to any existing "data" folder on the same path
        dir = from;
        for (int i = 0; i < 6 && dir != null; i++) {
            Path direct = dir.resolve("data");
            if (Files.isDirectory(direct)) return direct;
            dir = dir.getParent();
        }
        return null;
    }
}
