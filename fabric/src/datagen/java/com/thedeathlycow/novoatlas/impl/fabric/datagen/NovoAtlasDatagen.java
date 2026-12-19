package com.thedeathlycow.novoatlas.impl.fabric.datagen;

import com.thedeathlycow.novoatlas.impl.NovoAtlas;
import com.thedeathlycow.novoatlas.impl.fabric.datagen.bootstrap.ColorMappingProvider;
import com.thedeathlycow.novoatlas.impl.fabric.datagen.bootstrap.DensityFunctionGenerator;
import com.thedeathlycow.novoatlas.impl.v2.image.io.ImageDataProvider;
import com.thedeathlycow.novoatlas.impl.v2.image.io.ImageLoader;
import com.thedeathlycow.novoatlas.impl.v2.image.io.ImageLoaders;
import com.thedeathlycow.novoatlas.impl.v2.registry.NovoAtlasRegistries;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import org.jspecify.annotations.Nullable;

public class NovoAtlasDatagen implements DataGeneratorEntrypoint {
    @Override
    public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
        FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
        pack.addProvider(BootstrappedRegistryProvider::new);
        pack.addProvider(ColorMappingTagProvider::new);
    }

    @Override
    public void buildRegistry(RegistrySetBuilder builder) {
        DataGeneratorEntrypoint.super.buildRegistry(builder);
        builder.add(
                Registries.DENSITY_FUNCTION,
                DensityFunctionGenerator::bootstrap
        );
        builder.add(
                NovoAtlasRegistries.COLOR_MAPPING,
                new ColorMappingProvider()
        );
        builder.add(
                NovoAtlasRegistries.IMAGE_LOADER,
                context -> {
                    context.register(ImageLoaders.GRAYSCALE, new ImageLoader(ImageDataProvider.grayScale16bit()));
                    context.register(ImageLoaders.COLOR, new ImageLoader(ImageDataProvider.color32bit()));
                }
        );
    }

    @Override
    public @Nullable String getEffectiveModId() {
        return NovoAtlas.MOD_ID;
    }
}