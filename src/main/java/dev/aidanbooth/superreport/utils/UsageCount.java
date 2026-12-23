package dev.aidanbooth.superreport.utils;

import dev.aidanbooth.superreport.database.model.PunishmentType;

import java.util.concurrent.atomic.AtomicInteger;

// What this server has done since bStats last asked, one line chart each. Only the numbers are kept
public enum UsageCount {
    BANS("bans"),
    MUTES("mutes"),
    WARNS("warns"),
    REPORTS("reports"),
    // Also counted as a ban or mute
    AUTOMATIC_PUNISHMENTS("automatic_punishments");

    private final String chartId;
    private final AtomicInteger count = new AtomicInteger();

    UsageCount(String chartId) {
        this.chartId = chartId;
    }

    public static UsageCount of(PunishmentType type) {
        switch (type) {
            case BAN: return BANS;
            case MUTE: return MUTES;
            default: return WARNS;
        }
    }

    // Has to match the chart's ID on bStats
    public String chartId() { return chartId; }

    public void add() {
        count.incrementAndGet();
    }

    // Starts again from 0, so nothing is sent twice
    public int take() {
        return count.getAndSet(0);
    }
}
