package dev.aidanbooth.superreport.pipeline.data;

import dev.aidanbooth.superreport.database.model.Punishment;
import dev.aidanbooth.superreport.database.model.PunishmentType;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class WarnThresholdTest {

    private final List<String> problems = new ArrayList<>();

    private final List<WarnThreshold> thresholds = Arrays.asList(
            new WarnThreshold(10, PunishmentType.BAN, 604800),
            new WarnThreshold(3, PunishmentType.MUTE, 3600),
            new WarnThreshold(6, PunishmentType.MUTE, 86400));

    private int crossed(int before, int after) {
        return WarnThreshold.crossed(thresholds, before, after).map(WarnThreshold::points).orElse(0);
    }

    private List<WarnThreshold> load(String yaml) throws InvalidConfigurationException {
        YamlConfiguration config = new YamlConfiguration();
        config.loadFromString(yaml);
        return WarnThreshold.load(config.getConfigurationSection("Thresholds"), problems::add);
    }

    @Test
    void onlyCrossingAThresholdTriggersIt() {
        assertEquals(0, crossed(0, 2));
        assertEquals(3, crossed(2, 3));
        assertEquals(3, crossed(2, 4));
        assertEquals(0, crossed(3, 4));
        assertEquals(0, crossed(10, 13));
    }

    @Test
    void theHighestThresholdCrossedWins() {
        assertEquals(6, crossed(2, 7));
        assertEquals(10, crossed(0, 50));
    }

    @Test
    void noThresholdsNeverTrigger() {
        assertFalse(WarnThreshold.crossed(Collections.emptyList(), 0, 100).isPresent());
    }

    @Test
    void readsThresholdsFromTheConfig() throws InvalidConfigurationException {
        List<WarnThreshold> loaded = load("Thresholds:\n  3:\n    Type: MUTE\n    Hours: 24\n  '10':\n    Type: ban\n    Hours: 0\n");

        assertEquals(Collections.emptyList(), problems);
        assertEquals(2, loaded.size());
        assertEquals(3, loaded.get(0).points());
        assertEquals(PunishmentType.MUTE, loaded.get(0).type());
        assertEquals("for 1 day", loaded.get(0).duration());
        assertNotNull(loaded.get(0).expiresAt());
        assertEquals(PunishmentType.BAN, loaded.get(1).type());
        assertEquals("permanently", loaded.get(1).duration());
        assertNull(loaded.get(1).expiresAt());
    }

    @Test
    void skipsBrokenThresholds() throws InvalidConfigurationException {
        // Missing Hours mustn't turn into a permanent ban
        List<WarnThreshold> loaded = load("Thresholds:\n  3:\n    Type: WARN\n    Hours: 1\n  4:\n    Type: BAN\n"
                + "  5:\n    Type: BAN\n    Hours: -1\n  lots:\n    Type: BAN\n    Hours: 1\n  0:\n    Type: BAN\n    Hours: 1\n");

        assertTrue(loaded.isEmpty());
        assertEquals(5, problems.size());
    }

    @Test
    void aLongerPunishmentCoversAThreshold() {
        long now = System.currentTimeMillis();
        WarnThreshold day = new WarnThreshold(6, PunishmentType.MUTE, 86400);
        WarnThreshold permanent = new WarnThreshold(10, PunishmentType.MUTE, -1);

        assertTrue(day.isCoveredBy(mute(null)));
        assertTrue(day.isCoveredBy(mute(now + 2 * 86400000L)));
        assertFalse(day.isCoveredBy(mute(now + 3600000L)));
        assertTrue(permanent.isCoveredBy(mute(null)));
        assertFalse(permanent.isCoveredBy(mute(now + 2 * 86400000L)));
    }

    private static Punishment mute(Long expiresAt) {
        return Punishment.issue(PunishmentType.MUTE, UUID.randomUUID(), "Spamming", UUID.randomUUID(), expiresAt, null, "lobby");
    }

    @Test
    void removingTheSectionTurnsThresholdsOff() throws InvalidConfigurationException {
        assertTrue(load("PointsExpireAfterDays: 30\n").isEmpty());
    }
}
