# Noise Map Example Pack

> [!WARNING]
> Noise maps are an experimental feature. The API is subject to change.**

This is an advanced example datapack for NovoAtlas using `noise_map`s. With `noise_map`s, you can use an image to overwrite
any vanilla or modded `minecraft:noise`  object. This allows you to guide world generation in a much gentler way than
by directly dictating the elevation or biome at a particular point. Because you have less direct control over the terrain and biomes, it can be harder to achieve your desired results.
However, because modifying noise functions is so unintrusive, modifying noise functions allows you to prescribe the worldgen of third-party datapacks! Try generating a world with the `noisemap-example` datapack enabled, and then add worldgen datapacks below it in the order and see how they change the output! 

## What noises do

Noises are used in Minecraft primarily as the base inputs to density functions. However, they are not density functions themselves. For example, there is a `minecraft:overworld/temperature` density function which references the `minecraft:temperature` noise. The `minecraft:overworld/temperature` density function is then used to determine the temperature of an area for biome placement purposes. 

The most straightforward noises you can override are the `minecraft:temperature` and `minecraft:vegetation` noises. These noises are used to determine the temperature and humidity of a region, which impacts the biome that spawns in that location. Another straightforward noise, `minecraft:continentalness` is used to determine whether you are on a continent or in an ocean. The `noisemap-example` datapack replaces `minecraft:continentalness`

## How to use this feature

Overwriting a noise with NovoAtlas in your datapack is fairly simple. All you have to do is create a file in your datapack at the same location as the noise you want to overwrite. For example, to overwrite `minecraft:continentalness` with a map, simply create a file called `continentalness.json` at the right place in your datapack. Then, add the `novoatlas:map` key to the end of the JSON object, and point to a noise map JSON object, which itself points to a 16-bit grayscale image, just like `height_map`s.

```jsonc
// noisemap-example/data/minecraft/worldgen/noise/continentalness.json
{
  "amplitude_modifiers": [
    1.5,
    0,
    1,
    0,
    0,
    0
  ],
  "base_amplitude": 1.2453007926713473,
  "base_octave": -10,
  "octave_count": 6,
  "novoatlas-experimental:map": "noisemap-example:star-island"
}
```

Note: For now, noise maps live under the `novoatlas-experimental` namespace. When this feature becomes stable, it will be moved to the normal `novoatlas` namespace.

```jsonc
// noisemap-example/data/novoatlas-experimental/maps/noise_map/star-island.json
{
  "data": {
    "type": "novoatlas:single_image",
    "loader": "novoatlas:grayscale",
    "image_id": "noisemap-example:star-island",
//    points to noisemap-example/data/novoatlas/images/grayscale/star-island.png
  }
}
```

By default, `noise_map` images behave a little differently than `height_map`s. Because noise can be negative, `noise_map`s automatically scale their data so that a pure black pixel will make the noise function return `-1`, and a pure white pixel will make the noise function return `1`. You can also use an image transform in the same way as `height_map`s to change the scaling factor of your noise map.
