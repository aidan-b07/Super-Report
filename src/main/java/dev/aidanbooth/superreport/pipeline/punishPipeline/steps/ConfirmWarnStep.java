package dev.aidanbooth.superreport.pipeline.punishPipeline.steps;

import dev.aidanbooth.superreport.Main;
import dev.aidanbooth.superreport.database.model.PunishmentType;
import dev.aidanbooth.superreport.pipeline.PipelineStep;
import dev.aidanbooth.superreport.pipeline.PipelineStepResult;
import dev.aidanbooth.superreport.pipeline.data.PunishmentDraft;
import dev.aidanbooth.superreport.pipeline.data.WarnThreshold;
import dev.aidanbooth.superreport.pipeline.shared.ConfirmInventory;
import dev.aidanbooth.superreport.utils.MenuItems;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.Arrays;

// Only opened for warns that would also get the player banned or muted
public class ConfirmWarnStep implements PipelineStep<PunishmentDraft> {
    private final Main plugin = Main.getPlugin(Main.class);
    private final ConfirmInventory confirmInventory = new ConfirmInventory();

    @Override
    public Inventory open(InventoryHolder holder, Player player, PunishmentDraft data) {
        String reported = data.getReportedName();
        WarnThreshold threshold = data.getThreshold();
        String alsoPunished = plugin.getPunishmentService().thresholdLine(reported, threshold);

        return confirmInventory.create(holder, "&8Warn » " + reported,
                MenuItems.head(reported, "&f" + reported, Arrays.asList(
                        "&7Reason: &f" + data.getReason(),
                        "&7Warn points: &f+" + data.getPoints(),
                        "",
                        alsoPunished)),
                "the warn reasons", threshold.type() == PunishmentType.BAN ? "Warn and Ban" : "Warn and Mute",
                "&7This warn takes " + reported,
                "&7to " + threshold.points() + " or more warn points.",
                alsoPunished,
                "",
                "&e» Click to confirm");
    }

    @Override
    public PipelineStepResult handleClick(Player player, PunishmentDraft data, InventoryClickEvent event) {
        return ConfirmInventory.click(event);
    }
}
