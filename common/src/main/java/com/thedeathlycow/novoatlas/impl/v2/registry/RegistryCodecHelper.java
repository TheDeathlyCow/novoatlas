package com.thedeathlycow.novoatlas.impl.v2.registry;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;

import java.util.Optional;

/// NovoAtlas provided codec helper methods.
///
/// @see net.minecraft.core.registries.codec.RegistryCodecs
public final class RegistryCodecHelper {
    /// Creates a map codec that provides for an optional holder field in a [RecordCodecBuilder] that uses the specified
    /// `fallbackKey` as its default value.
    ///
    /// When encoded, if the holder is the `fallbackKey`, then encodes an empty map.
    public static <T> MapCodec<Holder<T>> optionalHolderFieldOf(String fieldName, Codec<Holder<T>> holderCodec, ResourceKey<T> fallbackKey) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(
                holderCodec
                        .optionalFieldOf(fieldName)
                        .forGetter(h -> h.is(fallbackKey) ? Optional.empty() : Optional.of(h)),
                RegistryOps.retrieveElement(fallbackKey)
        ).apply(instance, Optional::orElse));
    }

    private RegistryCodecHelper() {

    }
}