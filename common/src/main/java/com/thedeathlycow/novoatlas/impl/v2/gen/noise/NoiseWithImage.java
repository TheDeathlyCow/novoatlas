package com.thedeathlycow.novoatlas.impl.v2.gen.noise;

import com.thedeathlycow.novoatlas.impl.v2.image.atlas.map.NoiseMap;
import net.minecraft.core.Holder;

import java.util.Optional;

public interface NoiseWithImage {
    Optional<Holder<NoiseMap>> novoatlas$getMap();

    void novoatlas$setMap(Optional<Holder<NoiseMap>> map);
}
