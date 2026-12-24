# Avila Basic Example Pack

This is an advanced example datapack for NovoAtlas using a multi-image sampler. With a multi-image sampler,
you can split your heightmaps and biomemaps into even grids of smaller images and load them
only as needed. This allows you to use supermassive maps with much smaller memory usage.

This example uses a template string to more easily generate the list of images
you use in your datapack. This means it isn't necessary to define every
image yourself.

## How to use it

Like the regular multi-image rectangular sampler, you have to define
your `size_px` and supply a rectangular array of images.

Then, you have to define the width and height of that array. In this
example, we have 12 images following a rectangle with a width of 4 and
a height of 3. (Don't confuse this with `size_px`.)

```jsonc
"width_regions": 4,
"height_regions": 3
```

Then, define a template string like this:

```jsonc
"image_path_template": "avila-example:%2$d/%1$d"
```

The template string will be formatted with the image coordinates
in the order of `x, z`. For this example, we organize the images
into directories following their `z` level. `%2$d` is filled in
with the `z` value, and `%1$d` is filled in with the `x` value.
