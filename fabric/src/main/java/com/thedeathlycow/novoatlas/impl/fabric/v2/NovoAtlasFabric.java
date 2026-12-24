package com.thedeathlycow.novoatlas.impl.fabric.v2;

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
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.fabricmc.fabric.api.resource.v1.pack.PackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;

public class NovoAtlasFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        NovoAtlas.init();

        DynamicRegistries.register(NovoAtlasRegistries.IMAGE_LOADER, ImageLoader.DIRECT_CODEC);
        DynamicRegistries.register(NovoAtlasRegistries.HEIGHT_MAP, HeightMap.DIRECT_CODEC);
        DynamicRegistries.register(NovoAtlasRegistries.NOISE_MAP, NoiseMap.DIRECT_CODEC);
        DynamicRegistries.register(NovoAtlasRegistries.BIOME_MAP, BiomeMap.DIRECT_CODEC);
        DynamicRegistries.register(NovoAtlasRegistries.COLOR_MAPPING, ColorMappingData.DIRECT_CODEC);
        DynamicRegistries.register(NovoAtlasRegistries.ATLAS, Atlas.DIRECT_CODEC);

        Registry.register(BuiltInRegistries.CHUNK_GENERATOR, NovoAtlas.id("simple_atlas"), SimpleAtlasBasedChunkGenerator.CODEC);
        Registry.register(BuiltInRegistries.CHUNK_GENERATOR, NovoAtlas.expId("blend_atlas_to_random"), BlendAtlasToRandomChunkGenerator.CODEC);

        Registry.register(BuiltInRegistries.BIOME_SOURCE, NovoAtlas.id("simple_atlas"), SimpleAtlasBasedBiomeSource.CODEC);
        Registry.register(BuiltInRegistries.BIOME_SOURCE, NovoAtlas.expId("blend_atlas_to_random"), BlendAtlasToRandomBiomeSource.CODEC);

        Registry.register(NovoAtlasBuiltinRegistries.IMAGE_DATA_PROVIDER_TYPE, NovoAtlas.id("grayscale_16_bit"), ImageDataProvider.Grayscale16Bit.CODEC);
        Registry.register(NovoAtlasBuiltinRegistries.IMAGE_DATA_PROVIDER_TYPE, NovoAtlas.id("color_32_bit"), ImageDataProvider.Color32Bit.CODEC);

        Registry.register(NovoAtlasBuiltinRegistries.IMAGE_SAMPLER_TYPE, NovoAtlas.id("single_image"), SingleImageSampler.CODEC);
        Registry.register(NovoAtlasBuiltinRegistries.IMAGE_SAMPLER_TYPE, NovoAtlas.id("multi_image_rectangle"), MultiImageRectangleSampler.CODEC);
        Registry.register(NovoAtlasBuiltinRegistries.IMAGE_SAMPLER_TYPE, NovoAtlas.id("multi_image_rectangle/template"), MultiImageRectangleTemplateSampler.CODEC);
        Registry.register(NovoAtlasBuiltinRegistries.IMAGE_SAMPLER_TYPE, NovoAtlas.id("multi_image_rectangle/template/ltrb"), LtrbMultiImageSampler.CODEC);

        Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, NovoAtlas.id("lerp_heightmap"), LerpHeightMap.CODEC);
        Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, NovoAtlas.id("get_direct_height"), GetDirectHeight.CODEC);
        Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, NovoAtlas.expId("blend_surface_density"), BlendSurfaceDensity.CODEC);
        Registry.register(BuiltInRegistries.DENSITY_FUNCTION_TYPE, NovoAtlas.expId("blend_final_density"), BlendFinalDensity.CODEC);

        Registry.register(NovoAtlasBuiltinRegistries.INTERPOLATOR_TYPE, NovoAtlas.id("nearest_neighbor"), NearestNeighbour.CODEC);
        Registry.register(NovoAtlasBuiltinRegistries.INTERPOLATOR_TYPE, NovoAtlas.id("bilinear"), Bilinear.CODEC);
        Registry.register(NovoAtlasBuiltinRegistries.INTERPOLATOR_TYPE, NovoAtlas.id("bicubic"), Bicubic.CODEC);
        Registry.register(NovoAtlasBuiltinRegistries.INTERPOLATOR_TYPE, NovoAtlas.id("lanczos"), Lanczos.CODEC);

        ModContainer mod = FabricLoader.getInstance().getModContainer(NovoAtlas.MOD_ID).orElseThrow();

        PackActivationType activation = NovoAtlas.enableExampleDataPacks() ? PackActivationType.DEFAULT_ENABLED : PackActivationType.NORMAL;

        ResourceLoader.registerBuiltinPack(NovoAtlas.id("avila-basic-example"), mod, activation);
        ResourceLoader.registerBuiltinPack(NovoAtlas.id("avila-blend-to-random-example"), mod, activation);
        ResourceLoader.registerBuiltinPack(NovoAtlas.id("avila-cave-biome-example"), mod, activation);
        ResourceLoader.registerBuiltinPack(NovoAtlas.id("avila-no-caves-example"), mod, activation);
//        Since NoiseMaps are an advanced feature, don't enable the example pack by default (plus, it would fuck with normal worlds)
        ResourceLoader.registerBuiltinPack(NovoAtlas.id("noisemap-example"), mod, PackActivationType.NORMAL);
        ResourceLoader.registerBuiltinPack(NovoAtlas.id("avila-multi-example"), mod, PackActivationType.NORMAL);
        ResourceLoader.registerBuiltinPack(NovoAtlas.id("avila-multi-template-example"), mod, PackActivationType.NORMAL);
        ResourceLoader.registerBuiltinPack(NovoAtlas.id("avila-multi-template-ltrb-example"), mod, PackActivationType.NORMAL);

        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(NovoAtlasRegistries.GRAYSCALE_IMAGES.identifier(), ResourceIndex.GRAYSCALE_IMAGES);
        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(NovoAtlasRegistries.COLOR_IMAGES.identifier(), ResourceIndex.COLOR_IMAGES);
    }

    private static void addDefaultAlias(Registry<?> registry, Identifier id) {
        registry.addAlias(Identifier.withDefaultNamespace(id.getPath()), id);
    }
}