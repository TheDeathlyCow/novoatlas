package com.thedeathlycow.novoatlas.impl.v2.config;

public record NovoAtlasConfig(
        boolean enableDebugLogging
) {
    public NovoAtlasConfig() {
        this(false);
    }
}