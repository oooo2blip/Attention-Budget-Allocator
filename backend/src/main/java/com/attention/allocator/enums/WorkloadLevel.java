package com.attention.allocator.enums;

public enum WorkloadLevel {
    LOW("低", "🟢"),
    MEDIUM("中", "🟡"),
    HIGH("高", "🔴");

    private final String displayName;
    private final String icon;

    WorkloadLevel(String displayName, String icon) {
        this.displayName = displayName;
        this.icon = icon;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getIcon() {
        return icon;
    }

    public double getEnergyConsumptionMultiplier() {
        return switch (this) {
            case LOW -> 0.7;
            case MEDIUM -> 1.0;
            case HIGH -> 1.5;
        };
    }

    public double getBurnoutIncreaseMultiplier() {
        return switch (this) {
            case LOW -> 0.5;
            case MEDIUM -> 1.0;
            case HIGH -> 2.0;
        };
    }
}
