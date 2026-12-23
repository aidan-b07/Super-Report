package dev.aidanbooth.superreport.pipeline.unwarnPipeline;

import dev.aidanbooth.superreport.Main;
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

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ConfirmUnwarnStep implements PipelineStep<UnwarnDraft> {
    private final Main plugin = Main.getPlugin(Main.class);
    private final ConfirmInventory confirmInventory = new ConfirmInventory();

    @Override
    public Inventory open(InventoryHolder holder, Player player, UnwarnDraft data) {
        Punishment warn = data.getSelected();
        String name = data.getPlayerName();
        List<String> also = plugin.getPunishmentService().unwarnLines(player, warn);

        List<String> details = WarnListStep.details(warn);
        List<String> lore = new ArrayList<>(Arrays.asList(
                "&7Its points will stop counting",
                "&7towards a mute or ban."));
        if (!also.isEmpty()) {
            details.add("");
            details.addAll(also);
            lore.addAll(also);
        }
        lore.add("");
        lore.add("&e» Click to remove");

        return confirmInventory.create(holder, "&8Remove Warn » " + name,
                MenuItems.head(name, WarnListStep.name(warn), details),
                "the warn list", "Remove Warn", lore.toArray(new String[0]));
    }

    @Override
    public PipelineStepResult handleClick(Player player, UnwarnDraft data, InventoryClickEvent event) {
        return ConfirmInventory.click(event);
    }
}
