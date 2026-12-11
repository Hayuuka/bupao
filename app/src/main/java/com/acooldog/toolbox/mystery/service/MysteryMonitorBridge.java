package com.acooldog.toolbox.mystery.service;

import android.os.Handler;
import android.os.Looper;

import com.acooldog.toolbox.mystery.domain.OcrTextElement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 单进程会话桥，过期会话和注销后的排队回调均不能触达 UI。 */
public final class MysteryMonitorBridge {
    public interface Listener {
        void onOcrElements(List<OcrTextElement> elements);

        void onMonitoringStopped(boolean failed);
    }

    private static final MysteryMonitorBridge INSTANCE = new MysteryMonitorBridge();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private Listener listener;
    private long sessionId;
    private boolean monitoring;

    private MysteryMonitorBridge() {
    }

    public static MysteryMonitorBridge getInstance() {
        return INSTANCE;
    }

    public synchronized void registerListener(Listener listener) {
        this.listener = listener;
    }

    public synchronized void unregisterListener(Listener listener) {
        if (this.listener == listener) {
            this.listener = null;
        }
    }

    public synchronized long beginSession() {
        monitoring = true;
        return ++sessionId;
    }

    public synchronized boolean isMonitoring() {
        return monitoring;
    }

    public synchronized long getActiveSessionId() {
        return monitoring ? sessionId : 0;
    }

    public synchronized boolean isCurrentSession(long id) {
        return monitoring && sessionId == id;
    }

    public synchronized void publishElements(long id, List<OcrTextElement> elements) {
        if (!isCurrentSession(id) || listener == null) {
            return;
        }
        Listener recipient = listener;
        List<OcrTextElement> snapshot = Collections.unmodifiableList(new ArrayList<>(elements));
        mainHandler.post(() -> {
            synchronized (MysteryMonitorBridge.this) {
                if (!isCurrentSession(id) || listener != recipient) {
                    return;
                }
            }
            recipient.onOcrElements(snapshot);
        });
    }

    public synchronized void endSession(long id, boolean failed) {
        if (!isCurrentSession(id)) {
            return;
        }
        monitoring = false;
        Listener recipient = listener;
        if (recipient != null) {
            mainHandler.post(() -> {
                synchronized (MysteryMonitorBridge.this) {
                    if (sessionId != id || monitoring || listener != recipient) {
                        return;
                    }
                }
                recipient.onMonitoringStopped(failed);
            });
        }
    }
}
