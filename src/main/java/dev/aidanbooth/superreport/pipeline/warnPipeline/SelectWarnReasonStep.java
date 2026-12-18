package dev.aidanbooth.superreport.pipeline.warnPipeline;

import dev.aidanbooth.superreport.Main;
import dev.aidanbooth.superreport.pipeline.PipelineStep;
import dev.aidanbooth.superreport.pipeline.PipelineStepResult;
import dev.aidanbooth.superreport.pipeline.data.PunishmentDraft;
import dev.aidanbooth.superreport.pipeline.warnPipeline.inventories.WarnInventory;
import dev.aidanbooth.superreport.utils.GetDuration;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

public class SelectWarnReasonStep implements PipelineStep<PunishmentDraft> {
    private Main plugin = Main.getPlugin(Main.class);
    private final WarnInventory warnInventory = new WarnInventory();

    @Override
    public Inventory open(InventoryHolder holder, Player player, PunishmentDraft data) {
        return warnInventory.create(holder, data.getReportedName());
    }

    @Override
    public PipelineStepResult handleClick(Player player, PunishmentDraft data, InventoryClickEvent event) {
        if (!plugin.getWarnMenuConfig().config().getBoolean("WarnMenu.Items.Slot." + event.getSlot() + ".Option"))
            return PipelineStepResult.STAY;

        ItemStack item = event.getCurrentItem();
        if (item == null || !item.hasItemMeta()) return PipelineStepResult.STAY;

        // Reason is optional in the config, older files only have a Name
        String reason = plugin.getWarnMenuConfig().config().getString("WarnMenu.Items.Slot." + event.getSlot() + ".Reason");
        if (reason == null || reason.trim().isEmpty()) reason = ChatColor.stripColor(item.getItemMeta().getDisplayName());
        data.setReason(reason);
        data.setDuration(GetDuration.PERMANENT);
        return PipelineStepResult.COMPLETE;
    }
}
