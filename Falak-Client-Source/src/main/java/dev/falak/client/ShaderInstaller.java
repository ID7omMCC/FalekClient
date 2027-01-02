package dev.falak.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;

/** Puts the built-in water shader into the shaderpacks folder before the game starts. */
public class ShaderInstaller implements PreLaunchEntrypoint {
    private static final String NAME = "Falak-Water-Shader.zip";

    @Override
    public void onPreLaunch() {
        FabricLoader loader = FabricLoader.getInstance();
        try (InputStream in = ShaderInstaller.class.getResourceAsStream("/falak/" + NAME)) {
            if (in == null) return;
            Path folder = loader.getGameDir().resolve("shaderpacks");
            Files.createDirectories(folder);
            Files.copy(in, folder.resolve(NAME), StandardCopyOption.REPLACE_EXISTING);

            // pre-select it, switched off, only if you have never picked a shader
            Path file = loader.getConfigDir().resolve("iris.properties");
            Properties iris = new Properties();
            if (Files.exists(file)) {
                try (InputStream old = Files.newInputStream(file)) {
                    iris.load(old);
                }
            }
            if (iris.getProperty("shaderPack", "").isEmpty()) {
                iris.setProperty("shaderPack", NAME);
                iris.setProperty("enableShaders", "false");
                try (OutputStream out = Files.newOutputStream(file)) {
                    iris.store(out, null);
                }
            }
        } catch (IOException e) {
            System.err.println("Falak: could not install the water shader: " + e);
        }
    }
}
