package com.thedeathlycow.novoatlas.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v2.gen.noise.NoiseStackWithMap;
import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.NoiseMap;
import com.thedeathlycow.novoatlas.impl.v2.image.transform.ImageTransform;
import com.thedeathlycow.novoatlas.duck.NoiseWithImage;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.levelgen.synth.NoiseStack;
import net.minecraft.world.level.levelgen.synth.NormalNoise;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

import java.util.Optional;
import java.util.function.Function;

@Mixin(NormalNoise.class)
public class NormalNoiseMixin implements NoiseWithImage {
    @Unique
    private Optional<Holder<NoiseMap>> noiseMap = Optional.empty();

    @Unique
    private ImageTransform transform;

    @Redirect(method = "create", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/levelgen/synth/NoiseStack;builder()Lnet/minecraft/world/level/levelgen/synth/NoiseStack$Builder;"))
    public NoiseStack.Builder useNovoAtlasBuilder(final RandomSource random) {
        return NoiseStackWithMap.builder(this.noiseMap, this.transform);
    }

//    thanks apollo :)
    @ModifyExpressionValue(method = "<clinit>", at = @At(value = "INVOKE", target = "Lcom/mojang/serialization/Codec;xmap(Ljava/util/function/Function;Ljava/util/function/Function;)Lcom/mojang/serialization/Codec;"))
    private static Codec<NormalNoise> wrapCodec(Codec<NormalNoise> original) {
        return RecordCodecBuilder.create(instance -> instance.group(
                        MapCodec
                                .assumeMapUnsafe(original)
                                .forGetter(Function.identity()),
                        NoiseMap.CODEC
                                .optionalFieldOf("novoatlas:map")
                                .forGetter(noise -> ((NoiseWithImage) noise).novoatlas$getMap()),
                        ImageTransform.CODEC
                                .optionalFieldOf("novoatlas:transform", ImageTransform.DEFAULT)
                                .forGetter(noise -> ((NoiseWithImage) noise).novoatlas$getTransform())
                ).apply(instance, ((noiseInstance, map, transform) -> {
            ((NoiseWithImage) noiseInstance).novoatlas$setMap(map);
            ((NoiseWithImage) noiseInstance).novoatlas$setTransform(transform);
                return noiseInstance;
                }))
        );
    }

    @Override
    public Optional<Holder<NoiseMap>> novoatlas$getMap() {
        return this.noiseMap;
    }

    @Override
    public ImageTransform novoatlas$getTransform() {
        return this.transform;
    }

    @Override
    public void novoatlas$setMap(Optional<Holder<NoiseMap>> map) {
        this.noiseMap = map;
    }

    @Override
    public void novoatlas$setTransform(ImageTransform transform) {
        this.transform = transform;
    }
}
