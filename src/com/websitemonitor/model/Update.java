package com.websitemonitor.model;

import java.time.LocalDateTime;

public class Update {
    private final LocalDateTime detectedAt;
    private final String changeSummary;

    public Update(LocalDateTime detectedAt, String changeSummary) {
        this.detectedAt = detectedAt;
        this.changeSummary = changeSummary;
    }

    public LocalDateTime getDetectedAt() {
        return detectedAt;
    }

    public String getChangeSummary() {
        return changeSummary;
    }

    public Update detect() {
        return this;
    }
}