# Commands and permissions

## Commands

| Command | What it does | Permission |
|---|---|---|
| `/report <player>` | Opens the reason menu for that player | `superreport.report` |
| `/report <player> <reason>` | Sends a report straight away with what you typed as the reason | `superreport.report` |
| `/reports` | Lists open reports, newest first | `superreport.reports` |
| `/punish <player>` | Opens ban, mute or warn, then reason, then length | `superreport.punish` |
| `/ban <player>`, `/tempban <player>` | Same as `/punish`, starting at the ban reasons | `superreport.punish` |
| `/mute <player>`, `/tempmute <player>` | Same as `/punish`, starting at the mute reasons | `superreport.punish` |
| `/warn <player>` | Opens the warn reasons | `superreport.warn` |
| `/unban <player>` | Lifts a ban | `superreport.unban` |
| `/unmute <player>` | Lifts a mute | `superreport.unmute` |
| `/unwarn <player>` | Lists the player's warns, to pick one to remove | `superreport.unwarn` |
| `/superreport`, `/sr` | Lists the Super-Report commands you can use | `superreport.help` |
| `/superreport reload`, `/sr reload` | Reads every config file again | `superreport.reload` |

### Reporting
- You can only report players who are online, either on this server or on another one sharing the database (see [Networks](networks.md)).
- You can't report yourself, or report the same player again while your first report is still open.
- Staff with `superreport.notifications` are told about each new report.

### Reviewing reports
Click a report in `/reports` to see both players' history (times reported, reports sent, bans, mutes, warns, active warn points, online status), then:
- **Punish** to ban, mute or warn the player. The report is closed once the punishment is applied.
- **Warn** to go straight to the warn reasons. The report is closed once the warn is given.
- **Dismiss** to close the report without punishing anyone.

If someone else closes the report while you have it open, you're told and nothing is applied twice.

### Punishing
Every punishment goes through the same menus: ban, mute or warn, a reason from [the reason menu](configuration/menus.md), then a length. Warns have no length, so they're given once a reason is picked. If the warn would also ban or mute the player, the reason says so in red and you're asked to confirm first.
- The length menu has +1 and -1 buttons for minutes, hours, days, weeks and months, presets from 1 day to 1 year, and Permanent.
- **Back** and **Next** buttons are along the bottom of every menu.
- A ban kicks the player straight away. Both bans and mutes apply on every server sharing the database.
- `/punish` won't add a second ban or mute to a player who already has one.

### Lifting
`/unban` and `/unmute` lift the punishment early. It stays in the player's history, marked as lifted. A punishment that has already run out counts as not banned or not muted.

`/unwarn` lists every warn a player has had, newest first. Click one and confirm to remove it, then the list opens again so you can remove more. Its points stop counting straight away, and it stays in the list marked as removed. If the player got an automatic mute or ban that they wouldn't have had without this warn, that's lifted too, and the confirm screen says so first. Staff also need `superreport.unmute` or `superreport.unban` for that, otherwise it stays in place.

### Reloading
`/superreport reload` reads `config.yml`, `Messages.yml` and the four menu files again, and reconnects the Discord bot with its new settings. Menus already open keep showing what they opened with until they're reopened.

The database connection isn't changed by a reload. If the `MySQL` settings changed, you're told to restart the server for them to apply. `CheckForUpdates` also needs a restart.

## Permissions

| Permission | Default | What it does |
|---|---|---|
| `superreport.report` | Everyone | Use `/report` |
| `superreport.help` | Everyone | Use `/superreport` |
| `superreport.reload` | Op | Use `/superreport reload` |
| `superreport.reports` | Op | Use `/reports` |
| `superreport.punish` | Op | Use `/punish`, `/ban`, `/mute`, `/tempban` and `/tempmute`. `/punish` can also warn |
| `superreport.warn` | Op | Use `/warn`. A warn can still ban or mute a player automatically if it takes them to a threshold in `Warn-Reasons.yml` |
| `superreport.unban` | Op | Use `/unban` |
| `superreport.unmute` | Op | Use `/unmute` |
| `superreport.unwarn` | Op | Use `/unwarn` |
| `superreport.notifications` | Op | Be told about each new report, and how many are open when joining |
| `superreport.updates` | Op | Be told when a new version of Super-Report is out |
| `superreport.banbypass` | Nobody | Can't be banned |
| `superreport.mutebypass` | Nobody | Can't be muted |
| `superreport.warnbypass` | Nobody | Can't be warned |

### Bypass permissions
- Staff trying to ban, mute or warn someone with a bypass permission are told it can't be done. If it came from a report, the report stays open.
- Bukkit can only check permissions for online players, so a ban, mute or warn given while the player is offline still goes through. When they join, a mute still won't apply to someone with `superreport.mutebypass`.
