package com.thedeathlycow.novoatlas.impl;

import com.google.common.base.Suppliers;
import com.thedeathlycow.novoatlas.impl.platform.Services;
import com.thedeathlycow.novoatlas.impl.v2.config.ConfigIO;
import com.thedeathlycow.novoatlas.impl.v2.config.NovoAtlasConfig;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.function.Supplier;

public final class NovoAtlas {
    public static final String MOD_ID = "novoatlas";
    public static final String MOD_NAME = "NovoAtlas";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final boolean ENABLE_EXAMPLE_PACKS = Boolean.parseBoolean(System.getProperty("novoatlas.enable-example-packs"));
    private static final Supplier<NovoAtlasConfig> CONFIG_SUPPLIER = Suppliers.memoize(ConfigIO::load);

    public static void init() {
        CONFIG_SUPPLIER.get();
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    public static Identifier expId(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID + "-experimental", path);
    }

    public static boolean enableExampleDataPacks() {
        return ENABLE_EXAMPLE_PACKS;
    }

    public static NovoAtlasConfig getConfig() {
        return CONFIG_SUPPLIER.get();
    }

    public static boolean enableDebugLogging() {
        return Services.PLATFORM.isDevelopmentEnvironment() || getConfig().enableDebugLogging();
    }

    private NovoAtlas() {

    }
}
