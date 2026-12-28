package com.yanostar.ynsafkguard.config;

import com.google.gson.annotations.SerializedName;

public enum HudPosition {
    @SerializedName("top_left")
    TOP_LEFT("top_left"),
    @SerializedName("top_right")
    TOP_RIGHT("top_right"),
    @SerializedName("bottom_left")
    BOTTOM_LEFT("bottom_left"),
    @SerializedName("bottom_right")
    BOTTOM_RIGHT("bottom_right"),
    @SerializedName("center_lower")
    CENTER_LOWER("center_lower"),
    @SerializedName("center_upper")
    CENTER_UPPER("center_upper");

    private final String id;

    HudPosition(String id) {
        this.id = id;
    }

    public String id() {
        return id;
    }
}
