package rolano.totemcpm;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

public final class TotemConfig {
    private static final String KEY = "animateTotems";
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("totem-cpm-compat.properties");
    private static volatile boolean animations = load();

    private TotemConfig() {}

    public static boolean animations() {
        return animations;
    }

    private static boolean load() {
        if (!Files.isRegularFile(FILE)) return true;
        try (var reader = Files.newBufferedReader(FILE)) {
            var data = new Properties();
            data.load(reader);
            return !"false".equalsIgnoreCase(data.getProperty(KEY, "true").strip());
        } catch (IOException | IllegalArgumentException error) {
            LoggerFactory.getLogger("totem_cpm_compat").warn("Could not read totem animation settings", error);
            return true;
        }
    }

    public static synchronized boolean setAnimations(boolean enabled) {
        if (animations == enabled) return true;
        Path tmp = null;
        try {
            Files.createDirectories(FILE.getParent());
            tmp = Files.createTempFile(FILE.getParent(), "totem-cpm-compat-", ".tmp");
            Files.writeString(tmp, KEY + "=" + enabled + System.lineSeparator());
            try {
                Files.move(tmp, FILE, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException error) {
                Files.move(tmp, FILE, StandardCopyOption.REPLACE_EXISTING);
            }
            return true;
        } catch (IOException error) {
            LoggerFactory.getLogger("totem_cpm_compat").warn("Could not save totem animation settings", error);
            if (tmp != null) {
                try { Files.deleteIfExists(tmp); } catch (IOException ignored) {}
            }
            return false;
        } finally {
            animations = enabled;
        }
    }
}
