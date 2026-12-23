package dev.aidanbooth.superreport.pipeline.data;

import dev.aidanbooth.superreport.database.model.Punishment;
import dev.aidanbooth.superreport.database.model.PunishmentType;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Which automatic punishments /unwarn lifts along with a warn
class UndoneByTest {

    private static final long HOUR = 3600000;
    private final long now = System.currentTimeMillis();
    private final UUID bob = UUID.randomUUID();
    private final UUID staff = UUID.randomUUID();

    // Times are hours from now. points is what a warn is worth, or the threshold behind a ban or mute
    private Punishment punishment(PunishmentType type, int issued, int expires, int points) {
        return new Punishment(UUID.randomUUID(), type, bob, "Spamming", staff, now + issued * HOUR,
                now + expires * HOUR, null, null, null, null, "lobby", points);
    }

    private Punishment warn(int issued, int points) {
        return punishment(PunishmentType.WARN, issued, 100, points);
    }

    private static List<Punishment> undone(Punishment warn, Punishment... history) {
        return WarnThreshold.undoneBy(warn, Arrays.asList(history));
    }

    @Test
    void liftsWhatTheWarnLedTo() {
        Punishment first = warn(-3, 2);
        Punishment second = warn(-2, 2);
        Punishment mute = punishment(PunishmentType.MUTE, -2, 5, 4);
        // Either one takes them under 4, not just the last
        assertEquals(Collections.singletonList(mute), undone(first, mute, second, first));
        assertEquals(Collections.singletonList(mute), undone(second, mute, second, first));
    }

    @Test
    void keepsItIfTheOtherWarnsWereEnough() {
        Punishment small = warn(-3, 1);
        assertEquals(Collections.emptyList(), undone(small, small, warn(-2, 4), punishment(PunishmentType.MUTE, -2, 5, 4)));
        // Not enough at the time, but newer warns make up for it
        Punishment old = warn(-3, 4);
        assertEquals(Collections.emptyList(), undone(old, old, punishment(PunishmentType.BAN, -2, 5, 4), warn(-1, 4)));
    }

    @Test
    void onlyLiftsTheOnesNoLongerReached() {
        Punishment first = warn(-3, 4);
        Punishment mute = punishment(PunishmentType.MUTE, -3, 5, 4);
        Punishment second = warn(-2, 6);
        Punishment ban = punishment(PunishmentType.BAN, -2, 5, 10);
        assertEquals(Collections.singletonList(ban), undone(second, first, mute, second, ban));
    }

    @Test
    void keepsPunishmentsFromStaffAndOnesAlreadyOver() {
        Punishment warn = warn(-3, 4);
        Punishment lifted = punishment(PunishmentType.MUTE, -2, 5, 4).lifted(staff, now, null);
        assertEquals(Collections.emptyList(), undone(warn, warn, lifted,
                punishment(PunishmentType.BAN, -2, 5, 0), punishment(PunishmentType.MUTE, -2, -1, 4)));
    }

    @Test
    void expiredPointsAndNewerWarnsDontLiftIt() {
        // Has run out since, but counted when the ban was given
        Punishment expired = punishment(PunishmentType.WARN, -5, -1, 4);
        Punishment ban = punishment(PunishmentType.BAN, -2, 5, 4);
        Punishment newer = warn(-1, 1);
        assertEquals(Collections.emptyList(), undone(newer, expired, ban, newer));
        // Removing the expired one still undoes the ban it caused
        assertEquals(Collections.singletonList(ban), undone(expired, expired, ban, newer));
    }
}
