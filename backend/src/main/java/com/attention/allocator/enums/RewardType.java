package com.attention.allocator.enums;

public enum RewardType {
    SHORT_TERM_HAPPINESS("短期快乐"),
    LONG_TERM_GAIN("长期收益"),
    NO_FEEDBACK("无反馈");

    private final String displayName;

    RewardType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
