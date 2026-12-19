package dev.aidanbooth.superreport.database.model;

// Stored by name in superreport_punishments.type, so new types can be added without a migration
public enum PunishmentType {
    // Bypass permissions keep the names 1.x declared in plugin.yml, so existing permission setups still work
    BAN("ban", "banned", "superreport.banbypass"),
    MUTE("mute", "muted", "superreport.mutebypass"),
    WARN("warn", "warned", "superreport.warnbypass");

    private final String key;
    private final String pastTense;
    private final String bypassPermission;

    PunishmentType(String key, String pastTense, String bypassPermission) {
        this.key = key;
        this.pastTense = pastTense;
        this.bypassPermission = bypassPermission;
    }

    public String key() {
        return key;
    }

    public String bypassPermission() {
        return bypassPermission;
    }

    public String pastTense() {
        return pastTense;
    }
}
