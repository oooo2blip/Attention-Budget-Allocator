package com.attention.allocator.enums;

public enum TaskType {
    WORK("工作"),
    ENTERTAINMENT("娱乐"),
    LEARNING("学习"),
    SOCIAL("社交");

    private final String displayName;

    TaskType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
