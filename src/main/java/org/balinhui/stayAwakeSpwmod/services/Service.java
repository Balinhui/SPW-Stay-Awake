package org.balinhui.stayAwakeSpwmod.services;

public abstract class Service {
    private volatile boolean closed = true;

    protected Service() {}

    public boolean isClosed() {
        return closed;
    }

    public final void init() {
        if (!closed) return;
        closed = false;
        onInit();
    }

    public final void close() {
        if (closed) return; // 防止二次关闭
        try {
            onClose();
        } finally {
            closed = true;
        }
    }

    protected abstract void onInit();

    protected abstract void onClose();
}
