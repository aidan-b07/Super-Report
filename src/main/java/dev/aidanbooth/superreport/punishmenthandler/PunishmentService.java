package dev.aidanbooth.superreport.punishmenthandler;

import dev.aidanbooth.superreport.Main;
import dev.aidanbooth.superreport.database.model.PlayerData;
import dev.aidanbooth.superreport.database.model.Punishment;
import dev.aidanbooth.superreport.database.model.PunishmentType;
import dev.aidanbooth.superreport.database.model.Report;
import dev.aidanbooth.superreport.pipeline.Pipeline;
import dev.aidanbooth.superreport.pipeline.data.PunishmentDraft;
import dev.aidanbooth.superreport.pipeline.data.UnwarnDraft;
import dev.aidanbooth.superreport.pipeline.data.WarnThreshold;
import dev.aidanbooth.superreport.pipeline.punishPipeline.steps.ConfirmWarnStep;
import dev.aidanbooth.superreport.pipeline.punishPipeline.steps.DurationStep;
import dev.aidanbooth.superreport.pipeline.punishPipeline.steps.PunishTypeStep;
import dev.aidanbooth.superreport.pipeline.punishPipeline.steps.ReasonStep;
import dev.aidanbooth.superreport.pipeline.data.ReportDraft;
import dev.aidanbooth.superreport.pipeline.unwarnPipeline.ConfirmUnwarnStep;
import dev.aidanbooth.superreport.pipeline.unwarnPipeline.WarnListStep;
import dev.aidanbooth.superreport.utils.ErrorCodes;
import dev.aidanbooth.superreport.utils.GetDuration;
import dev.aidanbooth.superreport.utils.PlayerUtils;
import dev.aidanbooth.superreport.utils.UsageCount;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.player.AsyncPlayerChatEvent;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;


public class PunishmentService {
    private Main plugin = Main.getPlugin(Main.class);
    private String permanentBanMessage;
    private String temporaryBanMessage;
    private String permanentMuteMessage;
    private String temporaryMuteMessage;
    private String warnMessage;

    // /punish picks ban, warn or mute first. /ban, /mute and /warn already know, so they start at the reason
    private final Pipeline<PunishmentDraft> punishPipeline = new Pipeline<>(this::punishFromMenu,
            new PunishTypeStep(), new ReasonStep(), new DurationStep(), new ConfirmWarnStep());
    private final Pipeline<PunishmentDraft> typedPunishPipeline = new Pipeline<>(this::punishFromMenu,
            new ReasonStep(), new DurationStep(), new ConfirmWarnStep());
    private final Pipeline<UnwarnDraft> unwarnPipeline = new Pipeline<>(this::unwarn,
            new WarnListStep(), new ConfirmUnwarnStep());

    public PunishmentService() {
       loadMessages();
    }

    // Opens the punish menus for a player. type is null for /punish, or set by /ban, /mute and /warn
    public void openPunishMenu(Player staff, UUID target, String targetName, PunishmentType type) {
        if (type != null) {
            Player online = Bukkit.getPlayer(target);
            // Checked now too, so staff aren't sent through the menus for nothing
            if (online != null && online.hasPermission(type.bypassPermission())) {
                staff.sendMessage(message("PunishCommand.Bypassed", targetName, type, null));
                return;
            }
        }
        PunishmentDraft draft = new PunishmentDraft(staff.getUniqueId());
        draft.setAction(PunishmentDraft.Action.PUNISH);
        draft.setReported(target);
        draft.setReportedName(targetName);
        draft.setPunishmentType(type);
        draft.setTypeFixed(type != null);
        plugin.getPipelineManager().start(staff, type == null ? punishPipeline : typedPunishPipeline, draft);
    }

    // The end of the /punish menus. Unlike a report there's nothing to close, so it only applies the punishment
    private void punishFromMenu(PunishmentDraft draft) {
        Player staff = Bukkit.getPlayer(draft.getResolver());
        String name = draft.getReportedName();
        PunishmentType type = draft.getPunishmentType();
        try {
            // Warns can be given more than once
            if (type != PunishmentType.WARN && findActive(type, draft.getReported()).isPresent()) {
                if (staff != null) staff.sendMessage(message("PunishCommand.AlreadyPunished", name, type, null));
                return;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        PunishResult result = punishPlayer(draft.build(plugin.getServerName()));
        if (staff == null) return;
        switch (result) {
            case APPLIED:
                staff.sendMessage(fillDuration(message("PunishCommand.Applied", name, type, draft.getReason()), draft));
                break;
            case BYPASSED:
                staff.sendMessage(message("PunishCommand.Bypassed", name, type, null));
                break;
            default:
                staff.sendMessage(message("PunishCommand.Error", name, type, null));
                break;
        }
    }

    private String message(String path, String player, PunishmentType type, String reason) {
        return plugin.getMessageConfig().get(path)
                .replace("{player}", player)
                .replace("{action}", type.pastTense())
                .replace("{reason}", reason == null ? "" : reason);
    }

    // Fills in {duration}. Warns don't have one, so it's taken out along with the space before it
    static String fillDuration(String message, PunishmentDraft draft) {
        if (draft.getPunishmentType() == PunishmentType.WARN) {
            return message.replace(" {duration}", "").replace("{duration}", "");
        }
        int duration = draft.getDuration();
        return message.replace("{duration}", duration == GetDuration.PERMANENT ? "permanently" : "for " + GetDuration.format(duration));
    }

    // The ban screen, mute notice and warn message are built once, so /superreport reload calls this again
    public void loadMessages() {
        this.permanentBanMessage = plugin.getMessageConfig().lines("PermanentBanMessage");
        this.temporaryBanMessage = plugin.getMessageConfig().lines("TemporaryBanMessage");
        this.permanentMuteMessage = plugin.getMessageConfig().lines("PermanentMuteMessage");
        this.temporaryMuteMessage = plugin.getMessageConfig().lines("TemporaryMuteMessage");
        this.warnMessage = plugin.getMessageConfig().lines("WarnMessage");
    }

    public enum PunishResult { APPLIED, BYPASSED, ERROR }

    public PunishResult punishPlayer(Punishment punishment) {
        if (canBypass(punishment)) return PunishResult.BYPASSED;
        // Worked out before saving, as the new points would already be in the total afterwards
        Optional<WarnThreshold> threshold = punishment.type() == PunishmentType.WARN
                ? triggeredBy(punishment.player(), punishment.points())
                : Optional.empty();
        try {
            plugin.getPunishments().add(punishment);
        } catch (SQLException e) {
            e.printStackTrace();
            return PunishResult.ERROR;
        }
        UsageCount.of(punishment.type()).add();
        plugin.getDiscordBot().sendPunishmentEmbed(punishment);
        if (punishment.type() == PunishmentType.BAN) executeKick(punishment);
        if (punishment.type() == PunishmentType.WARN) sendWarnMessage(punishment);
        threshold.ifPresent(crossed -> applyThreshold(punishment, crossed));
        return PunishResult.APPLIED;
    }

    // Only works for online players, Bukkit can't check an offline player's permissions
    public boolean canBypass(Punishment punishment) {
        return canBypass(punishment.player(), punishment.type());
    }

    private static boolean canBypass(UUID player, PunishmentType type) {
        Player target = Bukkit.getPlayer(player);
        return target != null && target.hasPermission(type.bypassPermission());
    }

    public enum LiftResult { LIFTED, NOT_PUNISHED, ERROR }

    // Used by /unban and /unmute. Expired punishments are already over, so they count as not punished
    public LiftResult lift(PunishmentType type, UUID player, UUID liftedBy) {
        List<Punishment> lifted;
        try {
            lifted = plugin.getPunishments().liftActive(type, player, liftedBy, null);
        } catch (SQLException e) {
            e.printStackTrace();
            return LiftResult.ERROR;
        }
        for (Punishment punishment : lifted) plugin.getDiscordBot().markPunishmentEnded(punishment);
        return lifted.isEmpty() ? LiftResult.NOT_PUNISHED : LiftResult.LIFTED;
    }

    // Lists a player's warns for /unwarn. Page is kept when it reopens after removing one
    public void openUnwarnMenu(Player staff, UUID target, String targetName, int page) {
        List<Punishment> warns;
        try {
            warns = plugin.getPunishments().history(target);
        } catch (SQLException e) {
            e.printStackTrace();
            staff.sendMessage(plugin.getMessageConfig().get("UnwarnCommand.Fail").replace("{player}", targetName));
            return;
        }
        warns.removeIf(punishment -> punishment.type() != PunishmentType.WARN);
        plugin.getPipelineManager().start(staff, unwarnPipeline, new UnwarnDraft(staff.getUniqueId(), target, targetName, warns, page));
    }

    // The end of the /unwarn menus. Opens the list again, so several can be removed in a row
    private void unwarn(UnwarnDraft draft) {
        Punishment warn = draft.getSelected();
        String path;
        try {
            Optional<Punishment> lifted = plugin.getPunishments().lift(warn.id(), draft.getStaff(), null);
            lifted.ifPresent(plugin.getDiscordBot()::markPunishmentEnded);
            path = lifted.isPresent() ? "UnwarnCommand.Successful" : "UnwarnCommand.AlreadyRemoved";
        } catch (SQLException e) {
            e.printStackTrace();
            path = "UnwarnCommand.Fail";
        }
        Player staff = Bukkit.getPlayer(draft.getStaff());
        if (staff == null) return;
        staff.sendMessage(plugin.getMessageConfig().get(path)
                .replace("{player}", draft.getPlayerName())
                .replace("{reason}", warn.reason())
                .replace("{points}", String.valueOf(warn.points())));
        if (path.equals("UnwarnCommand.Successful")) liftUndone(staff, warn, draft.getPlayerName());
        if (!path.equals("UnwarnCommand.Fail")) openUnwarnMenu(staff, draft.getPlayer(), draft.getPlayerName(), draft.getPage());
    }

    // Lifts the automatic bans and mutes a removed warn led to, if the staff member could lift them with /unban or /unmute
    private void liftUndone(Player staff, Punishment warn, String playerName) {
        for (Punishment punishment : undoneBy(warn)) {
            PunishmentType type = punishment.type();
            if (!canLift(staff, type)) continue;
            String command = type == PunishmentType.BAN ? "UnbanCommand" : "UnmuteCommand";
            try {
                Optional<Punishment> lifted = plugin.getPunishments().lift(punishment.id(), staff.getUniqueId(), "Warn removed");
                if (!lifted.isPresent()) continue;
                plugin.getDiscordBot().markPunishmentEnded(lifted.get());
                // They can still have another one, like a ban from staff
                if (!findActive(type, warn.player()).isPresent()) {
                    staff.sendMessage(plugin.getMessageConfig().get(command + ".Successful").replace("{player}", playerName));
                }
            } catch (SQLException e) {
                e.printStackTrace();
                staff.sendMessage(plugin.getMessageConfig().get(command + ".Fail").replace("{player}", playerName));
            }
        }
    }

    // Tells staff what else removing a warn does, for the confirm screen. Empty if nothing
    public List<String> unwarnLines(Player staff, Punishment warn) {
        return undoneBy(warn).stream().map(Punishment::type).distinct()
                .map(type -> plugin.getMessageConfig().get(canLift(staff, type) ? "UnwarnCommand.AlsoLifts" : "UnwarnCommand.CantLift")
                        .replace("{type}", type.key()))
                .collect(Collectors.toList());
    }

    private List<Punishment> undoneBy(Punishment warn) {
        try {
            return WarnThreshold.undoneBy(warn, plugin.getPunishments().history(warn.player()));
        } catch (SQLException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    // superreport.unban or superreport.unmute
    private static boolean canLift(Player staff, PunishmentType type) {
        return staff.hasPermission("superreport.un" + type.key());
    }

    // A player's UUID from their name. Players who have joined are found in the database first,
    // so it works for anyone seen on any server sharing it, without a lookup to Mojang
    @SuppressWarnings("deprecation")
    public UUID findPlayerId(String name) {
        try {
            Optional<PlayerData> known = plugin.getPlayers().findByName(name);
            if (known.isPresent()) return known.get().uuid();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return Bukkit.getOfflinePlayer(name).getUniqueId();
    }

    // The punishment of this type on the player right now, if any
    public Optional<Punishment> findActive(PunishmentType type, UUID player) throws SQLException {
        return plugin.getPunishments().findActive(type, player);
    }

    // Debug only: removes every punishment for every player
    public int clearAll() throws SQLException {
        return plugin.getPunishments().deleteAll();
    }

    public void executeKick(Player player) {
        Optional<Punishment> ban;
        try {
            ban = plugin.getPunishments().findActive(PunishmentType.BAN, player.getUniqueId());
        } catch (SQLException e) {
            e.printStackTrace();
            return;
        }
        if (!ban.isPresent()) return;
        // Bypass was already checked when the ban was issued
        player.kickPlayer(getBanMessage(ban.get()));
    }
    // Kicks the player straight away if they're on this server
    public void executeKick(Punishment punishment) {
        Player player = Bukkit.getPlayer(punishment.player());
        if (player != null) player.kickPlayer(getBanMessage(punishment));
    }
    public void executeKick(AsyncPlayerPreLoginEvent e, Punishment punishment) {
        e.disallow(AsyncPlayerPreLoginEvent.Result.KICK_BANNED, getBanMessage(punishment));
    }

    public void executeMuteMessage(AsyncPlayerChatEvent e, Punishment punishment) {
        e.setCancelled(true);
        e.getPlayer().sendMessage(getMuteMessage(punishment));
    }

    // Shows a warn if the player is on this server. If not, it's shown when they next join, or by BanRunnable on their server
    public void sendWarnMessage(Punishment warn) {
        Player player = Bukkit.getPlayer(warn.player());
        if (player == null) return;
        try {
            // Read before it's marked as shown, so if this fails the player still sees it later
            int total = plugin.getPunishments().activePoints(warn.player());
            // Marked first, so checks finding the same warn can't show it twice
            if (plugin.getPunishments().markNotified(warn.id())) {
                player.sendMessage(fillWarn(warnMessage, warn, PlayerUtils.GetUsername(warn.issuedBy()), total));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Warns a player got while they were offline
    public void sendMissedWarns(Player player) {
        try {
            plugin.getPunishments().findUnnotified(PunishmentType.WARN, player.getUniqueId()).forEach(this::sendWarnMessage);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // The ban or mute a warn worth this many points would also get the player, if any
    public Optional<WarnThreshold> triggeredBy(UUID player, int points) {
        try {
            int before = plugin.getPunishments().activePoints(player);
            Optional<WarnThreshold> crossed = WarnThreshold.crossed(plugin.getWarnReasonsConfig().thresholds(), before, before + points);
            if (!crossed.isPresent()) return crossed;

            PunishmentType type = crossed.get().type();
            Optional<Punishment> current = findActive(type, player);
            if (canBypass(player, type) || (current.isPresent() && crossed.get().isCoveredBy(current.get()))) return Optional.empty();
            return crossed;
        } catch (SQLException e) {
            // Without the player's real total this could punish them wrongly, so do nothing
            e.printStackTrace();
            return Optional.empty();
        }
    }

    // The red line telling staff a warn would also ban or mute the player
    public String thresholdLine(String player, WarnThreshold threshold) {
        return message("WarnThreshold.MenuLine", player, threshold.type(), null).replace("{duration}", threshold.duration());
    }

    // Gives the ban or mute a warn triggered, and tells the staff member who warned them
    private void applyThreshold(Punishment warn, WarnThreshold threshold) {
        String reason = plugin.getMessageConfig().get("WarnThreshold.Reason").replace("{points}", String.valueOf(threshold.points()));
        Punishment punishment = Punishment.issue(threshold.type(), warn.player(), reason, warn.issuedBy(),
                threshold.expiresAt(), null, warn.server(), threshold.points());
        // Read before a ban kicks them
        String name = PlayerUtils.GetUsername(warn.player());
        PunishResult result = punishPlayer(punishment);
        if (result == PunishResult.APPLIED) UsageCount.AUTOMATIC_PUNISHMENTS.add();

        String path = result == PunishResult.APPLIED ? "WarnThreshold.Applied" : "WarnThreshold.Error";
        String text = message(path, name, threshold.type(), null)
                .replace("{points}", String.valueOf(threshold.points()))
                .replace("{duration}", threshold.duration());
        // Next tick, so it comes after the message saying they've been warned
        Bukkit.getScheduler().runTask(plugin, () -> {
            Player staff = Bukkit.getPlayer(warn.issuedBy());
            if (staff != null) staff.sendMessage(text);
        });
    }

    // Utils
    private String getBanMessage(Punishment ban) {
        String message = (ban.isPermanent() ? permanentBanMessage : temporaryBanMessage)
                .replace("{reason}", ban.reason())
                .replace("{banner}", PlayerUtils.GetUsername(ban.issuedBy()));
        if (!ban.isPermanent()) message = message.replace("{time}", GetDuration.until(ban.expiresAt()));
        return message;
    }
    // total is every active point the player has, including this warn's
    static String fillWarn(String message, Punishment warn, String warner, int total) {
        return message
                .replace("{warner}", warner)
                .replace("{points}", String.valueOf(warn.points()))
                .replace("{total}", String.valueOf(total))
                .replace("{reason}", warn.reason());
    }
    private String getMuteMessage(Punishment mute) {
        String message = (mute.isPermanent() ? permanentMuteMessage : temporaryMuteMessage)
                .replace("{reason}", mute.reason())
                .replace("{muter}", PlayerUtils.GetUsername(mute.issuedBy()));
        if (!mute.isPermanent()) message = message.replace("{time}", GetDuration.until(mute.expiresAt()));
        return message;
    }
}
