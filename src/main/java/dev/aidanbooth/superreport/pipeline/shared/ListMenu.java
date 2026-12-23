package dev.aidanbooth.superreport.pipeline.shared;

import com.cryptomorin.xseries.XMaterial;
import dev.aidanbooth.superreport.utils.MenuItems;
import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.function.Function;

// A list with 45 entries a page, and Close and page buttons along the bottom. Pages count from 0
public final class ListMenu {
    public static final int PER_PAGE = 45;
    public static final int CLOSE = 45;
    public static final int PREVIOUS_PAGE = 48;
    public static final int INFO = 49;
    public static final int NEXT_PAGE = 50;

    private ListMenu() {
    }

    // empty is shown in the middle when there are no entries
    public static <T> Inventory create(InventoryHolder holder, String title, List<T> entries, int page,
                                       Function<T, ItemStack> item, ItemStack empty, ItemStack info) {
        int pages = pages(entries.size());
        String fullTitle = title + (pages > 1 ? " (" + (page + 1) + "/" + pages + ")" : "");
        Inventory inventory = Bukkit.createInventory(holder, 54, MenuItems.title(fullTitle, t -> t));

        int start = page * PER_PAGE;
        for (int i = 0; i < PER_PAGE && start + i < entries.size(); i++) {
            inventory.setItem(i, item.apply(entries.get(start + i)));
        }
        if (entries.isEmpty()) inventory.setItem(22, empty);

        inventory.setItem(CLOSE, MenuItems.item(XMaterial.BARRIER, "&cClose", "&7Close this menu."));
        if (page > 0) {
            inventory.setItem(PREVIOUS_PAGE, MenuItems.item(XMaterial.ARROW, "&e« Previous Page", "&7Go to page " + page + "."));
        }
        inventory.setItem(INFO, info);
        if (page + 1 < pages) {
            inventory.setItem(NEXT_PAGE, MenuItems.item(XMaterial.ARROW, "&eNext Page »", "&7Go to page " + (page + 2) + "."));
        }
        NavBar.colourBottomRow(inventory);
        return inventory;
    }

    public static int pages(int entries) {
        return Math.max(1, (entries + PER_PAGE - 1) / PER_PAGE);
    }

    // The page to show after clicking this slot, which is the same one unless it was a working page button
    public static int pageAfterClick(int slot, int page, int entries) {
        if (slot == PREVIOUS_PAGE && page > 0) return page - 1;
        if (slot == NEXT_PAGE && page + 1 < pages(entries)) return page + 1;
        return page;
    }

    // Which entry was clicked, or -1 for none
    public static int entryAt(int slot, int page, int entries) {
        int index = page * PER_PAGE + slot;
        return slot >= 0 && slot < PER_PAGE && index < entries ? index : -1;
    }
}
