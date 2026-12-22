package dev.aidanbooth.superreport.pipeline.punishPipeline.steps;

import dev.aidanbooth.superreport.Main;
import dev.aidanbooth.superreport.configs.ConfigFile;
import dev.aidanbooth.superreport.database.model.PunishmentType;
import dev.aidanbooth.superreport.pipeline.PipelineStep;
import dev.aidanbooth.superreport.pipeline.PipelineStepResult;
import dev.aidanbooth.superreport.pipeline.data.PunishmentDraft;
import dev.aidanbooth.superreport.pipeline.punishPipeline.inventories.ReasonInventory;
import dev.aidanbooth.superreport.pipeline.shared.NavBar;
import dev.aidanbooth.superreport.utils.GetDuration;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

public class ReasonStep implements PipelineStep<PunishmentDraft> {
    private Main plugin = Main.getPlugin(Main.class);
    private ReasonInventory reasonInventory = new ReasonInventory();

    @Override
    public Inventory open(InventoryHolder holder, Player player, PunishmentDraft data) {
        return reasonInventory.create(holder, data);
    }

    @Override
    public PipelineStepResult handleClick(Player player, PunishmentDraft data, InventoryClickEvent event) {
        switch (NavBar.click(event, data.getReason() != null)) {
            case BACK: return PipelineStepResult.BACK;
            // Warns have no duration, so they're done once the reason is picked
            case NEXT: return data.getPunishmentType() == PunishmentType.WARN
                    ? PipelineStepResult.COMPLETE
                    : PipelineStepResult.NEXT;
            default: break;
        }
        ConfigFile config = plugin.getReasonConfig(data.getPunishmentType());
        if (!config.config().contains("Items.Slot." + event.getSlot())) return PipelineStepResult.STAY;

        ItemStack item = event.getCurrentItem();
        if (item == null || !item.hasItemMeta()) return PipelineStepResult.STAY;

        // Reason is optional in the config, older files only have a Name
        String reason = config.config().getString("Items.Slot." + event.getSlot() + ".Reason");
        if (reason == null || reason.trim().isEmpty()) reason = ChatColor.stripColor(item.getItemMeta().getDisplayName());

        data.setReason(reason);

        if(data.getPunishmentType() == PunishmentType.WARN) {
            int days = plugin.getConfig().getInt("PointsExpireAfterDays");
            data.setDuration(days <= 0 ? GetDuration.PERMANENT : days * 86400);
            data.setPoints(config.config().getInt("Items.Slot." + event.getSlot() + ".Points", 1));
            return PipelineStepResult.COMPLETE;
        }

        return PipelineStepResult.NEXT;
    }
}
