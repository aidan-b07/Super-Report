package dev.aidanbooth.superreport.pipeline.unwarnPipeline;

import com.cryptomorin.xseries.XMaterial;
import dev.aidanbooth.superreport.database.model.Punishment;
import dev.aidanbooth.superreport.pipeline.PipelineStep;
import dev.aidanbooth.superreport.pipeline.PipelineStepResult;
import dev.aidanbooth.superreport.pipeline.data.UnwarnDraft;
import dev.aidanbooth.superreport.pipeline.shared.ListMenu;
import dev.aidanbooth.superreport.utils.GetDuration;
import dev.aidanbooth.superreport.utils.MenuItems;
import dev.aidanbooth.superreport.utils.PlayerUtils;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.List;

// Every warn the player has had, newest first. Removed ones stay in the list but can't be clicked
public class WarnListStep implements PipelineStep<UnwarnDraft> {

    @Override
    public Inventory open(InventoryHolder holder, Player player, UnwarnDraft data) {
        List<Punishment> warns = data.getWarns();
        int points = warns.stream().filter(Punishment::isActive).mapToInt(Punishment::points).sum();
        return ListMenu.create(holder, "&8Warns » " + data.getPlayerName(), warns, data.getPage(), WarnListStep::warnItem,
                MenuItems.item(XMaterial.EMERALD, "&a&lNo warns!", "&7" + data.getPlayerName() + " has never been warned."),
                MenuItems.item(XMaterial.BOOK, "&6&lWarns for " + data.getPlayerName(),
                        "&7Warns: &f" + warns.size(),
                        "&7Active warn points: &f" + points,
                        "&7Page: &f" + (data.getPage() + 1) + " of " + ListMenu.pages(warns.size()),
                        "",
                        "&7Click a warn to remove it."));
    }

    @Override
    public PipelineStepResult handleClick(Player player, UnwarnDraft data, InventoryClickEvent event) {
        int slot = event.getSlot();
        int warns = data.getWarns().size();
        if (slot == ListMenu.CLOSE) return PipelineStepResult.CANCEL;

        int page = ListMenu.pageAfterClick(slot, data.getPage(), warns);
        if (page != data.getPage()) {
            data.setPage(page);
            return PipelineStepResult.REFRESH;
        }

        int index = ListMenu.entryAt(slot, page, warns);
        if (index < 0 || data.getWarns().get(index).isLifted()) return PipelineStepResult.STAY;
        data.setSelected(data.getWarns().get(index));
        return PipelineStepResult.NEXT;
    }

    private static ItemStack warnItem(Punishment warn) {
        List<String> lore = details(warn);
        lore.add("");
        lore.add(warn.isLifted() ? "&8Already removed" : "&e» Click to remove");
        return MenuItems.item(warn.isActive() ? XMaterial.PAPER : XMaterial.GRAY_DYE, name(warn), lore);
    }

    // The name and details are also shown on the confirm screen
    static String name(Punishment warn) {
        return (warn.isActive() ? "&e&l" : "&7&l") + warn.reason();
    }

    static List<String> details(Punishment warn) {
        List<String> lore = new ArrayList<>();
        lore.add("&7Warn points: &f" + warn.points());
        lore.add("&7Warned by: &f" + PlayerUtils.GetUsername(warn.issuedBy()));
        lore.add("&7When: &f" + GetDuration.ago(warn.issuedAt()));
        if (warn.isLifted()) {
            lore.add("&7Status: &8Removed by " + PlayerUtils.GetUsername(warn.liftedBy()) + ", " + GetDuration.ago(warn.liftedAt()));
        } else if (warn.isExpired()) {
            lore.add("&7Status: &8Expired " + GetDuration.ago(warn.expiresAt()));
        } else {
            lore.add("&7Status: &aActive" + (warn.isPermanent() ? "" : " &8(" + GetDuration.until(warn.expiresAt()) + " left)"));
        }
        return lore;
    }
}
