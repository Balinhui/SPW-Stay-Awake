package org.balinhui.stayAwakeSpwmod.services;

import com.xuncorp.spw.workshop.api.WorkshopApi;
import org.balinhui.stayAwakeSpwmod.StayAwakeStateManager;
import org.balinhui.stayAwakeSpwmod.core.Library;
import org.balinhui.stayAwakeSpwmod.tools.Toast;

import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.MemorySegment;
import java.lang.foreign.ValueLayout;
import java.lang.invoke.MethodHandle;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class CheckWindowService extends Service {

    private static final String className = "SunAwtFrame";

    private Library user32;
    private MethodHandle methodCache;
    private MemorySegment windowClass;
    private ScheduledExecutorService checkWindow;
    
    private boolean enabled = false;

    protected CheckWindowService() {}

    @Override
    public void onInit() {
        user32 = new Library("user32");
        try {
            methodCache = user32.findMethod(
                    "FindWindowA",
                    FunctionDescriptor.of(ValueLayout.JAVA_LONG, ValueLayout.ADDRESS, ValueLayout.ADDRESS)
            );
            windowClass = user32.allocate(className);
        } catch (RuntimeException e) {
            user32.close();
            user32 = null;
            throw e;
        }

        if (user32 != null) {
            checkWindow = Executors.newSingleThreadScheduledExecutor();
            checkWindow.scheduleWithFixedDelay(this::checkTask, 5, 15, TimeUnit.SECONDS);
            enabled = true;
        }
    }

    private void checkTask() {
        try {
            if (!enabled) {
                StayAwakeStateManager.setCondition("isShowing", true);
                return;
            }
            MemorySegment[] windowName = { MemorySegment.NULL };
            getWindowName().ifPresent(w -> windowName[0] = user32.allocate(w));

            long hWnd = (long) user32.call((_, _) ->
                    (long) methodCache.invokeExact(windowClass, windowName[0]));
            StayAwakeStateManager.setCondition("isShowing", hWnd != 0);

        } catch (Throwable e) {
            enabled = false;
            Toast.error("检测窗口失败，终止窗口检测");
        }
    }

    private Optional<String> getWindowName() {
        try {
            var item = WorkshopApi.playback().getCurrentMediaItem();
            if (item != null) {
                String title = item.getTitle();
                String artist = item.getArtist();
                return Optional.of(title + " - " + artist);
            }
            return Optional.empty();
        } catch (Exception e) {
            return Optional.empty();
        }
    }

    @Override
    protected void onClose() {
        if (user32 == null) return;
        checkWindow.shutdown();
        try {
            if (!checkWindow.awaitTermination(30, TimeUnit.MILLISECONDS)) {
                checkWindow.shutdownNow();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            checkWindow.shutdownNow();
        }
        user32.close();
        user32 = null;
        methodCache = null;
        enabled = false;
        checkWindow = null;
    }
}
