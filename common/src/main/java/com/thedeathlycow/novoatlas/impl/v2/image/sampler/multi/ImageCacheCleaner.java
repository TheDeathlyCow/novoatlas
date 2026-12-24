package com.thedeathlycow.novoatlas.impl.v2.image.sampler.multi;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/*
TODO: This has no way of removing samplers

The way it currently works is that the multi-image sampler adds itself to the
cache through its constructor via a static reference.

I'm not really sure what the lifespan of a sampler looks like in the first
place. But because we do not explicitly dispose samplers, there is nowhere for
it to remove itself.

It doesn't seem necessary to dispose the static instance explicitly, since it
runs on a daemon thread, it will just be cleaned up automatically when the game
exits.

Since we can't remove samplers, if a user repeatedly opens and
closes a world over and over the cache will steadily fill up. However, this
isn't really THAT big of a deal, because the cleaner will clean out unused
samplers and it won't cause much issue.

You can think of the cleaner as a list of lists. As samplers are added, unused
samplers will eventually become empty lists, and iterating over an empty list
is very very fast.

Still, it is right and proper to deal with this.
 */
public final class ImageCacheCleaner
{

    public static final ImageCacheCleaner INSTANCE = new ImageCacheCleaner();

    private final Logger logger
        = LoggerFactory.getLogger(ImageCacheCleaner.class);

    // TODO: Make this configurable.
    // More frequent == more frequent, but faster, work
    // Less frequent == less frequent, but slower, work
    // Optimal value is probably dependent on a lot of things, mainly how many
    // players you have in your world and how often they are running around
    // generating new chunks.
    // If very many chunks are being generated, it is probably worth it to use
    // a more frequent/aggressive value.
    // TODO: It might be possible to also have an "adaptive" mode that becomes
    // aggressive only when many new chunks are being generated.
    private final int legalTimeMs = 2 * 60 * 1000;

    // CopyOnWriteArrayList copies the entire list every time we add/remove an
    // item.
    // This is inefficient, but the only time we'll be writing is when a world
    // is being loaded for the first time in the session.
    // The expected behavior is that we'll be reading way more often than we'll
    // be writing, so the inefficiencies inherent to this situation is okay.
    private final CopyOnWriteArrayList<MultiImageRectangleSampler> samplers
        = new CopyOnWriteArrayList<>();

    private final ScheduledExecutorService scheduler;

    public ImageCacheCleaner() {
        this.scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "NovoAtlas-RegionCacheCleaner");
            // true so that it won't block Minecraft exiting
            t.setDaemon(true);
            return t;
        });

        this.scheduler.scheduleWithFixedDelay(
            this::runOnce,
            this.legalTimeMs,
            this.legalTimeMs,
            TimeUnit.MILLISECONDS
        );
    }

    public void add(MultiImageRectangleSampler sampler) {
        if (this.logger.isDebugEnabled()) {
            this.logger.debug("Adding sampler: {}", sampler);
        }
        this.samplers.add(sampler);
    }

    public void stop() {
        // This is sourced from here:
        // https://docs.oracle.com/en/java/javase/25/docs/api/java.base/java/util/concurrent/ExecutorService.html
        try {
            // This method doesn't actually force ongoing tasks to stop
            // (cooperative shutdown)
            this.scheduler.shutdownNow();

            if (!this.scheduler.awaitTermination(
                this.legalTimeMs,
                TimeUnit.MILLISECONDS
            )) {
                this.logger.error(
                    "Despite multiple attempts to shutdown, ongoing tasks are still ongoing!"
                );
            }
        }
        catch (InterruptedException e) {
            // Preserve interrupt
            Thread.currentThread().interrupt();
        }

        // and one more for the fans
        this.runOnce();
    }

    private void runOnce() {
        long oldest_legal = System.currentTimeMillis() - this.legalTimeMs;
        for (MultiImageRectangleSampler sampler : this.samplers) {
            sampler.cleanOld(oldest_legal);
        }
    }

}