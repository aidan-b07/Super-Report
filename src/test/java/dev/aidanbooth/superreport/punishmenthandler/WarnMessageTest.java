package dev.aidanbooth.superreport.punishmenthandler;

import dev.aidanbooth.superreport.database.model.Punishment;
import dev.aidanbooth.superreport.database.model.PunishmentType;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class WarnMessageTest {

    private final Punishment warn = Punishment.issue(PunishmentType.WARN, UUID.randomUUID(), "Griefing", UUID.randomUUID(),
            null, null, "lobby", 3);

    @Test
    void showsThePointsAndTheTotal() {
        assertEquals("Notch: Griefing +3 (5)",
                PunishmentService.fillWarn("{warner}: {reason} +{points} ({total})", warn, "Notch", 5));
    }

    @Test
    void aMessageFromBeforePointsStillWorks() {
        assertEquals("Warned by Notch for Griefing",
                PunishmentService.fillWarn("Warned by {warner} for {reason}", warn, "Notch", 5));
    }
}
