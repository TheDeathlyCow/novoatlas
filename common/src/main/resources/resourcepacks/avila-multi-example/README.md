# Avila Multi Image Pack

This is an advanced example datapack for NovoAtlas using a multi-image sampler. With a multi-image sampler,
you can split your heightmaps and biomemaps into even grids of smaller images and load them
only as needed. This allows you to use supermassive maps with much smaller memory usage.

## How to use it

You have to supply the images yourself. Each image should be square and exactly the same size,
which you define with `size_px` in the atlas JSON file. `size_px` should always be
(TODO: divisible by 16 || a power of two).

Then, list your images in the `images` array and assign each image to a coordinate.
You should form a rectangle with your array, with no missing points within the rectangle.

For example, if you define `size_px` to be `512` and have an image named `img_2_3.png`,
you would define it like this:

```jsonc
{
  "pos": [2, 3],
  "image_id": "avila-example:img_2_3"
}
```

Because `size_px` is `512` and the image is located at `[2, 3]`, it would
cover a 512 x 512 area in the Minecraft world at the region `[2, 3]` relative to the
center of your image map.
