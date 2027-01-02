package org.balinhui.stayAwakeSpwmod;

import com.xuncorp.spw.workshop.api.PlaybackExtensionPoint;
import org.pf4j.Extension;

import java.util.concurrent.*;

@Extension
public class PlaybackExtension implements PlaybackExtensionPoint {
    private static final long DEBOUNCE_S = 3;

    private static ScheduledExecutorService scheduler;
    private static ScheduledFuture<?> pendingFlush = null;

    @Override
    public void onIsPlayingChanged(boolean isPlaying) {
        if (!MainPlugin.isWindows) return;

        if (pendingFlush != null) {
            pendingFlush.cancel(false);
        }
        pendingFlush = scheduler.schedule(
                () -> StayAwakeStateManager.setCondition("isPlaying", isPlaying),
                DEBOUNCE_S, TimeUnit.SECONDS
        );
    }

    public static void init() {
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            var t = new Thread(r, "Playing Change Thread");
            t.setDaemon(true);
            return t;
        });
        pendingFlush = null;
    }

    public static void close() {
        if (pendingFlush != null) pendingFlush.cancel(true);
        scheduler.shutdownNow();
        scheduler = null;
    }
}
