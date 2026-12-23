<p align="center">
  <img src="docs/assets/branding/banner@2x.png" width="900" alt="Super-Report: Report. Review. Resolve.">
</p>

<p align="center">
  Player reports, bans, mutes and warns through clean in-game menus, with a live Discord log for your staff team.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Minecraft-1.8.8%20to%20latest-3c8527" alt="Minecraft 1.8.8 to latest">
  <img src="https://img.shields.io/badge/Java-8%2B-e76f00" alt="Java 8+">
  <img src="https://img.shields.io/badge/Spigot%20%7C%20Paper-supported-2d5bd1" alt="Spigot and Paper">
</p>

<p align="center">
  <a href="docs/README.md"><b>Documentation</b></a> ·
  <a href="https://github.com/aidan-b07/Super-Report/releases/latest"><b>Download</b></a> ·
  <a href="https://discord.gg/3wqbfmX74P"><b>Support Discord</b></a>
</p>

---

## Features

- **Reporting in a couple of clicks.** `/report <player>` opens a menu of reasons, or `/report <player> <reason>` sends it straight away. Staff online are told immediately, and again when they join if reports are waiting.
- **One place to review everything.** `/reports` lists open reports with each player's head, newest first. Open one to see both players' history, then punish or dismiss it.
- **Bans and mutes without typing durations.** Pick ban or mute, a reason and a length (with presets for common ones) from menus. `/punish`, `/ban` and `/mute` use the same menus without a report.
- **Warns that add up.** `/warn` gives a player points based on the reason. Reach a set number and they're muted or banned automatically, and staff see it coming before they click. Points expire after 30 days by default, and `/unwarn` removes a warn early, along with any automatic mute or ban it caused.
- **A Discord log that stays up to date.** Reports, bans, mutes and warns are posted as embeds. When a report is dealt with, or a punishment is lifted or runs out, the original message updates to show it.
- **Full history.** Nothing is deleted: every report and punishment is kept with who handled it and when.
- **Networks supported.** Share one MySQL database between servers. Bans and warn points apply everywhere, and players on other servers can be reported.
- **Everything is configurable.** Messages, menus, reasons and every part of the Discord embeds.

## See it in action

### Reporting a player

`/report <player>` opens the reason menu. Hover over a reason to see what it covers, and click to send the report.

<p align="center">
  <img src="docs/assets/showcase/report-menu.gif" width="720" alt="The /report reason menu">
</p>

### Open reports

`/reports` lists every open report. Hover over one to see the reason, who sent it and when.

<p align="center">
  <img src="docs/assets/showcase/reports-list.gif" width="720" alt="The /reports list of open reports">
</p>

### Handling a report

Open a report to see the player's history, then dismiss it or punish them. Here the player is muted: pick a reason, pick a length, and the report is resolved.

<p align="center">
  <img src="docs/assets/showcase/handling-a-report.gif" width="720" alt="Reviewing a report and muting the player">
</p>

### Banning

Bans work the same way. Pick a reason and a length, and the player is kicked straight away with the ban screen.

<p align="center">
  <img src="docs/assets/showcase/ban-sequence.gif" width="720" alt="Banning a player from a report">
</p>

### Warning

`/warn <player>` opens the warn reasons, each worth 1 to 3 points. The top item shows how many points the player already has. If a warn would also mute or ban them, the reason says so in red and you're asked to confirm first.

<p align="center">
  <img src="docs/assets/showcase/warn-menu.gif" width="720" alt="Warning a player, which also mutes them">
</p>

By default, a player's active points lead to:

| Points | Punishment |
|---|---|
| 4 | Muted for 1 hour |
| 6 | Muted for 1 day |
| 10 | Banned for 7 days |

The player is told who warned them, why, and how many points they have. If they're offline, they see it when they next join. The reasons, points, punishments and expiry can all be changed in [`Warn-Reasons.yml`](docs/configuration/menus.md#warn-reasonsyml).

`/unwarn <player>` lists a player's warns so you can remove one. If that warn caused an automatic mute or ban, it's lifted too.

<p align="center">
  <img src="docs/assets/showcase/unwarn-menu.gif" width="720" alt="Removing a warn, which also unmutes the player">
</p>

### Discord log

Every report, ban, mute and warn is posted to your staff channel. The status updates on the original message when a report is handled or a punishment ends.

<p align="center">
  <img src="docs/assets/showcase/discord/discord-report.png" width="520" alt="Discord embed for a new report">
</p>

<p align="center">
  <img src="docs/assets/showcase/discord/discord-mute.png" width="400" alt="Discord embed for a mute">
  <img src="docs/assets/showcase/discord/discord-ban.png" width="400" alt="Discord embed for a ban">
</p>

<p align="center">
  <img src="docs/assets/showcase/discord/discord-warn.png" width="320" alt="Discord embed for a warn, with its points">
</p>

## Installation

1. Download `SuperReport.jar` and put it in your server's `plugins` folder.
2. Start the server once. Super-Report creates its config files in `plugins/SuperReport/`.
3. Change anything you want in those files and restart.

It works out of the box with a local SQLite database. To share data between servers, see [MySQL](#mysql).

**Requirements:** Spigot or Paper, Minecraft 1.8.8 or newer, Java 8 or newer (whatever your server version needs).

## Commands

| Command | What it does | Permission |
|---|---|---|
| `/report <player> [reason]` | Report a player. Without a reason, opens the reason menu | `superreport.report` |
| `/reports` | Review open reports | `superreport.reports` |
| `/punish <player>` | Ban, mute or warn a player through the menus | `superreport.punish` |
| `/ban <player>`, `/tempban <player>` | Ban through the menus, starting at the reason | `superreport.punish` |
| `/mute <player>`, `/tempmute <player>` | Mute through the menus, starting at the reason | `superreport.punish` |
| `/warn <player>` | Warn through the menus, starting at the reason | `superreport.warn` |
| `/unban <player>` | Lift a ban | `superreport.unban` |
| `/unmute <player>` | Lift a mute | `superreport.unmute` |
| `/unwarn <player>` | List a player's warns and pick ones to remove | `superreport.unwarn` |
| `/superreport`, `/sr` | List the Super-Report commands you can use | `superreport.help` |
| `/superreport reload`, `/sr reload` | Read every config file again and reconnect the Discord bot | `superreport.reload` |

## Permissions

| Permission | Default | What it does |
|---|---|---|
| `superreport.report` | Everyone | Use `/report` |
| `superreport.help` | Everyone | Use `/superreport` |
| `superreport.reload` | Op | Use `/superreport reload` |
| `superreport.reports` | Op | Use `/reports` |
| `superreport.punish` | Op | Use `/punish`, `/ban` and `/mute`. `/punish` can also warn |
| `superreport.warn` | Op | Use `/warn`. Warns can still lead to an automatic mute or ban |
| `superreport.unban` | Op | Use `/unban` |
| `superreport.unmute` | Op | Use `/unmute` |
| `superreport.unwarn` | Op | Use `/unwarn` |
| `superreport.notifications` | Op | Get told about new reports, and how many are open on join |
| `superreport.updates` | Op | Get told when a new version of Super-Report is out |
| `superreport.banbypass` | Nobody | Can't be banned |
| `superreport.mutebypass` | Nobody | Can't be muted |
| `superreport.warnbypass` | Nobody | Can't be warned |

## Configuration

All files are in `plugins/SuperReport/`.

| File | What's in it |
|---|---|
| `config.yml` | Database, server name and the Discord bot |
| `Messages.yml` | Every chat message, the ban screen, the mute notice and the warn message |
| `ReportMenu.yml` | The `/report` reason menu |
| `Ban-Reasons.yml` | Reasons in the ban menu |
| `Mute-Reasons.yml` | Reasons in the mute menu |
| `Warn-Reasons.yml` | Reasons in the warn menu, their points, and the automatic punishments |

Colour codes use `&`. If a setting the plugin needs is missing from one of these files, it's added back on the next start, and anything you've changed is left alone.

Every option is explained in the docs: [config.yml](docs/configuration/config.md), [Messages.yml](docs/configuration/messages.md) and [the menus](docs/configuration/menus.md).

Super-Report sends anonymous usage statistics to [bStats](https://bstats.org/plugin/bukkit/Super-Report/35450). This includes how many reports are sent and how many bans, mutes and warns are given, but never who was involved or why. To turn this off, set `enabled: false` in `plugins/bStats/config.yml`. That switch applies to every plugin on the server that uses bStats.

### MySQL

To share reports and punishments between servers, point them all at the same MySQL database:

```yaml
MySQL:
  MySqlEnabled: true
  host: localhost
  port: 3306
  database: superreport
  username: root
  password: password

# Give each server its own name
ServerName: "Survival"
```

The tables are created automatically. Each server needs its own `ServerName`. It's shown in Discord embeds and used to track which server each player is on. See [Networks](docs/networks.md) for what's shared between servers.

## Discord bot

Super-Report can post every report, ban, mute and warn to Discord, and update those messages as things change.

### 1. Create the bot

1. Open the [Discord Developer Portal](https://discord.com/developers/applications) and click **New Application**. Give it a name, e.g. `Reports`.
2. Go to **Bot** and click **Reset Token**. Copy the token and keep it private: anyone with it can control your bot.
3. You can leave all the **Privileged Gateway Intents** turned off. The bot only sends and edits its own messages.

### 2. Invite it to your server

1. Go to **OAuth2** → **URL Generator**.
2. Under **Scopes**, tick `bot`.
3. Under **Bot Permissions**, tick:
   - `View Channels`
   - `Send Messages`
   - `Embed Links`
   - `Mention Everyone`, only if you want it to ping a role that isn't mentionable
4. Open the generated link and add the bot to your server.

Make sure it can see and send messages in the channels you want to use.

### 3. Get the channel IDs

1. In Discord, open **User Settings** → **Advanced** and turn on **Developer Mode**.
2. Right-click each channel you want to use and click **Copy Channel ID**.

Reports, bans, mutes and warns can each go to their own channel, or all to the same one.

### 4. Set it up in `config.yml`

```yaml
DiscordBot:
  Enabled: true
  Token: "your bot token"
  ReportMessage:
    ChannelID: "123456789012345678"
    Layout:
      # Optional: ping a role above each report
      Message: "<@&ROLE_ID>"
  BanMessage:
    ChannelID: "123456789012345678"
  MuteMessage:
    ChannelID: "123456789012345678"
  WarnMessage:
    ChannelID: "123456789012345678"
```

Restart the server. The console warns if the token is wrong or a channel can't be found.

To ping a role, enable Developer Mode as above, right-click the role in **Server Settings** → **Roles**, and copy its ID.

### Customising the embeds

Every part of each embed can be changed in `config.yml`: colour, author, title, thumbnail, description, fields and footer. Each embed starts with a **Status** box (`OPEN`, `RESOLVED`, `BANNED`, `LIFTED`, `EXPIRED` and so on), which updates as things happen.

The [Discord bot docs](docs/discord.md) list every setting and placeholder.

## Building from source

You need JDK 8 or newer and Maven.

```bash
mvn package -Dserver.skip=true
```

The plugin is built to `target/SuperReport.jar`.

Without `-Dserver.skip=true`, the build also downloads a Paper test server into `run/<version>/` and installs the plugin there. Pick the version with `-Dserver.version=1.8.8`, or use `-Dserver.version=all` to install into every test server you already have. The `debug-plugin/` folder holds test-only tools for those servers and is never part of a release.

## Planned

What's coming, and what's been added recently. The order can change.

- [x] **Warns:** `/warn` with points that expire
- [x] **Automatic punishments:** a mute or ban when a player reaches enough warn points
- [x] **`/unwarn`:** remove a warn, along with any automatic punishment it caused
- [ ] **Player profiles:** `/profile <player>` to see someone's reports, bans, mutes and warns in one place
- [ ] **Importing from other plugins:** bring your punishments across from LiteBans and others
- [ ] **`/kick`:** with a reason menu, and saved in the player's history
- [ ] **Mutes that cover more than chat:** choose commands muted players can't use, like `/msg`
- [ ] **Report alerts on every server:** tell staff across the whole network about new reports
- [ ] **Alt account detection:** spot players who may be on a second account
- [ ] **PlaceholderAPI support:** use things like open reports and warn points in scoreboards and tab lists

Want something that isn't here? Suggest it in the [support Discord](https://discord.gg/3wqbfmX74P).

## Support

Found a bug or have an idea? [Open an issue](https://github.com/aidan-b07/Super-Report/issues) or ask in the [support Discord](https://discord.gg/3wqbfmX74P).

## License

Super-Report is free and its source is open. You can use it on any server, including ones that make money, and you can fork and change it.

You can't sell it or a fork of it, or re-upload the original. Forks need their own name and a link back here. See [LICENSE](LICENSE) for the full terms.
