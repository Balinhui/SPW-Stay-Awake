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

    public void initAll() {
        services.forEach(Service::init);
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
        return null;
    }

    public static synchronized void shutdown() {
        if (manager != null) {
            manager.closeAll();
            manager = null;
        }
    }
}
