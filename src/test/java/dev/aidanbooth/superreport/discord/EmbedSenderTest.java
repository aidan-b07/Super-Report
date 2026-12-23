package dev.aidanbooth.superreport.discord;

import dev.aidanbooth.superreport.database.model.Punishment;
import dev.aidanbooth.superreport.database.model.PunishmentType;
import dev.aidanbooth.superreport.utils.PlayerUtils;
import net.dv8tion.jda.api.entities.MessageEmbed;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class EmbedSenderTest {

    // The console stands in for both players, as looking up a real name needs a running server
    private static Map<String, String> placeholders(PunishmentType type, int points) {
        Punishment punishment = Punishment.issue(type, PlayerUtils.CONSOLE, "Griefing", PlayerUtils.CONSOLE, null, null, "lobby", points);
        return EmbedSender.punishmentPlaceholders(punishment, "Test Server", uuid -> null);
    }

    @Test
    void theDefaultWarnEmbedShowsItsPoints() {
        YamlConfiguration config = YamlConfiguration.loadConfiguration(new File("src/main/resources/config.yml"));
        EmbedTemplate warn = new EmbedTemplate(config.getConfigurationSection("DiscordBot.WarnMessage"));

        MessageEmbed embed = warn.build(placeholders(PunishmentType.WARN, 3));

        assertEquals(4, embed.getFields().size());
        assertEquals("Griefing", embed.getFields().get(2).getValue());
        assertEquals("Points", embed.getFields().get(3).getName());
        assertEquals("3", embed.getFields().get(3).getValue());
    }

    @Test
    void bansHaveNoPoints() {
        assertFalse(placeholders(PunishmentType.BAN, 0).containsKey("ban.points"));
    }
}
