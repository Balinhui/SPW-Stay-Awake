package org.balinhui.stayAwakeSpwmod.services;

import org.balinhui.stayAwakeSpwmod.MainPlugin;

import java.util.Map;

public class ServicesManager {
    private final Map<Service, StartCondition> services;

    private static ServicesManager manager;

    private ServicesManager() {
        services = Map.of(
                new StayAwakeService(), () -> true,
                new CheckWindowService(), () -> MainPlugin.config.get("checkWindow.enabled", true)
        );
    }

    public static ServicesManager getManager() {
        if (manager == null) {
            manager = new ServicesManager();
        }
        return manager;
    }

    /**
     * 初始化所有的服务
     * @return 如果有服务异常则返回<code>false</code>，正常返回<code>true</code>
     */
    public boolean initAll() {
        try {
            for (Map.Entry<Service, StartCondition> serviceEntry : services.entrySet()) {
                if (serviceEntry.getValue().condition()) {
                    serviceEntry.getKey().init();
                }
            }
        } catch (RuntimeException e) {
            return false;
        }
        return true;
    }

    public void closeAll() {
        services.forEach((service, _) -> service.close());
    }

    public <T extends Service> boolean start(Class<T> service) {
        Service serviceInstance = getService0(service);
        try {
            serviceInstance.init();
        } catch (RuntimeException e) {
            return false;
        }
        return true;
    }

    public <T extends Service> void close(Class<T> service) {
        Service serviceInstance = getService0(service);
        serviceInstance.close();
    }

    private <T extends Service> Service getService0(Class<T> clazz) {
        for (Map.Entry<Service, StartCondition> serviceEntry : services.entrySet()) {
            if (clazz.isInstance(serviceEntry.getKey())) {
                return serviceEntry.getKey();
            }
        }
        throw new RuntimeException("此服务不存在");
    }

    public <T extends Service> T getService(Class<T> clazz) {
        return clazz.cast(getService0(clazz));
    }

    public static synchronized void shutdown() {
        if (manager != null) {
            manager.closeAll();
            manager = null;
        }
    }

    @FunctionalInterface
    public interface StartCondition {
        boolean condition();
    }
}
