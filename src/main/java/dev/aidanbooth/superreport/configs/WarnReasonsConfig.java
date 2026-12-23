package dev.aidanbooth.superreport.configs;

import dev.aidanbooth.superreport.Main;
import dev.aidanbooth.superreport.pipeline.data.WarnThreshold;

import java.util.ArrayList;
import java.util.List;

public class WarnReasonsConfig extends ReasonsConfig {
    private static final int MAX_POINTS = 3;
    private final List<WarnThreshold> thresholds;

    public WarnReasonsConfig() {
        setup("Warn-Reasons.yml");
        // Read once, so a mistake is only logged on startup and reload
        thresholds = WarnThreshold.load(config().getConfigurationSection("Thresholds"), problem ->
                Main.getPlugin(Main.class).getLogger().warning(fileName() + " > Thresholds: " + problem + ", so it was skipped"));
    }

    public List<WarnThreshold> thresholds() {
        return thresholds;
    }

    // How many points the reason in this slot gives
    public int points(int slot) {
        return config().getInt("Items.Slot." + slot + ".Points", 1);
    }

    @Override
    protected void addDefaults() {
        config().options().header("PointsExpireAfterDays: how many days warn points count for. 0 = they never expire\n"
                + "Thresholds: how many points a player needs before they're punished automatically.\n"
                + "Type is BAN or MUTE. Hours is how long it lasts, 0 = permanent");
        config().set("PointsExpireAfterDays", 30);
        threshold(4, "MUTE", 1);
        threshold(6, "MUTE", 24);
        threshold(10, "BAN", 168);

        menu("&8Warn » {player}", "black_stained_glass_pane");
        info("player_head", "&e&lWarning &f{player}",
                "&7Pick the rule {player} broke.",
                "&7Worse offences give more points.",
                "",
                "&e■&8■■ &eMinor &8- &f1 point",
                "&6■■&8■ &6Moderate &8- &f2 points",
                "&c■■■ &cSerious &8- &f3 points",
                "",
                "&7Active points: &f{total}");
        // Shows the warned player's skin
        config().set("Info.Head", "{player}");

        // One row per severity, with matching glass at each end
        int[] grid = GRID;
        edges(9, "yellow_stained_glass_pane", "&e&lMinor", "&71 warn point");
        reason(grid[0], "paper", "&e", 1, "Spamming",
                "Flooding chat, repeating messages",
                "or typing in all caps.",
                "They carry on after being",
                "asked to stop.");
        reason(grid[1], "book", "&e", 1, "Inappropriate Language",
                "Swearing past the server's limits",
                "or sexual messages.",
                "It's a one-off and not aimed",
                "at another player.");
        reason(grid[2], "spider_eye", "&e", 1, "Toxicity",
                "Raging, trash talk or making chat",
                "unpleasant for everyone else.",
                "They're putting others down but",
                "not picking on one person.");

        edges(18, "orange_stained_glass_pane", "&6&lModerate", "&72 warn points");
        reason(grid[3], "name_tag", "&6", 2, "Advertising",
                "Posting other servers, links",
                "or invites.",
                "They shared it on purpose, in",
                "chat or private messages.");
        reason(grid[4], "nether_star", "&6", 2, "Staff Disrespect",
                "Insulting staff or ignoring",
                "what they ask.",
                "It goes past simply disagreeing",
                "with a decision.");
        reason(grid[5], "lead", "&6", 2, "Cross-Teaming",
                "Teaming up with other players",
                "or teams against the rules.",
                "You saw them working together",
                "more than once.");

        edges(27, "red_stained_glass_pane", "&c&lSerious", "&73 warn points");
        reason(grid[6], "skeleton_skull", "&c", 3, "Harassment",
                "Targeting, bullying or following",
                "another player around.",
                "One player keeps being picked on.",
                "Mute or ban if it's severe.");
        reason(grid[7], "tnt", "&c", 3, "Griefing",
                "Breaking, burning or stealing",
                "from builds that aren't theirs.",
                "The damage is small and can be",
                "fixed. Ban for anything bigger.");
        reason(grid[8], "painting", "&c", 3, "Inappropriate Content",
                "Builds, skins, names or signs",
                "that aren't okay for everyone.",
                "They can remove or change it",
                "straight away.");
    }

    private void threshold(int points, String type, int hours) {
        config().set("Thresholds." + points + ".Type", type);
        config().set("Thresholds." + points + ".Hours", hours);
    }

    @Override
    protected boolean isRequired(String key) {
        // Not the thresholds, so admins can remove them
        return key.equals("PointsExpireAfterDays") || super.isRequired(key);
    }

    // The glass at both ends of a row, which says how serious the row is
    private void edges(int rowStart, String material, String name, String lore) {
        decor(rowStart, material, name, lore);
        decor(rowStart + 8, material, name, lore);
    }

    // reason is what gets saved and shown to the player. The stack size matches the points
    private void reason(int slot, String material, String colour, int points, String reason,
                        String about1, String about2, String when1, String when2) {
        String path = "Items.Slot." + slot;
        List<String> lore = new ArrayList<>();
        lore.add("&7" + about1);
        lore.add("&7" + about2);
        lore.add("");
        lore.add("&fWarn when:");
        lore.add("&7" + when1);
        lore.add("&7" + when2);
        lore.add("");
        lore.add("&fWarn points: " + pointsBar(colour, points) + " " + colour + "+" + points);
        lore.add("");
        lore.add("&e» Click to warn {player}");

        config().set(path + ".Material", material);
        config().set(path + ".Name", colour + "&l" + reason);
        config().set(path + ".Reason", reason);
        config().set(path + ".Points", points);
        config().set(path + ".Lore", lore);
        config().set(path + ".Amount", points);
    }

    private static String pointsBar(String colour, int points) {
        StringBuilder bar = new StringBuilder(colour);
        for (int i = 0; i < MAX_POINTS; i++) {
            if (i == points) bar.append("&8");
            bar.append('■');
        }
        return bar.toString();
    }
}
