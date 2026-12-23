package dev.aidanbooth.superreport.utils;

import dev.aidanbooth.superreport.database.model.PunishmentType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UsageCountTest {

    @Test
    void countsEachTypeOnce() {
        for (UsageCount count : UsageCount.values()) count.take();

        UsageCount.of(PunishmentType.WARN).add();
        UsageCount.of(PunishmentType.WARN).add();
        UsageCount.of(PunishmentType.BAN).add();

        assertEquals(2, UsageCount.WARNS.take());
        assertEquals(1, UsageCount.BANS.take());
        assertEquals(0, UsageCount.of(PunishmentType.MUTE).take());
        assertEquals(0, UsageCount.REPORTS.take());

        // Already sent, so only new ones count from here
        assertEquals(0, UsageCount.WARNS.take());
        UsageCount.WARNS.add();
        assertEquals(1, UsageCount.WARNS.take());
    }
}
