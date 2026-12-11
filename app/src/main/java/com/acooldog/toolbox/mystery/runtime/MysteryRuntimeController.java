package com.acooldog.toolbox.mystery.runtime;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.media.projection.MediaProjectionManager;

import com.acooldog.toolbox.R;
import com.acooldog.toolbox.config.SimulationPrefsStore;
import com.acooldog.toolbox.mystery.domain.CheckpointTextParser;
import com.acooldog.toolbox.mystery.domain.MysteryAutoSwitchStateMachine;
import com.acooldog.toolbox.mystery.domain.MysteryFeatureConfig;
import com.acooldog.toolbox.mystery.domain.MysteryRouteSwitchAction;
import com.acooldog.toolbox.mystery.domain.OcrTextElement;
import com.acooldog.toolbox.mystery.service.MysteryMonitorBridge;
import com.acooldog.toolbox.mystery.service.MysteryScreenMonitorService;
import com.acooldog.toolbox.mystery.ui.MysteryPrefsBridge;
import com.acooldog.toolbox.route.domain.model.RouteDefinition;
import com.acooldog.toolbox.route.domain.service.RouteSimulationEngine;

import java.util.List;
import java.util.Objects;

/** 主线程持有，负责授权、监控会话和自动切线的生命周期。 */
public final class MysteryRuntimeController implements MysteryMonitorBridge.Listener {
    public interface Host {
        List<RouteDefinition> getRoutes();

        RouteDefinition getSelectedRoute();

        boolean isSimulating();

        void switchRoute(RouteDefinition route, RouteSimulationEngine.EntryPolicy policy);

        void requestProjectionPermission(Intent intent);

        void showToast(String message);
    }

    private final Context context;
    private final SimulationPrefsStore prefsStore;
    private final Host host;
    private final MysteryMonitorBridge bridge = MysteryMonitorBridge.getInstance();
    private final MysteryAutoSwitchStateMachine stateMachine;
    private MysteryFeatureConfig config;
    private CheckpointTextParser parser;
    private boolean permissionPending;
    private boolean permissionCancelled;
    private boolean destroyed;
    private boolean suppressManualChange;
    private String pendingAutomaticRouteId;
    private String initialRouteId;
    private String observedRouteId;
    private long sessionId;

    public MysteryRuntimeController(Context context, SimulationPrefsStore prefsStore, Host host) {
        this.context = context.getApplicationContext();
        this.prefsStore = prefsStore;
        this.host = host;
        config = MysteryPrefsBridge.load(prefsStore);
        parser = new CheckpointTextParser(config);
        RouteDefinition selected = host.getSelectedRoute();
        initialRouteId = selected == null ? null : selected.getId();
        observedRouteId = initialRouteId;
        stateMachine = new MysteryAutoSwitchStateMachine(initialRouteId, config);
    }

    public void reloadConfig() {
        onConfigUpdated(MysteryPrefsBridge.load(prefsStore));
    }

    public void onSimulationStarting(RouteDefinition initialRoute) {
        if (destroyed) {
            return;
        }
        config = MysteryPrefsBridge.load(prefsStore);
        parser = new CheckpointTextParser(config);
        stateMachine.updateConfig(config);
        initialRouteId = initialRoute == null ? null : initialRoute.getId();
        observedRouteId = initialRouteId;
        pendingAutomaticRouteId = null;
        stateMachine.reset(initialRouteId);
        ensureMonitoring();
    }

    public void onProjectionPermissionResult(int resultCode, Intent data) {
        if (!permissionPending) {
            return;
        }
        permissionPending = false;
        if (destroyed || !host.isSimulating() || !config.isActiveAndConfigured()) {
            return;
        }
        if (permissionCancelled) {
            ensureMonitoring();
            return;
        }
        if (resultCode != Activity.RESULT_OK || data == null) {
            host.showToast(context.getString(R.string.route_mystery_projection_denied));
            return;
        }
        bridge.registerListener(this);
        sessionId = bridge.beginSession();
        Intent serviceIntent = new Intent(context, MysteryScreenMonitorService.class)
                .putExtra(MysteryScreenMonitorService.EXTRA_RESULT_CODE, resultCode)
                .putExtra(MysteryScreenMonitorService.EXTRA_RESULT_DATA, data)
                .putExtra(MysteryScreenMonitorService.EXTRA_SESSION_ID, sessionId);
        try {
            context.startForegroundService(serviceIntent);
        } catch (RuntimeException exception) {
            stopMonitoring();
            host.showToast(context.getString(R.string.route_mystery_projection_stopped));
        }
    }

    @Override
    public void onOcrElements(List<OcrTextElement> elements) {
        if (destroyed || !host.isSimulating() || !config.isActiveAndConfigured()) {
            return;
        }
        MysteryRouteSwitchAction action = stateMachine.onSnapshot(parser.parse(elements));
        if (action.getType() == MysteryRouteSwitchAction.Type.NONE) {
            return;
        }
        RouteDefinition target = findRoute(action.getTargetRouteId());
        if (target == null || target.getPoints().size() < 2) {
            // 领域层只生成决策，实际执行失败时让后续有效卡片重新确认。
            stateMachine.reset(initialRouteId);
            return;
        }
        pendingAutomaticRouteId = target.getId();
        suppressManualChange = true;
        try {
            host.switchRoute(target, MysteryPrefsBridge.toEnginePolicy(action.getEntryPolicy()));
        } catch (IllegalArgumentException exception) {
            pendingAutomaticRouteId = null;
            stateMachine.reset(initialRouteId);
            return;
        } finally {
            suppressManualChange = false;
        }
        int message = action.getType() == MysteryRouteSwitchAction.Type.SWITCH_TO_CHECKPOINT
                ? R.string.route_mystery_switched_to_checkpoint : R.string.route_mystery_returned_initial;
        host.showToast(context.getString(message, action.getCheckpointName(), target.getName()));
    }

    private RouteDefinition findRoute(String routeId) {
        List<RouteDefinition> routes = host.getRoutes();
        if (routes != null) {
            for (RouteDefinition route : routes) {
                if (route.getId().equals(routeId)) {
                    return route;
                }
            }
        }
        RouteDefinition selected = host.getSelectedRoute();
        return selected != null && selected.getId().equals(routeId) ? selected : null;
    }

    /** picker 在执行选择前调用，明确撤销尚未完成的自动切线标记。 */
    public void onManualRouteChanged(String routeId) {
        if (destroyed || suppressManualChange) {
            return;
        }
        pendingAutomaticRouteId = null;
        observedRouteId = routeId;
        initialRouteId = routeId;
        stateMachine.notifyRouteManuallyChanged(routeId);
    }

    /** 引擎在平滑过渡结束时才发布 selectedRoute，不能把延迟通知当成手动切线。 */
    public void onSelectedRouteChanged(String routeId) {
        if (destroyed || Objects.equals(observedRouteId, routeId)) {
            return;
        }
        observedRouteId = routeId;
        if (suppressManualChange || Objects.equals(pendingAutomaticRouteId, routeId)) {
            pendingAutomaticRouteId = null;
            return;
        }
        onManualRouteChanged(routeId);
    }

    public void onConfigUpdated(MysteryFeatureConfig newConfig) {
        if (destroyed) {
            return;
        }
        config = Objects.requireNonNull(newConfig, "newConfig");
        parser = new CheckpointTextParser(config);
        stateMachine.updateConfig(config);
        if (!config.isActiveAndConfigured()) {
            stopMonitoring();
        } else if (host.isSimulating()) {
            ensureMonitoring();
        }
    }

    private void ensureMonitoring() {
        if (destroyed || !host.isSimulating() || !config.isActiveAndConfigured()) {
            return;
        }
        if (bridge.isMonitoring()) {
            sessionId = bridge.getActiveSessionId();
            bridge.registerListener(this);
            return;
        }
        if (permissionPending) {
            return;
        }
        permissionPending = true;
        permissionCancelled = false;
        try {
            MediaProjectionManager manager = context.getSystemService(MediaProjectionManager.class);
            host.showToast(context.getString(R.string.route_mystery_projection_prompt));
            host.requestProjectionPermission(manager.createScreenCaptureIntent());
        } catch (RuntimeException exception) {
            permissionPending = false;
            host.showToast(context.getString(R.string.route_mystery_projection_stopped));
        }
    }

    @Override
    public void onMonitoringStopped(boolean failed) {
        sessionId = 0;
        bridge.unregisterListener(this);
        if (!destroyed && host.isSimulating() && config.isActiveAndConfigured()) {
            host.showToast(context.getString(R.string.route_mystery_projection_stopped));
        }
    }

    public void onSimulationPausedOrStopped() {
        stopMonitoring();
    }

    public void onDestroy() {
        destroyed = true;
        stopMonitoring();
    }

    private void stopMonitoring() {
        permissionCancelled = true;
        bridge.unregisterListener(this);
        bridge.endSession(sessionId, false);
        sessionId = 0;
        context.stopService(new Intent(context, MysteryScreenMonitorService.class));
    }
}
