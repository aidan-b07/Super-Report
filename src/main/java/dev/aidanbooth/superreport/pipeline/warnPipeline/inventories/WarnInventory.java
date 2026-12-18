package dev.aidanbooth.superreport.pipeline.warnPipeline.inventories;

import dev.aidanbooth.superreport.Main;
import dev.aidanbooth.superreport.utils.MenuItems;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.function.UnaryOperator;

public class WarnInventory {
    private static final String FILE = "WarnMenu.yml";
    private Main plugin = Main.getPlugin(Main.class);

    public Inventory create(InventoryHolder holder, String name) {
        FileConfiguration config = plugin.getReportMenuConfig().config();
        UnaryOperator<String> placeholders = text -> text.replace("{player}", name);

        String title = MenuItems.title(config.getString("WarnMenu.Title", "&eWarn » {player}"), placeholders);
        Inventory inventory = Bukkit.createInventory(holder, config.getInt("WarnMenu.Size", 45), title);

        ConfigurationSection slots = config.getConfigurationSection("WarnMenu.Items.Slot");
        if (slots != null) {
            for (String key : slots.getKeys(false)) {
                inventory.setItem(Integer.parseInt(key),
                        MenuItems.fromConfig(config, "WarnMenu.Items.Slot." + key, FILE, placeholders));
            }
        }
        MenuItems.fill(inventory, config, "WarnMenu.Items.Fill", FILE);
        return inventory;
    }
}
