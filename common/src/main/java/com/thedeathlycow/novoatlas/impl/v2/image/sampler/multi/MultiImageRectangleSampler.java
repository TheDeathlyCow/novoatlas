package com.thedeathlycow.novoatlas.impl.v2.image.sampler.multi;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.thedeathlycow.novoatlas.impl.v2.image.data.ImageData;
import com.thedeathlycow.novoatlas.impl.v2.image.io.ImageLoader;
import com.thedeathlycow.novoatlas.impl.v2.image.sampler.ImageSampler;
import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;
import org.jspecify.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class MultiImageRectangleSampler implements ImageSampler
{
    private static final Codec<List<ImageEntry>> entryListCodec
        = Codec.list(ImageEntry.CODEC.codec()).validate(provider -> {
        int min_x = Integer.MAX_VALUE;
        int max_x = Integer.MIN_VALUE;
        int min_z = Integer.MAX_VALUE;
        int max_z = Integer.MIN_VALUE;
        LongOpenHashSet set = new LongOpenHashSet();
        for (ImageEntry imageEntry : provider) {
            if (imageEntry.x < min_x) {
                min_x = imageEntry.x;
            }
            if (imageEntry.x > max_x) {
                max_x = imageEntry.x;
            }
            if (imageEntry.z < min_z) {
                min_z = imageEntry.z;
            }
            if (imageEntry.z > max_z) {
                max_z = imageEntry.z;
            }
            if (!set.add(_pack(imageEntry.x, imageEntry.z))) {
                return DataResult.error(() -> "Duplicate image entry at %d %d".formatted(
                    imageEntry.x,
                    imageEntry.z
                ));
            }
        }

        // TODO: We should validate that all regions given actually exist.
        // All we do here is validate that an entry exists, not whether the
        // actual data it points to exists.
        // If an image is missing and we attempt to load it, the game will
        // crash at runtime. It would be better to check it here, and have
        // it show up as "datapack vailed to load" before users can even
        // enter the world.
        for (int z = min_z; z <= max_z; z++) {
            for (int x = min_x; x <= max_x; x++) {
                long l = _pack(x, z);
                if (!set.contains(l)) {
                    int finalX = x;
                    int finalZ = z;
                    return DataResult.error(
                        () -> "Missing entry at %d %d".formatted(
                            finalX,
                            finalZ
                        )
                    );
                }
            }
        }
        return DataResult.success(provider);
    });

    public static final MapCodec<MultiImageRectangleSampler> CODEC
        = RecordCodecBuilder.mapCodec(
        instance -> instance.group(
                ImageLoader.CODEC.fieldOf("loader").forGetter(i -> i.loader),
                ExtraCodecs.POSITIVE_INT.fieldOf("size_px").forGetter(i -> i.regionWidthPx),
                entryListCodec.fieldOf("images").forGetter(i -> new ArrayList<>(i.entries.values()))
            )
            .apply(instance, MultiImageRectangleSampler::new)
    );

    protected final Holder<ImageLoader> loader;
    protected final int regionWidthPx;
    protected final Long2ObjectMap<ImageEntry> entries;

    protected final int regionsWidth;
    protected final int regionsHeight;

    private final Logger logger;

    protected MultiImageRectangleSampler(
        Holder<ImageLoader> loader,
        int regionWidthPx,
        List<ImageEntry> entries
    ) {
        if (loader == null) {
            throw new IllegalArgumentException("loader must not be null");
        }
        if (regionWidthPx <= 0) {
            throw new IllegalArgumentException("regionWidthPx must be > 0");
        }
        if (entries == null) {
            throw new IllegalArgumentException("entries must not be null");
        }

        if (entries.isEmpty()) {
            throw new IllegalArgumentException("entries must not be empty");
        }

        this.loader = loader;
        this.logger
            = LoggerFactory.getLogger(
            this.getClass().getName()
                + "_"
                + loader.getRegisteredNameIfPresent().orElse("??")
        );

        this.regionWidthPx = regionWidthPx;
        Long2ObjectMap<ImageEntry> map = new Long2ObjectOpenHashMap<>();
        LongOpenHashSet set = new LongOpenHashSet();

        int min_x = Integer.MAX_VALUE;
        int max_x = Integer.MIN_VALUE;
        int min_z = Integer.MAX_VALUE;
        int max_z = Integer.MIN_VALUE;
        for (ImageEntry imageEntry : entries) {
            long key = _pack(imageEntry.x, imageEntry.z);

            if (set.contains(key)) {
                throw new IllegalArgumentException("Duplicate entry at %d %d".formatted(
                    imageEntry.x,
                    imageEntry.z
                ));
            }
            set.add(key);

            if (imageEntry.x < min_x) {
                min_x = imageEntry.x;
            }
            if (imageEntry.x > max_x) {
                max_x = imageEntry.x;
            }
            if (imageEntry.z < min_z) {
                min_z = imageEntry.z;
            }
            if (imageEntry.z > max_z) {
                max_z = imageEntry.z;
            }
            map.put(key, imageEntry);
        }

        for (int z = min_z; z <= max_z; z++) {
            for (int x = min_x; x <= max_x; x++) {
                if (!set.contains(_pack(x, z))) {
                    throw new IllegalArgumentException("Missing entry at %d %d".formatted(
                        x,
                        z
                    ));
                }
            }
        }

        this.regionsWidth = max_x - min_x + 1;
        this.regionsHeight = max_z - min_z + 1;

        this.entries = map;

        ImageCacheCleaner.INSTANCE.add(this);
    }

    @Override
    public int getPixelValue(int pixelX, int pixelZ) {
        assert pixelX >= 0;
        assert pixelZ >= 0;
        assert pixelX < this.width();
        assert pixelZ < this.height();

        int rwidth = this.regionWidthPx;

        int region_x = Math.floorDiv(pixelX, rwidth);
        int region_z = Math.floorDiv(pixelZ, rwidth);
        int offset_x = Math.floorMod(pixelX, rwidth);
        int offset_z = Math.floorMod(pixelZ, rwidth);

        return this.getRegionAt(region_x, region_z)
            .getPixelValue(offset_x, offset_z);
    }

    @Override
    public int width() {
        return this.regionsWidth * this.regionWidthPx;
    }

    @Override
    public int height() {
        return this.regionsHeight * this.regionWidthPx;
    }

    @Override
    public MapCodec<? extends ImageSampler> codec() {
        return CODEC;
    }

    public void cleanOld(long oldestLegalMs) {
        int size = this.entries.size();
        if (size == 0) {
            return;
        }

        int count = 0;
        for (ImageEntry entry : this.entries.values()) {
            if (
                entry.getImageDataWithoutUpdate() != null
                    && entry.lastAccessedTimeMs < oldestLegalMs
            ) {
                // The imagedata will eventually be reclaimed by the garbage
                // collector.
                entry.setImageData(null);
                count++;
            }
        }

        if (this.logger.isInfoEnabled() /*&& count > 0*/) {
            this.logger.info("{} entries in this sampler were nulled", count);
        }
    }

    protected ImageData getRegionAt(int regionX, int regionZ) {
        long key = _pack(regionX, regionZ);
        ImageEntry entry = this.entries.get(key);
        assert entry != null;

        ImageData data = entry.getImageData();

        if (data == null) {
            data = this.loader.value().get(entry.imageId).join();
            assert data != null;
            entry.setImageData(data);
        }

        return data;
    }

    private static long _pack(int x, int z) {
        return (((long) x) << 32) | (z & 0xffffffffL);
    }

    private static int _unpack_x(long l) {
        return (int) (l >> 32);
    }

    private static int _unpack_z(long l) {
        return (int) l;
    }

    protected static final class ImageEntry
    {
        public static final MapCodec<ImageEntry>
            CODEC
            = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.INT.listOf(2, 2).fieldOf("pos").forGetter(i -> {
                ArrayList<Integer> list = new ArrayList<>();
                list.add(i.x);
                list.add(i.z);
                return list;
            }),
            Identifier.CODEC.fieldOf("image_id").forGetter(i -> i.imageId)
        ).apply(
            instance,
            ImageEntry::fromList
        ));

        public final int x;
        public final int z;
        public final Identifier imageId;

        // These fields aren't in the codec on purpose.
        @Nullable
        private ImageData imageData;
        private long lastAccessedTimeMs;

        private static ImageEntry fromList(
            List<Integer> list,
            Identifier imageId
        ) {
            // TODO: This is kinda silly?
            int x = list.get(0);
            int z = list.get(1);
            return new ImageEntry(x, z, imageId);
        }

        public ImageEntry(int x, int z, Identifier imageId) {
            // NOTE: At this time, we *do* accept negative numbers for the sake
            // of the LTRB sampler.
            this.x = x;
            this.z = z;
            this.imageId = imageId;
        }

        @Nullable
        public ImageData getImageData() {
            this.lastAccessedTimeMs = System.currentTimeMillis();
            return this.imageData;
        }

        @Nullable
        public ImageData getImageDataWithoutUpdate() {
            return this.imageData;
        }

        public void setImageData(@Nullable ImageData imageData) {
            this.lastAccessedTimeMs = System.currentTimeMillis();
            this.imageData = imageData;
        }
    }
}