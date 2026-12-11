package com.acooldog.toolbox.mystery.domain;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public final class MysteryFeatureConfig {
    private final boolean enabled;
    private final MysteryEntryPolicy entryPolicy;
    private final List<CheckpointRouteMapping> mappings;

    public MysteryFeatureConfig() {
        this(false, MysteryEntryPolicy.NEAREST_POINT, Collections.emptyList());
    }

    public MysteryFeatureConfig(boolean enabled, MysteryEntryPolicy entryPolicy,
            List<CheckpointRouteMapping> mappings) {
        this.enabled = enabled;
        this.entryPolicy = entryPolicy == null ? MysteryEntryPolicy.NEAREST_POINT : entryPolicy;
        if (mappings == null) {
            this.mappings = Collections.emptyList();
        } else {
            List<CheckpointRouteMapping> copy = new ArrayList<>(mappings);
            copy.forEach(Objects::requireNonNull);
            this.mappings = Collections.unmodifiableList(copy);
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public MysteryEntryPolicy getEntryPolicy() {
        return entryPolicy;
    }

    public List<CheckpointRouteMapping> getMappings() {
        return mappings;
    }

    public String findRouteIdForCheckpoint(String checkpointName) {
        if (checkpointName == null || checkpointName.trim().isEmpty()) {
            return null;
        }
        String name = checkpointName.trim();
        for (CheckpointRouteMapping mapping : mappings) {
            if (mapping.getCheckpointName().equals(name)) {
                return mapping.getRouteId();
            }
        }
        return null;
    }

    public boolean isActiveAndConfigured() {
        return enabled && !mappings.isEmpty();
    }
}
