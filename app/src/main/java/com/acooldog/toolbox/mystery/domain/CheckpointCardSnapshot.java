package com.acooldog.toolbox.mystery.domain;

import java.util.List;

public final class CheckpointCardSnapshot {
    private final boolean recognizedRunCard;
    private final boolean hasPendingAllocation;
    private final List<String> activeCheckpoints;
    private final List<String> completedCheckpoints;

    public CheckpointCardSnapshot(boolean recognizedRunCard, boolean hasPendingAllocation,
            List<String> activeCheckpoints, List<String> completedCheckpoints) {
        this.recognizedRunCard = recognizedRunCard;
        this.hasPendingAllocation = hasPendingAllocation;
        this.activeCheckpoints = List.copyOf(activeCheckpoints);
        this.completedCheckpoints = List.copyOf(completedCheckpoints);
    }

    public boolean isRecognizedRunCard() {
        return recognizedRunCard;
    }

    public boolean hasPendingAllocation() {
        return hasPendingAllocation;
    }

    public List<String> getActiveCheckpoints() {
        return activeCheckpoints;
    }

    public List<String> getCompletedCheckpoints() {
        return completedCheckpoints;
    }
}
