package dev.aidanbooth.superreport.configs;

import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigUpdaterTest {

    private static final Path DEFAULTS = Paths.get("src/main/resources/config.yml");
    // The config.yml that 2.1 came with, before warns
    private static final Path OLD = Paths.get("src/test/resources/config-2.1.yml");

    @TempDir
    Path folder;

    private static String text(Path path) throws IOException {
        return new String(Files.readAllBytes(path), StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    private static String update(String current) throws IOException {
        return ConfigUpdater.addSection(current, text(DEFAULTS), "DiscordBot", "WarnMessage", "MuteMessage");
    }

    private static YamlConfiguration parse(String text) throws Exception {
        YamlConfiguration config = new YamlConfiguration();
        config.loadFromString(text);
        return config;
    }

    // Every line that was there is still there, in the same order
    private static void assertKept(String before, String after) {
        List<String> left = new ArrayList<>(Arrays.asList(before.split("\n", -1)));
        for (String line : after.split("\n", -1)) {
            if (!left.isEmpty() && left.get(0).equals(line)) left.remove(0);
        }
        assertTrue(left.isEmpty(), "Lost: " + left);
    }

    @Test
    void addsWarnsToA21Config() throws Exception {
        String old = text(OLD).replace("TOKENHERE", "my-token");
        String updated = update(old);

        assertKept(old, updated);
        YamlConfiguration config = parse(updated);
        assertEquals("my-token", config.getString("DiscordBot.Token"));
        assertEquals(parse(text(DEFAULTS)).getConfigurationSection("DiscordBot.WarnMessage").getValues(true).toString(),
                config.getConfigurationSection("DiscordBot.WarnMessage").getValues(true).toString());
        assertTrue(updated.contains("#               {warn.reason} {warn.points} {server}\n  WarnMessage:"));
        assertTrue(updated.indexOf("  MuteMessage:") < updated.indexOf("  WarnMessage:"));
        assertTrue(updated.indexOf("  WarnMessage:") < updated.indexOf("  Status:"));
    }

    @Test
    void onlyAddsItOnce() throws Exception {
        String updated = update(text(OLD));
        assertEquals(updated, update(updated));
        // Someone's own version is left alone, even if it's missing settings
        String own = "DiscordBot:\n  WarnMessage:\n    ChannelID: '5'\n";
        assertEquals(own, update(own));
    }

    @Test
    void followsTheFilesOwnIndent() throws Exception {
        String updated = update("DiscordBot:\n    Enabled: true\n    MuteMessage:\n        ChannelID: '5'\nOther: 1");
        YamlConfiguration config = parse(updated);
        assertEquals("CHANNELIDHERE", config.getString("DiscordBot.WarnMessage.ChannelID"));
        assertEquals("5", config.getString("DiscordBot.MuteMessage.ChannelID"));
        assertEquals(1, config.getInt("Other"));
    }

    @Test
    void leavesConfigsItCantUpdateAlone() throws Exception {
        for (String text : new String[]{"", "MySQL:\n  host: a\n", "DiscordBot: {Enabled: true}\n", "DiscordBot:\n\tbroken: [\n"}) {
            assertEquals(text, update(text));
        }
    }

    @Test
    void keepsTheFilesBytes() throws Exception {
        File file = folder.resolve("config.yml").toFile();
        String old = "ServerName: \"Sürvival ✔\"\r\nDiscordBot:\r\n  Enabled: true\r\n# end\r\n";
        Files.write(file.toPath(), old.getBytes(StandardCharsets.UTF_8));

        try (InputStream defaults = Files.newInputStream(DEFAULTS)) {
            assertTrue(ConfigUpdater.addSection(file, defaults, "DiscordBot", "WarnMessage", "MuteMessage"));
        }
        String updated = new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8);
        assertTrue(updated.startsWith("ServerName: \"Sürvival ✔\"\r\nDiscordBot:\r\n  Enabled: true\r\n\r\n"));
        assertTrue(updated.endsWith("\r\n# end\r\n"));
        assertFalse(updated.replace("\r\n", "").contains("\n"));
        assertEquals(1, folder.toFile().list().length);
    }
}
