package dev.aidanbooth.superreport.pipeline.data;

import dev.aidanbooth.superreport.database.model.Punishment;

import java.util.List;
import java.util.UUID;

// What /unwarn is showing, and the warn picked to remove
public class UnwarnDraft {
    private final UUID staff;
    private final UUID player;
    private final String playerName;
    private final List<Punishment> warns;
    private int page;
    private Punishment selected;

    public UnwarnDraft(UUID staff, UUID player, String playerName, List<Punishment> warns, int page) {
        this.staff = staff;
        this.player = player;
        this.playerName = playerName;
        this.warns = warns;
        this.page = page;
    }

    public UUID getStaff() { return staff; }
    public UUID getPlayer() { return player; }
    public String getPlayerName() { return playerName; }
    public List<Punishment> getWarns() { return warns; }

    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }

    public Punishment getSelected() { return selected; }
    public void setSelected(Punishment selected) { this.selected = selected; }
}
