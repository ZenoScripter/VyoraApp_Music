package org.schabi.newpipe.extractor.vyora;

import javax.annotation.Nonnull;

public final class VyoraSponsorBlockSegment {
    private final String category;
    private final double startTime;
    private final double endTime;

    public VyoraSponsorBlockSegment(@Nonnull final String category, final double startTime, final double endTime) {
        this.category = category;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    @Nonnull
    public String getCategory() {
        return category;
    }

    public double getStartTime() {
        return startTime;
    }

    public double getEndTime() {
        return endTime;
    }
}
