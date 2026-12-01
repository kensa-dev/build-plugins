package fixture;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

public class ProbeTest {

    @Test
    void recordsTheKensaProperties() throws Exception {
        Path dir = Path.of(System.getProperty("user.dir"), "target");
        Files.createDirectories(dir);
        String content = "partial=" + System.getProperty("kensa.output.partial") + "\n"
                + "root=" + System.getProperty("kensa.output.root") + "\n"
                + "marker=" + System.getProperty("fixture.marker") + "\n";
        Files.writeString(dir.resolve("probe-" + ProcessHandle.current().pid() + ".txt"), content);
    }
}
