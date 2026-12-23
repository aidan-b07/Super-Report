# Messages.yml

Every message players and staff see. Colour codes use `&`, e.g. `&a` for green and `&l` for bold.

If a message is missing from the file, it's added back with its default on the next start. Messages you've changed are never touched.

## Prefix

| Key | Default |
|---|---|
| `Prefix` | `&1&l[&9&lSuper-Report&1&l] ` |

Put `{prefix}` anywhere in a chat message to insert this. Changing `Prefix` updates every message that uses it.

## Placeholders
Each message can use the placeholders listed next to it. In the messages below:
- `{action}` is `banned`, `muted` or `warned`
- `{duration}` is e.g. `for 3 days` or `permanently`. It's left out for warns
- `{time}` is the time left, e.g. `2 days, 4 hours, 30 minutes`

## General

| Key | Placeholders | When it's sent |
|---|---|---|
| `Commands.PlayersOnly` | | The console runs a command that needs a player |
| `Commands.NoPermission` | | Someone without permission runs `/superreport reload` |
| `SuperReport.HelpHeader` | `{version}` | The first line of `/superreport` |
| `SuperReport.HelpLine` | `{command}`, `{description}` | Once for each command in `/superreport` that the player can use |
| `SuperReport.Reloaded` | | `/superreport reload` worked |
| `SuperReport.RestartForDatabase` | | After a reload where the `MySQL` settings changed |
| `SuperReport.ReloadFailed` | | The reload went wrong. The console has the details |
| `Updates.Available` | `{latest}`, `{current}` | To staff with `superreport.updates` when they join, if a newer version is out |
| `Updates.Download` | `{platform}`, `{link}` | Sent after `Updates.Available`, once for each place the new version can be downloaded |

## Reporting

| Key | Placeholders | When it's sent |
|---|---|---|
| `ReportCommand.Usage` | | `/report` without a player |
| `ReportCommand.PlayerNotOnline` | `{player}` | The player isn't online on any server |
| `ReportCommand.SelfReport` | | Someone tries to report themselves |
| `ReportCommand.ReportExists` | | The reporter already has an open report on that player |
| `ReportCommand.ReportSuccessful` | | To the reporter, once their report is sent |
| `ReportCommand.ReportError` | | The report couldn't be saved |
| `ReportCommand.StaffNotification` | `{reporter}`, `{reported}`, `{reason}` | To staff with `superreport.notifications` when a report comes in. Not sent to the reporter |
| `ReportCommand.JoinNotification` | `{count}` | To staff with `superreport.notifications` when they join, if reports are open |

## Reviewing reports
Sent to the staff member who closed the report.

| Key | Placeholders | When it's sent |
|---|---|---|
| `Punishment.Applied` | `{player}`, `{action}`, `{duration}`, `{reason}` | The player was punished and the report closed |
| `Report.Dismissed` | `{player}` | The report was dismissed |
| `Report.AlreadyClosed` | `{player}` | Someone else closed the report first |
| `Report.ArchiveError` | `{player}` | The report couldn't be closed. A punishment may still have been applied |
| `Punishment.Bypassed` | `{player}`, `{action}` | The player has the bypass permission. The report stays open |
| `Punishment.Error` | | The punishment couldn't be saved. The report stays open |

## /punish, /ban, /mute and /warn

| Key | Placeholders | When it's sent |
|---|---|---|
| `PunishCommand.Usage` | | `/punish` without a player |
| `PunishCommand.Self` | | Someone tries to punish themselves |
| `PunishCommand.Applied` | `{player}`, `{action}`, `{duration}`, `{reason}` | The punishment was applied |
| `PunishCommand.AlreadyPunished` | `{player}`, `{action}` | The player is already banned or muted |
| `PunishCommand.Bypassed` | `{player}`, `{action}` | The player has the bypass permission |
| `PunishCommand.Error` | | The punishment couldn't be saved |

## Warn thresholds
For when a warn takes a player to one of the `Thresholds` in `Warn-Reasons.yml`.

| Key | Placeholders | When it's used |
|---|---|---|
| `WarnThreshold.Reason` | `{points}` | The reason saved on the ban or mute, shown to the player and in Discord |
| `WarnThreshold.MenuLine` | `{player}`, `{action}`, `{duration}` | Shown in the warn menu and on the confirm screen, when a warn would also get the player banned or muted |
| `WarnThreshold.Applied` | `{player}`, `{points}`, `{action}`, `{duration}` | Sent to the staff member when the player is banned or muted |
| `WarnThreshold.Error` | `{player}`, `{points}`, `{action}` | Sent to the staff member when the ban or mute couldn't be saved. The warn still was |

## /unban, /unmute and /unwarn

| Key | Placeholders | When it's sent |
|---|---|---|
| `UnbanCommand.Successful` | `{player}` | The ban was lifted |
| `UnbanCommand.PlayerNotBanned` | `{player}` | The player isn't banned |
| `UnbanCommand.Fail` | `{player}` | The ban couldn't be lifted |
| `UnmuteCommand.Successful` | `{player}` | The mute was lifted |
| `UnmuteCommand.PlayerNotMuted` | `{player}` | The player isn't muted |
| `UnmuteCommand.Fail` | `{player}` | The mute couldn't be lifted |
| `UnwarnCommand.Successful` | `{player}`, `{reason}`, `{points}` | The warn was removed |
| `UnwarnCommand.AlreadyRemoved` | `{player}`, `{reason}`, `{points}` | Someone else removed the warn while the menu was open |
| `UnwarnCommand.AlsoLifts` | `{type}` (`ban` or `mute`) | Shown on the confirm screen when removing the warn also lifts an automatic ban or mute |
| `UnwarnCommand.CantLift` | `{type}` | Shown there instead when the staff member can't use `/unban` or `/unmute`, so it stays |
| `UnwarnCommand.Fail` | `{player}` | The warns couldn't be loaded, or the warn couldn't be removed |

An automatic ban or mute lifted by `/unwarn` uses the `UnbanCommand` or `UnmuteCommand` messages.

## Ban screen, mute notice and warn message
These are lists: each entry is one line.

| Key | Placeholders | Shown |
|---|---|---|
| `TemporaryBanMessage` | `{banner}`, `{reason}`, `{time}` | On the kick screen of a temporarily banned player |
| `PermanentBanMessage` | `{banner}`, `{reason}` | On the kick screen of a permanently banned player |
| `TemporaryMuteMessage` | `{muter}`, `{reason}`, `{time}` | To a temporarily muted player who tries to chat |
| `PermanentMuteMessage` | `{muter}`, `{reason}` | To a permanently muted player who tries to chat |
| `WarnMessage` | `{warner}`, `{reason}`, `{points}`, `{total}` | To a player when they're warned. `{points}` is what this warn is worth and `{total}` is all their active points. If they're offline, it's shown when they next join, unless the warn has expired or been removed by then |

`{banner}`, `{muter}` and `{warner}` show `Console` for punishments given from the console.

To tell players where to appeal, add a line with your server's Discord or website to any of these.
