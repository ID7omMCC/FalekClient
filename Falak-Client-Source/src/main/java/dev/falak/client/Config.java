package dev.falak.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;

public final class Config {
    private static final Properties VALUES = new Properties();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("falak.properties");

    public static void load() {
        if (!Files.exists(FILE)) return;
        try (InputStream in = Files.newInputStream(FILE)) {
            VALUES.load(in);
        } catch (IOException ignored) {
        }
    }

    public static void save() {
        try (OutputStream out = Files.newOutputStream(FILE)) {
            VALUES.store(out, "Falak Client");
        } catch (IOException ignored) {
        }
    }

    public static boolean on(String key) {
        boolean fallback = key.equals("custom_menu") || key.equals("fps_hud") || key.equals("spotify_hud")
                || key.equals("custom_sky");
        return Boolean.parseBoolean(VALUES.getProperty(key, String.valueOf(fallback)));
    }

    public static void set(String key, String value) {
        VALUES.setProperty(key, value);
    }

    public static String get(String key, String fallback) {
        return VALUES.getProperty(key, fallback);
    }
}
