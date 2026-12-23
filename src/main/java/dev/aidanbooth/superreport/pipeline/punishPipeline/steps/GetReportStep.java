package dev.aidanbooth.superreport.pipeline.punishPipeline.steps;

import dev.aidanbooth.superreport.database.model.Report;
import dev.aidanbooth.superreport.pipeline.PipelineStep;
import dev.aidanbooth.superreport.pipeline.PipelineStepResult;
import dev.aidanbooth.superreport.pipeline.data.PunishmentDraft;
import dev.aidanbooth.superreport.pipeline.punishPipeline.inventories.ReportListInventory;
import dev.aidanbooth.superreport.pipeline.shared.ListMenu;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import java.util.List;

public class GetReportStep implements PipelineStep<PunishmentDraft> {
    private final ReportListInventory reportListInventory = new ReportListInventory();

    @Override
    public Inventory open(InventoryHolder holder, Player player, PunishmentDraft data) {
        return reportListInventory.create(holder, data.getShownReports(), data.getPage());
    }

    @Override
    public PipelineStepResult handleClick(Player player, PunishmentDraft data, InventoryClickEvent event) {
        List<Report> reports = data.getShownReports();
        int slot = event.getSlot();

        if (slot == ListMenu.CLOSE) return PipelineStepResult.CANCEL;
        int page = ListMenu.pageAfterClick(slot, data.getPage(), reports.size());
        if (page != data.getPage()) {
            data.setPage(page);
            return PipelineStepResult.REFRESH;
        }

        int index = ListMenu.entryAt(slot, page, reports.size());
        if (index < 0) return PipelineStepResult.STAY;

        Report report = reports.get(index);
        if (!report.id().equals(data.getReportId())) {
            // A different report from last time, so forget what was picked for the old one
            data.setAction(null);
            data.setPunishmentType(null);
            data.setReason(null);
            data.setDuration(0);
        }
        data.setReport(report);
        data.setReportId(report.id());
        data.setReported(report.player());
        data.setReporter(report.reporter());
        return PipelineStepResult.NEXT;
    }
}
