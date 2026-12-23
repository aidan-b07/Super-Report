# Menus

Four menus can be changed:

| File | Menu |
|---|---|
| `ReportMenu.yml` | The reasons players pick from with `/report <player>` |
| `Ban-Reasons.yml` | The reasons staff pick from when banning |
| `Mute-Reasons.yml` | The reasons staff pick from when muting |
| `Warn-Reasons.yml` | The reasons staff pick from when warning, what each is worth, and the automatic punishments |

The other menus (the report list, the review panel, ban, mute or warn, the length menu, the confirm screens and the `/unwarn` list) aren't configurable.

## Items
Every item in these files uses the same settings:

| Setting | What it does |
|---|---|
| `Material` | The item, by its modern name, e.g. `diamond_sword` or `red_stained_glass_pane` |
| `Name` | Its name. Supports `&` colour codes |
| `Lore` | Lines under the name, as a list. Leave it out for none |
| `Amount` | How many show in the stack. Defaults to 1 |
| `Head` | Only for `player_head`: whose skin to show, e.g. `{player}` |
| `Reason` | For reason items: the reason saved and shown to the player and in Discord. Defaults to the item's name with colours removed |

Use modern material names on every version. They're translated for older servers, so `red_stained_glass_pane` works on 1.8 too. A name that doesn't exist on the server shows as a barrier, and the console says which setting to fix.

Slots count from 0 in the top left, left to right. A 5-row menu has slots 0 to 44.

## ReportMenu.yml

```yaml
ReportMenu:
  Title: "&8Report » {player}"
  Size: 45
  Items:
    Fill:
      Material: "black_stained_glass_pane"
      Name: " "
    Slot:
      '4':
        Material: "player_head"
        Head: "{player}"
        Name: "&b&lReporting &f{player}"
        Lore:
          - "&7Pick what {player} did wrong."
        Option: false
      '11':
        Material: "diamond_sword"
        Name: "&b&lHacking"
        Reason: "Hacking"
        Lore:
          - "&7Kill aura, reach, fly, speed or"
          - "&7any other unfair advantage."
          - ""
          - "&e» Click to report {player}"
        Option: true
```

| Setting | What it does |
|---|---|
| `ReportMenu.Title` | The menu's title. 1.8 cuts titles at 32 characters |
| `ReportMenu.Size` | Number of slots: 9, 18, 27, 36, 45 or 54 |
| `ReportMenu.Items.Fill` | The item that fills every empty slot |
| `ReportMenu.Items.Slot.<slot>` | An item in that slot, see [Items](#items) |
| `Option` | `true` makes the item a reason that sends the report when clicked. `false` makes it display only |

`{player}` is the reported player's name, and works in the title and in every item's name, lore and `Head`.

## Ban-Reasons.yml and Mute-Reasons.yml
Both files work the same way. `Warn-Reasons.yml` has these settings too, plus [a few of its own](#warn-reasonsyml).

```yaml
Title: "&8Ban » Pick a reason"
Size: 45
Fill:
  Material: "black_stained_glass_pane"
  Name: " "
Info:
  Slot: 4
  Material: "book"
  Name: "&c&lBan Reasons"
  Lore:
    - "&7Pick the rule this player broke."
Items:
  Slot:
    '11':
      Material: "diamond_sword"
      Name: "&c&lHacking"
      Reason: "Hacking"
      Lore:
        - "&7Kill aura, reach, fly, speed or"
        - "&7any other unfair client or mod."
        - ""
        - "&8Recorded as: &fHacking"
        - "&e» Click to select"
```

| Setting | What it does |
|---|---|
| `Title` | The menu's title. 1.8 cuts titles at 32 characters |
| `Size` | Number of slots: 18, 27, 36, 45 or 54 |
| `Fill` | The item that fills every empty slot |
| `Info` | An item that explains the menu and does nothing when clicked. `Slot` sets where it goes. Leave the section out for none |
| `Decor.Slot.<slot>` | An item that's only for show, like a label or border. A reason in the same slot replaces it. Not in these files by default |
| `Items.Slot.<slot>` | A reason in that slot, see [Items](#items). Every item here is a reason |

The bottom row holds the **Back** and **Next** buttons in its corners, coloured light blue. Don't put reasons in the first or last slot of the bottom row, as the buttons take their place.

`{player}` is the player's name, and works in the title and in every item's name, lore and `Head`.

## Warn-Reasons.yml
Has everything in [Ban-Reasons.yml](#ban-reasonsyml-and-mute-reasonsyml), plus points and automatic punishments.

```yaml
PointsExpireAfterDays: 30
Thresholds:
  '4':
    Type: "MUTE"
    Hours: 1
  '6':
    Type: "MUTE"
    Hours: 24
  '10':
    Type: "BAN"
    Hours: 168
Title: "&8Warn » {player}"
Info:
  Slot: 4
  Material: "player_head"
  Head: "{player}"
  Name: "&e&lWarning &f{player}"
  Lore:
    - "&7Active points: &f{total}"
Decor:
  Slot:
    '9':
      Material: "yellow_stained_glass_pane"
      Name: "&e&lMinor"
      Lore:
        - "&71 warn point"
Items:
  Slot:
    '11':
      Material: "paper"
      Name: "&e&lSpamming"
      Reason: "Spamming"
      Points: 1
      Lore:
        - "&7Flooding chat, repeating messages"
        - "&7or typing in all caps."
```

| Setting | What it does |
|---|---|
| `PointsExpireAfterDays` | How many days a warn's points count for. `0` means they never expire. Only affects warns given after you change it |
| `Thresholds` | The automatic punishments, see [below](#thresholds) |
| `Items.Slot.<slot>.Points` | How many points the reason gives. Defaults to 1 |

`{total}` is the player's active points, before this warn. It works anywhere `{player}` does.

The points written in an item's lore are only text, so change those too if you change `Points`.

### Thresholds
Each threshold is a number of points, with the punishment a player gets for reaching it:

| Setting | What it does |
|---|---|
| `Type` | `BAN` or `MUTE` |
| `Hours` | How long it lasts. `0` is permanent |

- **Only active points count.** Warns that have expired or been removed don't.
- **Each one triggers when it's reached or passed.** Going from 4 points to 5 doesn't mute the player again. If one warn passes several thresholds, only the highest is used.
- **Longer punishments are kept.** Nothing happens if the player already has a ban or mute of that type lasting at least as long.
- **Bypass permissions still work.** A player online with `superreport.banbypass` or `superreport.mutebypass` isn't banned or muted.
- **Removing a warn can undo it.** If the player wouldn't have reached the threshold without that warn, `/unwarn` lifts the ban or mute too. It stays if newer warns still keep them at the threshold, and points expiring never lifts it.
- **To turn them off,** delete the whole `Thresholds` section. It won't come back.

A threshold that isn't set up properly is skipped, and the console says what's wrong with it.

## Adding and removing reasons
- **To add a reason,** add an item under `Slot` with a free slot number.
- **To remove one,** delete its section. It won't come back.
- **To start again from the defaults,** delete the file and restart.
