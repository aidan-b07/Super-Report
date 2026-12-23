package dev.aidanbooth.superreport.pipeline.punishPipeline.inventories;

import com.cryptomorin.xseries.XMaterial;
import dev.aidanbooth.superreport.database.model.Report;
import dev.aidanbooth.superreport.pipeline.shared.ListMenu;
import dev.aidanbooth.superreport.utils.GetDuration;
import dev.aidanbooth.superreport.utils.MenuItems;
import dev.aidanbooth.superreport.utils.PlayerUtils;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.Arrays;
import java.util.List;

// /reports: every open report, newest first
public class ReportListInventory {
    public Inventory create(InventoryHolder holder, List<Report> reports, int page) {
        return ListMenu.create(holder, "&8Open Reports", reports, page, ReportListInventory::reportItem,
                MenuItems.item(XMaterial.EMERALD, "&a&lAll caught up!",
                        "&7There are no open reports right now.",
                        "&7New ones show up here as soon",
                        "&7as a player sends them."),
                MenuItems.item(XMaterial.BOOK, "&6&lOpen Reports",
                        "&7Open reports: &f" + reports.size(),
                        "&7Page: &f" + (page + 1) + " of " + ListMenu.pages(reports.size()),
                        "",
                        "&7Click a report to review it."));
    }

    private static org.bukkit.inventory.ItemStack reportItem(Report report) {
        String reported = PlayerUtils.GetUsername(report.player());
        return MenuItems.head(reported, "&c&l" + reported, Arrays.asList(
                "&7Reason: &f" + report.reason(),
                "&7Reported by: &f" + PlayerUtils.GetUsername(report.reporter()),
                "&7When: &f" + GetDuration.ago(report.createdAt()),
                "",
                "&e» Click to review",
                "&8#" + report.id().toString().substring(0, 8)));
    }
}
