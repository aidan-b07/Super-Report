package dev.aidanbooth.superreport.pipeline.punishPipeline.inventories;

import dev.aidanbooth.superreport.Main;
import dev.aidanbooth.superreport.configs.ReasonsConfig;
import dev.aidanbooth.superreport.configs.WarnReasonsConfig;
import dev.aidanbooth.superreport.database.model.PunishmentType;
import dev.aidanbooth.superreport.pipeline.data.PunishmentDraft;
import dev.aidanbooth.superreport.pipeline.data.WarnThreshold;
import dev.aidanbooth.superreport.pipeline.shared.NavBar;
import dev.aidanbooth.superreport.utils.MenuItems;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.UnaryOperator;

public class ReasonInventory {
    private Main plugin = Main.getPlugin(Main.class);

    public Inventory create(InventoryHolder holder, PunishmentDraft data) {
        Inventory inventory = build(holder, plugin.getReasonConfig(data.getPunishmentType()), placeholders(data));
        // The bottom corners are always Back and Next, whatever the config puts there.
        // Warns have no duration, so for them Next gives the warn straight away
        boolean warn = data.getPunishmentType() == PunishmentType.WARN;
        if (warn) markThresholds(inventory, data);
        NavBar.add(inventory, data.isTypeFixed() ? null : warn ? "the previous menu" : "ban, mute or warn",
                warn ? "Warn" : "Continue", data.getReason() != null,
                warn ? "&7Warn &f" + data.getReportedName() + " &7for &f" + data.getReason() + "&7."
                     : "&7Keep &f" + data.getReason() + " &7and choose how long it lasts.");
        return inventory;
    }

    // {player} works in every reason menu, {total} (their active warn points) only when warning
    private UnaryOperator<String> placeholders(PunishmentDraft data) {
        String player = data.getReportedName();
        if (data.getPunishmentType() != PunishmentType.WARN) return text -> text.replace("{player}", player);
        String total = activePoints(data);
        return text -> text.replace("{player}", player).replace("{total}", total);
    }

    private String activePoints(PunishmentDraft data) {
        try {
            return String.valueOf(plugin.getPunishments().activePoints(data.getReported()));
        } catch (SQLException e) {
            e.printStackTrace();
            return "Unknown";
        }
    }

    private Inventory build(InventoryHolder holder, ReasonsConfig reasons, UnaryOperator<String> placeholders) {
        FileConfiguration config = reasons.config();
        String fileName = reasons.fileName();

        String title = MenuItems.title(config.getString("Title"), placeholders);
        Inventory inventory = Bukkit.createInventory(holder, config.getInt("Size", 45), title);

        // Decor first, so a reason in the same slot wins
        addSlots(inventory, config, "Decor.Slot", fileName, placeholders);
        addSlots(inventory, config, "Items.Slot", fileName, placeholders);
        if (config.contains("Info.Material")) {
            inventory.setItem(config.getInt("Info.Slot", 4), MenuItems.fromConfig(config, "Info", fileName, placeholders));
        }
        MenuItems.fill(inventory, config, "Fill", fileName);
        return inventory;
    }

    // Adds a red line to each reason that would also get the player banned or muted
    private void markThresholds(Inventory inventory, PunishmentDraft data) {
        WarnReasonsConfig reasons = plugin.getWarnReasonsConfig();
        ConfigurationSection slots = reasons.config().getConfigurationSection("Items.Slot");
        if (slots == null) return;
        // Kept by points, so reasons worth the same don't each ask the database
        Map<Integer, Optional<WarnThreshold>> triggered = new HashMap<>();
        for (String key : slots.getKeys(false)) {
            int slot = Integer.parseInt(key);
            Optional<WarnThreshold> threshold = triggered.computeIfAbsent(reasons.points(slot),
                    points -> plugin.getPunishmentService().triggeredBy(data.getReported(), points));
            if (!threshold.isPresent()) continue;
            String line = plugin.getPunishmentService().thresholdLine(data.getReportedName(), threshold.get());
            inventory.setItem(slot, MenuItems.withLore(inventory.getItem(slot), "", line));
        }
    }

    private static void addSlots(Inventory inventory, FileConfiguration config, String path, String fileName, UnaryOperator<String> placeholders) {
        ConfigurationSection slots = config.getConfigurationSection(path);
        if (slots == null) return;
        for (String key : slots.getKeys(false)) {
            inventory.setItem(Integer.parseInt(key), MenuItems.fromConfig(config, path + "." + key, fileName, placeholders));
        }
    }
}
