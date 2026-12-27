package org.balinhui.stayAwakeSpwmod;

import org.balinhui.stayAwakeSpwmod.services.ServicesManager;
import org.balinhui.stayAwakeSpwmod.services.StayAwakeService;

import java.util.HashMap;
import java.util.Map;

public class StayAwakeStateManager {
    private static final Map<String, Boolean> INITIAL_CONDITIONS = Map.of(
            "isPlaying", false,
            "isShowing", true
    );

    private static final Map<String, Boolean> conditions = new HashMap<>(INITIAL_CONDITIONS);
    private static boolean awake = false;
    private StayAwakeStateManager() {}

    /**
     * 将 manager 的状态恢复初始
     */
    public static void reset() {
        conditions.clear();
        conditions.putAll(INITIAL_CONDITIONS);
    }

    public static void setCondition(String condition, boolean value) {
        if (value == conditions.get(condition)) return;// 条件未改变，不提醒
        conditions.replace(condition, value);
        notifyToChange();
    }

    private static void notifyToChange() {
        if (judgeConditions()) {
            keepScreenOn();
        } else {
            cancelScreenOn();
        }
    }

    private static boolean judgeConditions() {
        return conditions.get("isPlaying") && conditions.get("isShowing");
    }

    public static void keepScreenOn() {
        if (awake) return;

        ServicesManager.getManager().getService(StayAwakeService.class).stayAwake(true);

        awake = true;
    }

    public static void cancelScreenOn() {
        if (!awake) return;

        ServicesManager.getManager().getService(StayAwakeService.class).stayAwake(false);

        awake = false;
    }
}
