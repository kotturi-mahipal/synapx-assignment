package com.synapx.claims.model;

public enum RoutingDecision {

    FAST_TRACK("Fast-track"),
    MANUAL_REVIEW("Manual Review"),
    INVESTIGATION_FLAG("Investigation Flag"),
    SPECIALIST_QUEUE("Specialist Queue");

    private final String displayName;

    RoutingDecision(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
