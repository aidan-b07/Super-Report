package dev.aidanbooth.superreport.pipeline.unwarnPipeline;

import dev.aidanbooth.superreport.database.model.Punishment;
import dev.aidanbooth.superreport.pipeline.PipelineStep;
import dev.aidanbooth.superreport.pipeline.PipelineStepResult;
import dev.aidanbooth.superreport.pipeline.data.UnwarnDraft;
import dev.aidanbooth.superreport.pipeline.shared.ConfirmInventory;
import dev.aidanbooth.superreport.utils.MenuItems;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

public class ConfirmUnwarnStep implements PipelineStep<UnwarnDraft> {
    private final ConfirmInventory confirmInventory = new ConfirmInventory();

    @Override
    public Inventory open(InventoryHolder holder, Player player, UnwarnDraft data) {
        Punishment warn = data.getSelected();
        String name = data.getPlayerName();
        return confirmInventory.create(holder, "&8Remove Warn » " + name,
                MenuItems.head(name, WarnListStep.name(warn), WarnListStep.details(warn)),
                "the warn list", "Remove Warn",
                "&7Its points will stop counting",
                "&7towards a mute or ban.",
                "&7If it already got them muted or",
                "&7banned, that stays in place.",
                "",
                "&e» Click to remove");
    }

    @Override
    public PipelineStepResult handleClick(Player player, UnwarnDraft data, InventoryClickEvent event) {
        return ConfirmInventory.click(event);
    }
}
