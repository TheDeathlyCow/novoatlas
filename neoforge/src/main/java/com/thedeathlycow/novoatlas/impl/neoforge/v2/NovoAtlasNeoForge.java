package com.thedeathlycow.novoatlas.impl.neoforge.v2;

import com.thedeathlycow.novoatlas.impl.NovoAtlas;
import com.thedeathlycow.novoatlas.impl.v2.gen.biome.BlendAtlasToRandomBiomeSource;
import com.thedeathlycow.novoatlas.impl.v2.gen.biome.SimpleAtlasBasedBiomeSource;
import com.thedeathlycow.novoatlas.impl.v2.gen.chunk.BlendAtlasToRandomChunkGenerator;
import com.thedeathlycow.novoatlas.impl.v2.gen.chunk.SimpleAtlasBasedChunkGenerator;
import com.thedeathlycow.novoatlas.impl.v2.gen.density.BlendFinalDensity;
import com.thedeathlycow.novoatlas.impl.v2.gen.density.BlendSurfaceDensity;
import com.thedeathlycow.novoatlas.impl.v2.gen.density.GetDirectHeight;
import com.thedeathlycow.novoatlas.impl.v2.gen.density.LerpHeightMap;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.Atlas;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.BiomeMap;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.HeightMap;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.NoiseMap;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.biome.ColorMappingData;
import com.thedeathlycow.novoatlas.impl.v2.image.interpolation.Bicubic;
import com.thedeathlycow.novoatlas.impl.v2.image.interpolation.Bilinear;
import com.thedeathlycow.novoatlas.impl.v2.image.interpolation.Lanczos;
import com.thedeathlycow.novoatlas.impl.v2.image.interpolation.NearestNeighbour;
import com.thedeathlycow.novoatlas.impl.v2.image.io.ImageDataProvider;
import com.thedeathlycow.novoatlas.impl.v2.image.io.ImageLoader;
import com.thedeathlycow.novoatlas.impl.v2.image.io.ResourceIndex;
import com.thedeathlycow.novoatlas.impl.v2.image.sampler.SingleImageSampler;
import com.thedeathlycow.novoatlas.impl.v2.image.sampler.multi.LtrbMultiImageSampler;
import com.thedeathlycow.novoatlas.impl.v2.image.sampler.multi.MultiImageRectangleSampler;
import com.thedeathlycow.novoatlas.impl.v2.image.sampler.multi.MultiImageRectangleTemplateSampler;
import com.thedeathlycow.novoatlas.impl.v2.registry.NovoAtlasBuiltinRegistries;
import com.thedeathlycow.novoatlas.impl.v2.registry.NovoAtlasRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import net.neoforged.neoforge.registries.NewDatapackRegistryEvent;
import net.neoforged.neoforge.registries.NewRegistryEvent;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(NovoAtlas.MOD_ID)
public final class NovoAtlasNeoForge {
    public NovoAtlasNeoForge(IEventBus bus) {
        bus.addListener(NovoAtlasNeoForge::registerRegistries);
        NovoAtlas.init();

        NeoForge.EVENT_BUS.addListener(NovoAtlasNeoForge::registerResourceReloader);
        bus.addListener(NovoAtlasNeoForge::registerDatapackRegistries);
        bus.addListener(NovoAtlasNeoForge::register);
        bus.addListener(NovoAtlasNeoForge::addExamplePacks);
    }

    private static void addDefaultAlias(Registry<?> registry, Identifier id) {
        registry.addAlias(Identifier.withDefaultNamespace(id.getPath()), id);
    }

    private static void registerRegistries(NewRegistryEvent event) {
        event.register(NovoAtlasBuiltinRegistries.IMAGE_DATA_PROVIDER_TYPE);
        event.register(NovoAtlasBuiltinRegistries.IMAGE_SAMPLER_TYPE);
        event.register(NovoAtlasBuiltinRegistries.INTERPOLATOR_TYPE);
    }

    private static void registerResourceReloader(AddServerReloadListenersEvent event) {
        event.addListener(NovoAtlasRegistries.GRAYSCALE_IMAGES.identifier(), ResourceIndex.GRAYSCALE_IMAGES);
        event.addListener(NovoAtlasRegistries.COLOR_IMAGES.identifier(), ResourceIndex.COLOR_IMAGES);
    }

    private static void registerDatapackRegistries(NewDatapackRegistryEvent event) {
        event.worldRegistry(NovoAtlasRegistries.IMAGE_LOADER, ImageLoader.DIRECT_CODEC);
        event.worldRegistry(NovoAtlasRegistries.HEIGHT_MAP, HeightMap.DIRECT_CODEC);
        event.worldRegistry(NovoAtlasRegistries.NOISE_MAP, NoiseMap.DIRECT_CODEC);
        event.worldRegistry(NovoAtlasRegistries.BIOME_MAP, BiomeMap.DIRECT_CODEC);
        event.worldRegistry(NovoAtlasRegistries.COLOR_MAPPING, ColorMappingData.DIRECT_CODEC);
        event.worldRegistry(NovoAtlasRegistries.ATLAS, Atlas.DIRECT_CODEC);
    }

    private static void register(RegisterEvent event) {
        if (event.getRegistryKey() == Registries.CHUNK_GENERATOR) {
            event.register(Registries.CHUNK_GENERATOR, NovoAtlas.id("simple_atlas"), () -> SimpleAtlasBasedChunkGenerator.CODEC);
            event.register(Registries.CHUNK_GENERATOR, NovoAtlas.expId("blend_atlas_to_random"), () -> BlendAtlasToRandomChunkGenerator.CODEC);
        }

        if (event.getRegistryKey() == Registries.BIOME_SOURCE) {
            event.register(Registries.BIOME_SOURCE, NovoAtlas.id("simple_atlas"), () -> SimpleAtlasBasedBiomeSource.CODEC);
            event.register(Registries.BIOME_SOURCE, NovoAtlas.expId("blend_atlas_to_random"), () -> BlendAtlasToRandomBiomeSource.CODEC);
        }

        if (event.getRegistryKey() == Registries.DENSITY_FUNCTION_TYPE) {
            event.register(Registries.DENSITY_FUNCTION_TYPE, NovoAtlas.id("lerp_heightmap"), () -> LerpHeightMap.CODEC);
            event.register(Registries.DENSITY_FUNCTION_TYPE, NovoAtlas.id("get_direct_height"), () -> GetDirectHeight.CODEC);
            event.register(Registries.DENSITY_FUNCTION_TYPE, NovoAtlas.expId("blend_surface_density"), () -> BlendSurfaceDensity.CODEC);
            event.register(Registries.DENSITY_FUNCTION_TYPE, NovoAtlas.expId("blend_final_density"), () -> BlendFinalDensity.CODEC);
        }

        if (event.getRegistryKey() == NovoAtlasRegistries.IMAGE_DATA_PROVIDER_TYPE) {
            event.register(NovoAtlasRegistries.IMAGE_DATA_PROVIDER_TYPE, NovoAtlas.id("grayscale_16_bit"), () -> ImageDataProvider.Grayscale16Bit.CODEC);
            event.register(NovoAtlasRegistries.IMAGE_DATA_PROVIDER_TYPE, NovoAtlas.id("color_32_bit"), () -> ImageDataProvider.Color32Bit.CODEC);
        }

        if (event.getRegistryKey() == NovoAtlasRegistries.IMAGE_SAMPLER_TYPE) {
            event.register(NovoAtlasRegistries.IMAGE_SAMPLER_TYPE, NovoAtlas.id("single_image"), () -> SingleImageSampler.CODEC);
            event.register(NovoAtlasRegistries.IMAGE_SAMPLER_TYPE, NovoAtlas.id("multi_image_rectangle"), () -> MultiImageRectangleSampler.CODEC);
            event.register(NovoAtlasRegistries.IMAGE_SAMPLER_TYPE, NovoAtlas.id("multi_image_rectangle/template"), () -> MultiImageRectangleTemplateSampler.CODEC);
            event.register(NovoAtlasRegistries.IMAGE_SAMPLER_TYPE, NovoAtlas.id("multi_image_rectangle/template/ltrb"), () -> LtrbMultiImageSampler.CODEC);
        }

        if (event.getRegistryKey() == NovoAtlasRegistries.INTERPOLATOR_TYPE) {
            event.register(NovoAtlasRegistries.INTERPOLATOR_TYPE, NovoAtlas.id("nearest_neighbor"), () -> NearestNeighbour.CODEC);
            event.register(NovoAtlasRegistries.INTERPOLATOR_TYPE, NovoAtlas.id("bilinear"), () -> Bilinear.CODEC);
            event.register(NovoAtlasRegistries.INTERPOLATOR_TYPE, NovoAtlas.id("bicubic"), () -> Bicubic.CODEC);
            event.register(NovoAtlasRegistries.INTERPOLATOR_TYPE, NovoAtlas.id("lanczos"), () -> Lanczos.CODEC);
        }
    }

    private static void addExamplePacks(AddPackFindersEvent event) {
        if (event.getPackType() == PackType.SERVER_DATA) {
            PackSource packSource = NovoAtlas.enableExampleDataPacks() ? PackSource.WORLD : PackSource.FEATURE;

            event.addPackFinders(
                    NovoAtlas.id("resourcepacks/avila-basic-example"),
                    PackType.SERVER_DATA,
                    Component.literal("novoatlas/avila-basic-example"),
                    packSource,
                    false,
                    Pack.Position.TOP
            );

            event.addPackFinders(
                    NovoAtlas.id("resourcepacks/avila-blend-to-random-example"),
                    PackType.SERVER_DATA,
                    Component.literal("novoatlas/avila-blend-to-random-example"),
                    packSource,
                    false,
                    Pack.Position.TOP
            );

            event.addPackFinders(
                    NovoAtlas.id("resourcepacks/avila-cave-biome-example"),
                    PackType.SERVER_DATA,
                    Component.literal("novoatlas/avila-cave-biome-example"),
                    packSource,
                    false,
                    Pack.Position.TOP
            );

            event.addPackFinders(
                    NovoAtlas.id("resourcepacks/avila-no-caves-example"),
                    PackType.SERVER_DATA,
                    Component.literal("novoatlas/avila-no-caves-example"),
                    packSource,
                    false,
                    Pack.Position.TOP
            );

            event.addPackFinders(
                    NovoAtlas.id("resourcepacks/noisemap-example"),
                    PackType.SERVER_DATA,
                    Component.literal("novoatlas/noisemap-example"),
//                    Since NoiseMaps are an advanced feature, don't enable the example pack by default (plus, it would fuck with normal worlds)
                    PackSource.FEATURE,
                    false,
                    Pack.Position.TOP
            );

            event.addPackFinders(
                NovoAtlas.id("resourcepacks/avila-multi-example"),
                PackType.SERVER_DATA,
                Component.literal("novoatlas/avila-multi-example"),
                PackSource.FEATURE,
                false,
                Pack.Position.TOP
            );

            event.addPackFinders(
                NovoAtlas.id("resourcepacks/avila-multi-template-example"),
                PackType.SERVER_DATA,
                Component.literal("novoatlas/avila-multi-template-example"),
                PackSource.FEATURE,
                false,
                Pack.Position.TOP
            );

            event.addPackFinders(
                NovoAtlas.id("resourcepacks/avila-multi-template-ltrb-example"),
                PackType.SERVER_DATA,
                Component.literal("novoatlas/avila-multi-template-ltrb-example"),
                PackSource.FEATURE,
                false,
                Pack.Position.TOP
            );
        }
    }
}
