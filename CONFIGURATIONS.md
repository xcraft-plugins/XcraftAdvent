# Configuration

The plugin configuration is stored at:

```text
plugins/XcraftAdvent/calendar.cfg
```

It is loaded on startup and can be reloaded with `/advent reload`.

## Feature settings

The following keys are added automatically with their default values:

```yaml
features:
  enableInventoryView: false
  enableBlockLocations: false

rewards:
  fullInventoryAction: FAIL_OPENING

debug:
  enabled: false
```

### `features.enableInventoryView`

When `true`, `/advent`, `/adventskalender`, `/xmas`, and the inventory view
may be used to open calendar doors.

The default is `false`.

### `features.enableBlockLocations`

When `true`, configured physical block locations are active and interacting
with those blocks may open the corresponding door.

The default is `false`.

### `rewards.fullInventoryAction`

Controls what happens when a door's item rewards cannot fit in a player's
inventory.

Allowed values:

- `FAIL_OPENING` - does not open the door or run the reward.
- `DROP_ITEMS` - runs commands and drops items that cannot fit naturally near
  the player.

The default is `FAIL_OPENING`.

Invalid values fall back to `FAIL_OPENING`.

## `debug.enabled`

When `true`, the plugin uses `DebugDateChecker` instead of the real date checker.
The debug checker allows calendar access and reports door day `1`.

The default is `false`. Use this only for local testing.

## Door rewards

Each door is numbered from `1` to `24`. Items and commands are stored below
the matching door:

```yaml
rewards:
  door1:
    item1:
      ==: org.bukkit.inventory.ItemStack
      type: DIAMOND
      amount: 1
    commands:
      - say @p opened the first door
  door2:
    item1:
      ==: org.bukkit.inventory.ItemStack
      type: EMERALD
      amount: 3
```

`item1`, `item2`, and subsequent keys add more ItemStacks to the same door.
The Bukkit item serialization may include additional fields such as metadata,
durability, or version data. Using `/advent edit <day> add` and
`/advent edit <day> clear` is recommended for editing item rewards.

Door commands are configured as a YAML string list. `@p` is replaced with the
player name before the command is dispatched from the server console.

An empty door has neither items nor commands and cannot be opened until it is
configured.

## Block locations

Physical block associations are stored in a door's `locations` list:

```yaml
rewards:
  door12:
    locations:
      - ==: org.bukkit.Location
        world: world
        x: 100
        y: 64
        z: -20
        yaw: 0.0
        pitch: 0.0
```

Usually these entries should be created with:

```text
/advent edit 12 addlocation
```

The player must target a supported storage container, and no container may be
associated with more than one door.

## Player data

Opened-door state is not configured in `calendar.cfg`. It is persisted in:

```text
plugins/XcraftAdvent/players.data
```
