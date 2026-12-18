package hospital;
import java.nio.file.*;
public class DataFiles {
 public static Path file(String name) { Path folder=Paths.get("data"); if(!Files.exists(folder) && Files.exists(Paths.get("..","data"))) folder=Paths.get("..","data"); return folder.resolve(name); }
 private DataFiles(){}
}
