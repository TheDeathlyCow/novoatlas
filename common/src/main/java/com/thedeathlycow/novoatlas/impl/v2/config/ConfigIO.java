package com.thedeathlycow.novoatlas.impl.v2.config;

import com.thedeathlycow.novoatlas.impl.NovoAtlas;
import com.thedeathlycow.novoatlas.impl.platform.Services;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.Properties;

public final class ConfigIO {
    public static NovoAtlasConfig load() {
        return load(defaultConfigPath());
    }

    public static NovoAtlasConfig load(Path path) {
        var properties = new Properties(newDefaultConfig());
        loadToProperties(path, properties);
        return fromProperties(properties);
    }

    private static Path defaultConfigPath() {
        return Services.PLATFORM.getConfigDirectory().resolve(NovoAtlas.MOD_ID + ".properties");
    }

    private static void loadToProperties(Path path, Properties output) {
        try (InputStream input = Files.newInputStream(path)) {
            output.load(input);
        } catch (NoSuchFileException _) {
            writeConfig(path, newDefaultConfig());
        } catch (IOException e) {
            NovoAtlas.LOGGER.error("Unable to read NovoAtlas config path, falling back to default config", e);
        }
    }

    private static void writeConfig(Path path, Properties props) {
        try (OutputStream output = Files.newOutputStream(path)) {
            props.store(output, "NovoAtlas Config file, used for internal configuration only.");
        } catch (IOException e) {
            NovoAtlas.LOGGER.error("Unable to write NovoAtlas default config path", e);
        }
    }

    private static Properties newDefaultConfig() {
        return toProperties(new NovoAtlasConfig());
    }

    private static Properties toProperties(NovoAtlasConfig config) {
        var props = new Properties();
        props.setProperty(ConfigKeys.ENABLE_DEBUG_LOGGING, Boolean.toString(config.enableDebugLogging()));
        return props;
    }

    private static NovoAtlasConfig fromProperties(Properties props) {
        return new NovoAtlasConfig(
                Boolean.parseBoolean(props.getProperty(ConfigKeys.ENABLE_DEBUG_LOGGING))
        );
    }

    private ConfigIO() {

    }
}