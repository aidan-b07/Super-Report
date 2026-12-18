package dev.aidanbooth.superreport.configs;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class WarnMenuConfig extends ConfigFile {
    private static final int MAX_POINTS = 3;

    public WarnMenuConfig() {
        setup("WarnMenu.yml");
    }

    @Override
    protected void addDefaults() {
        config().set("WarnMenu.Title", "&8Warn » {player}");
        config().set("WarnMenu.Size", 45);
        config().set("WarnMenu.Items.Fill.Material", "black_stained_glass_pane");
        config().set("WarnMenu.Items.Fill.Name", " ");

        // Option: false makes an item display only. Head: shows that player's skin on a player_head
        String info = "WarnMenu.Items.Slot.4";
        config().set(info + ".Material", "player_head");
        config().set(info + ".Head", "{player}");
        config().set(info + ".Name", "&e&lWarning &f{player}");
        config().set(info + ".Lore", Arrays.asList(
                "&7Pick the rule {player} broke.",
                "&7Worse offences give more points.",
                "",
                "&e■&8■■ &eMinor &8- &f1 point",
                "&6■■&8■ &6Moderate &8- &f2 points",
                "&c■■■ &cSerious &8- &f3 points"));
        config().set(info + ".Amount", 1);
        config().set(info + ".Option", false);

        // One row per severity, with matching glass at each end
        int[] grid = ReasonsConfig.GRID;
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

    // The glass at both ends of a row, which says how serious the row is
    private void edges(int rowStart, String material, String name, String lore) {
        for (int slot : new int[]{rowStart, rowStart + 8}) {
            String path = "WarnMenu.Items.Slot." + slot;
            config().set(path + ".Material", material);
            config().set(path + ".Name", name);
            config().set(path + ".Lore", Arrays.asList(lore));
            config().set(path + ".Amount", 1);
            config().set(path + ".Option", false);
        }
    }

    // reason is what gets saved and shown to the player. The stack size matches the points
    private void reason(int slot, String material, String colour, int points, String reason,
                        String about1, String about2, String when1, String when2) {
        String path = "WarnMenu.Items.Slot." + slot;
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
        config().set(path + ".Option", true);
    }

    private static String pointsBar(String colour, int points) {
        StringBuilder bar = new StringBuilder(colour);
        for (int i = 0; i < MAX_POINTS; i++) {
            if (i == points) bar.append("&8");
            bar.append('■');
        }
        return bar.toString();
    }

    @Override
    protected boolean isRequired(String key) {
        // Not the reason slots, so admins can remove reasons
        return key.equals("WarnMenu.Title") || key.equals("WarnMenu.Size") || key.startsWith("WarnMenu.Items.Fill.");
    }
}
