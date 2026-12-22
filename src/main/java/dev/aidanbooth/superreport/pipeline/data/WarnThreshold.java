package dev.aidanbooth.superreport.pipeline.data;

import dev.aidanbooth.superreport.database.model.Punishment;
import dev.aidanbooth.superreport.database.model.PunishmentType;
import dev.aidanbooth.superreport.utils.GetDuration;
import org.bukkit.configuration.ConfigurationSection;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

// A number of warn points that gets a player banned or muted automatically, from Thresholds in Warn-Reasons.yml
public final class WarnThreshold {

    private static final int HOUR = 3600;

    private final int points;
    private final PunishmentType type;
    private final int seconds;

    public WarnThreshold(int points, PunishmentType type, int seconds) {
        this.points = points;
        this.type = type;
        this.seconds = seconds;
    }

    // Ones that aren't set up properly are skipped and described to problems, so a typo can't ban anyone
    public static List<WarnThreshold> load(ConfigurationSection section, Consumer<String> problems) {
        List<WarnThreshold> thresholds = new ArrayList<>();
        if (section == null) return thresholds;
        for (String key : section.getKeys(false)) {
            String type = section.getString(key + ".Type", "");
            Object hours = section.get(key + ".Hours");
            if (!key.matches("[1-9]\\d{0,8}")) {
                problems.accept(key + " isn't a whole number of points");
            } else if (!type.equalsIgnoreCase("BAN") && !type.equalsIgnoreCase("MUTE")) {
                problems.accept(key + " needs a Type of BAN or MUTE");
            } else if (!(hours instanceof Number) || ((Number) hours).doubleValue() < 0) {
                problems.accept(key + " needs Hours to be a number, or 0 for permanent");
            } else {
                thresholds.add(new WarnThreshold(Integer.parseInt(key),
                        type.equalsIgnoreCase("BAN") ? PunishmentType.BAN : PunishmentType.MUTE,
                        GetDuration.of(((Number) hours).doubleValue(), HOUR)));
            }
        }
        return thresholds;
    }

    // The threshold passed when a player goes from before to after points. The highest one if there are several
    public static Optional<WarnThreshold> crossed(List<WarnThreshold> thresholds, int before, int after) {
        WarnThreshold highest = null;
        for (WarnThreshold threshold : thresholds) {
            if (threshold.points <= before || threshold.points > after) continue;
            if (highest == null || threshold.points > highest.points) highest = threshold;
        }
        return Optional.ofNullable(highest);
    }

    public int points() { return points; }
    public PunishmentType type() { return type; }

    // Null for permanent, like Punishment
    public Long expiresAt() {
        return seconds == GetDuration.PERMANENT ? null : System.currentTimeMillis() + seconds * 1000L;
    }

    // Whether a ban or mute the player already has lasts at least as long as this one would
    public boolean isCoveredBy(Punishment current) {
        if (current.isPermanent()) return true;
        Long expiresAt = expiresAt();
        return expiresAt != null && current.expiresAt() >= expiresAt;
    }

    // "for 1 day" or "permanently"
    public String duration() {
        return seconds == GetDuration.PERMANENT ? "permanently" : "for " + GetDuration.format(seconds);
    }
}
