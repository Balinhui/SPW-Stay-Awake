package org.balinhui.stayAwakeSpwmod;

import com.xuncorp.spw.workshop.api.PluginContext;
import com.xuncorp.spw.workshop.api.PluginPermission;
import com.xuncorp.spw.workshop.api.SpwPlugin;
import com.xuncorp.spw.workshop.api.WorkshopApi;
import com.xuncorp.spw.workshop.api.config.ConfigHelper;
import com.xuncorp.spw.workshop.api.config.ConfigManager;
import org.balinhui.stayAwakeSpwmod.services.CheckWindowService;
import org.balinhui.stayAwakeSpwmod.services.ServicesManager;
import org.balinhui.stayAwakeSpwmod.tools.Toast;
import org.jspecify.annotations.NonNull;

import java.util.function.Consumer;

public class MainPlugin extends SpwPlugin {

    public static boolean isWindows;

    private static final ConfigManager manager = WorkshopApi.manager().createConfigManager();
    public static ConfigHelper config;

    private static final Consumer<ConfigHelper> listener = config -> {
        boolean enabled = config.get("checkWindow.enabled", true);
        if (enabled) {
            boolean result = ServicesManager.getManager().start(CheckWindowService.class);
            if (!result) {
                Toast.error("启用此服务失败，请重试");
                config.set("checkWindow.enabled", false);
                config.save();
            }
        } else {
            ServicesManager.getManager().close(CheckWindowService.class);
            StayAwakeStateManager.setCondition("isShowing", true);
        }
    };

    public MainPlugin(@NonNull PluginContext pluginContext) {
        super(pluginContext);
    }

    @Override
    public void start() {
        isWindows = System.getProperty("os.name").contains("Windows");
        if (isWindows)
            Toast.succeed("已为 Windows 系统启用");
        else Toast.warned("非 Windows 系统，将不启用功能");

        if (!isWindows) return;

        PlaybackExtension.init();

        // 检查权限
        if (!WorkshopApi.manager().isPermissionGranted(PluginPermission.LIBRARY_READ)) {
            Toast.warned("未授予库读取权限，无法获取窗口名。若桌面上存在其它Java窗口，会导致识别出错");
        }

        // 获取配置
        config = manager.getConfig();
        // 监听配置
        manager.addConfigChangeListener(listener);

        // 重置状态管理
        StayAwakeStateManager.reset();

        var result = ServicesManager.getManager().initAll();
        if (!result) {
            Toast.error("部分服务未加载成功，插件无法使用");
            stop();
            isWindows = false; // 通过将 isWindows 设为 false ，防止 Playback 状态改变时依然调用后续逻辑
            return;
        }

        StayAwakeStateManager.setCondition(
                "isPlaying",
                WorkshopApi.playback().isPlaying()
        );
        //WorkshopApi.playback().pause();
    }

    @Override
    public void stop() {
        if (!isWindows) return;
        PlaybackExtension.close();
        // 卸载监听
        manager.removeConfigChangeListener(listener);
        ServicesManager.shutdown();
        Toast.succeed("已关闭功能");
    }
}
