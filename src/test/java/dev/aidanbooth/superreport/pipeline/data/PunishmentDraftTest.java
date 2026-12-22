package dev.aidanbooth.superreport.pipeline.data;

import dev.aidanbooth.superreport.database.model.PunishmentType;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PunishmentDraftTest {

    // Going back from the confirm screen and choosing warn again, where Next still works
    @Test
    void choosingWarnAgainKeepsItsPoints() {
        PunishmentDraft draft = warn();
        draft.choosePunishment(PunishmentType.WARN);

        assertEquals("Griefing", draft.getReason());
        assertEquals(3, draft.getPoints());
    }

    @Test
    void changingFromWarnToBanClearsIt() {
        PunishmentDraft draft = warn();
        draft.choosePunishment(PunishmentType.BAN);

        assertNull(draft.getReason());
        assertEquals(0, draft.getPoints());
        assertEquals(0, draft.getDuration());
    }

    private static PunishmentDraft warn() {
        PunishmentDraft draft = new PunishmentDraft(UUID.randomUUID());
        draft.choosePunishment(PunishmentType.WARN);
        draft.setReason("Griefing");
        draft.setPoints(3);
        draft.setDuration(2592000);
        return draft;
    }
}
