package org.balinhui.stayAwakeSpwmod.services;

import java.util.List;

public class ServicesManager {
    private final List<Service> services;

    private static ServicesManager manager;

    private ServicesManager() {
        services = List.of(
                new StayAwakeService(),
                new CheckWindowService()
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
            for (Service service : services) {
                service.init();
            }
        } catch (RuntimeException e) {
            return false;
        }
        return true;
    }

    public void closeAll() {
        services.forEach(Service::close);
    }

    public <T> T getService(Class<T> clazz) {
        for (Service service : services) {
            if (clazz.isInstance(service)) {
                return clazz.cast(service);
            }
        }
        throw new RuntimeException("此服务不存在");
    }

    public static synchronized void shutdown() {
        if (manager != null) {
            manager.closeAll();
            manager = null;
        }
    }
}
