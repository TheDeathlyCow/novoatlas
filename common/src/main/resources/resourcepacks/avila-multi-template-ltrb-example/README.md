# Avila Multi Image (LTRB) Pack

This is an advanced example datapack for NovoAtlas using a multi-image sampler. With a multi-image sampler,
you can split your heightmaps and biomemaps into even grids of smaller images and load them
only as needed. This allows you to use supermassive maps with much smaller memory usage.

This example uses a template string and an LTRB rectangle format to easily
generate the list of images you use in your datapack. This means it isn't
necessary to define every image yourself.

## How to use it

Like the regular multi-image rectangular sampler, you have to define
your `size_px` and supply a rectangular array of images. You must
also supply an `image_path_template` the same way you would
as with the multi-template example.

Unlike the other samplers, the LTRB sampler asserts that the
image that will be assigned to `[0, 0]` will be located at
`(0, 0)` in the Minecraft world as well, assuming that the
center offset is the default `[0, 0]`.

To begin with, you should define the LTRB bounds. In this example,
we have a 4x4 array, meaning 16 images. Note that your width and
height must be even.

```jsonc
"left": -2,
"right": 1,
"top": -2,
"bottom": 1
```

This defines a rectangle where the left side of the rectangle is at `x=-2`,
the right side is at `x=1`,
the top side is at `z=-2`,
and the bottom side is at `z=1`.

The width and height of this rectangle are both 4. (`(1 - -2) + 1 = 4`)
It is necessary that the width and height are both even.

## Expanding a world

The advantage of the LTRB multi-image sampler is that it is easy to expand the
boundaries of an existing world without causing terrain shifts. As an example,
suppose that you
create a 4x4 world and play in it for some time. Then, one day, you decide that
you want to expand the world to a 6x4 world, expanding to the east.

To do this, all you would have to do, after obtaining the new images, would be to
set `right` to `3`, and you would be done.

The other multi-image samplers assert that the Minecraft origin `(0, 0)` is located at the
center of the rectangle. Under the same scenario, this would cause NovoAtlas to shift
the origin point slightly to the east. You would have to fiddle with `center_offset` to
avoid this.

The LTRB sampler, however, asserts that the image assigned to `[0, 0]` has its northwest corner
at the Minecraft origin `(0, 0)`, no matter the values of LTRB. Therefore, no fiddling with
`center_offset` is necessary.
