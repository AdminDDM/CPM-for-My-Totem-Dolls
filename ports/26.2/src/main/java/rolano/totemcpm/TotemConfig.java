package rolano.totemcpm;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.LoggerFactory;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import java.util.function.Consumer;

public final class TotemConfig {
    private static final String KEY = "animateTotems";
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("totem-cpm-compat.properties");
    private static final String THIRD = "showThirdPersonTotems";
    private static final Properties INITIAL = load();
    private static volatile boolean animations = enabled(KEY);
    private static volatile boolean thirdPerson = enabled(THIRD);

    private TotemConfig() {}

    public static boolean animations() {
        return animations;
    }

    public static boolean thirdPerson() { return thirdPerson; }

    private static boolean enabled(String key) {
        return !"false".equalsIgnoreCase(INITIAL.getProperty(key, "true").strip());
    }

    private static Properties load() {
        var data = new Properties();
        if (!Files.isRegularFile(FILE)) return data;
        try (var reader = Files.newBufferedReader(FILE)) {
            data.load(reader);
            return data;
        } catch (IOException | IllegalArgumentException error) {
            LoggerFactory.getLogger("totem_cpm_compat").warn("Could not read totem animation settings", error);
            return new Properties();
        }
    }

    public static synchronized boolean setAnimations(boolean enabled) {
        return save(enabled, thirdPerson, v -> animations = v, enabled);
    }

    public static synchronized boolean setThirdPerson(boolean enabled) {
        return save(animations, enabled, v -> thirdPerson = v, enabled);
    }

    private static boolean save(boolean animate, boolean show, Consumer<Boolean> apply, boolean enabled) {
        Path tmp = null;
        try {
            Files.createDirectories(FILE.getParent());
            tmp = Files.createTempFile(FILE.getParent(), "totem-cpm-compat-", ".tmp");
            Files.writeString(tmp, KEY + "=" + animate + "\n" + THIRD + "=" + show + "\n");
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
            apply.accept(enabled);
        }
    }
}
