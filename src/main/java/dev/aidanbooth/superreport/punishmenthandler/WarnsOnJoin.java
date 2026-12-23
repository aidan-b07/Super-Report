package dev.aidanbooth.superreport.punishmenthandler;

import dev.aidanbooth.superreport.Main;
import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

// Shows players any warns they got while they were offline
public class WarnsOnJoin implements Listener {
    private final Main plugin = Main.getPlugin(Main.class);

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        // Wait a couple of seconds so it isn't lost among the server's own join messages
        Bukkit.getScheduler().runTaskLater(plugin, () -> plugin.getPunishmentService().sendMissedWarns(event.getPlayer()), 40L);
    }
}
