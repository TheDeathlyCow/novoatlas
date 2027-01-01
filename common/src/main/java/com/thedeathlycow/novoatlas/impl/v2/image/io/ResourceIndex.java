package com.thedeathlycow.novoatlas.impl.v2.image.io;

import com.thedeathlycow.novoatlas.impl.NovoAtlas;
import com.thedeathlycow.novoatlas.impl.v2.image.data.ColorImageData;
import com.thedeathlycow.novoatlas.impl.v2.image.data.GrayscaleImageData;
import com.thedeathlycow.novoatlas.impl.v2.registry.NovoAtlasRegistries;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectMaps;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Arrays;
import java.util.Map;

/// Keeps a map of IDs to resources at the top of each resource stack that is refreshed upon reload.
public final class ResourceIndex<T> extends SimplePreparableReloadListener<Object2ObjectMap<Identifier, Resource>> {
    public static final ResourceIndex<GrayscaleImageData> GRAYSCALE_IMAGES = new ResourceIndex<>(NovoAtlasRegistries.GRAYSCALE_IMAGES);
    public static final ResourceIndex<ColorImageData> COLOR_IMAGES = new ResourceIndex<>(NovoAtlasRegistries.COLOR_IMAGES);

    private final ResourceKey<Registry<T>> registryId;
    private final MultiFileTypeToIdConverter converter;
    private Object2ObjectMap<Identifier, Resource> index = Object2ObjectMaps.emptyMap();

    private ResourceIndex(ResourceKey<Registry<T>> registryId) {
        this.registryId = registryId;
        this.converter = MultiFileTypeToIdConverter.registry(registryId);
    }

    @Nullable
    public Resource get(@NonNull Identifier id) {
        return this.index.get(id);
    }

    public ResourceKey<Registry<T>> registryId() {
        return registryId;
    }

    @Override
    protected Object2ObjectMap<Identifier, Resource> prepare(ResourceManager manager, ProfilerFiller profiler) {
        Object2ObjectMap<Identifier, Resource> preparations = new Object2ObjectOpenHashMap<>();

        for (Map.Entry<Identifier, Resource> entry : converter.listMatchingResources(manager).entrySet()) {
            Identifier key = converter.fileToId(entry.getKey());

            if (preparations.put(key, entry.getValue()) != null) {
                final String message = "Found duplicate image files for {}, overriding with {} " +
                        "(images of the different types should have different names)";
                NovoAtlas.LOGGER.warn(message, key, entry.getKey());
            }
        }

        return preparations;
    }

    @Override
    protected void apply(Object2ObjectMap<Identifier, Resource> preparations, ResourceManager manager, ProfilerFiller profiler) {
        Object2ObjectMap<Identifier, Resource> updatedIndex = preparations.size() <= 8
                ? new Object2ObjectArrayMap<>()
                : new Object2ObjectOpenHashMap<>();
        updatedIndex.putAll(preparations);
        this.index.clear();
        this.index = updatedIndex;

        if (NovoAtlas.enableDebugLogging()) {
            NovoAtlas.LOGGER.info("Refreshed resource index for {}", registryId.identifier());
        }
    }
}