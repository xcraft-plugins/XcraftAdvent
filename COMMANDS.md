# Commands

## `/advent`

The main command label is `adventskalender`. The plugin also registers the
aliases `xmas` and `advent`.

```text
/advent
/adventskalender
/xmas
```

Without subcommands, the command opens the calendar inventory when:

- configuration `features.enableInventoryView` is `true`;
- the player has calendar access;
- the player has an active calendar;
- the calendar is currently openable;
- the player is in Survival mode.

`/advent` otherwise reports the applicable permission, state, or game-mode
error.

## `/advent reload`

Reloads `plugins/XcraftAdvent/calendar.cfg`, then refreshes reward and block
location mappings.

```text
/advent reload
```

This subcommand is available only to the console and operators. Non-operator
players receive an operator-only error.

## `/advent last`

Displays the oldest reached door that has not been opened and the number of
unopened reached doors.

```text
/advent last
```

If every reached door is already open, the command reports that no reached
door remains unopened.

## `/advent edit`

Player inventory reward editing is restricted to operators.

```text
/advent edit
```

Opens the calendar editor selection inventory. Each of the 24 door slots
navigates to that door's item reward inventory.

## `/advent edit <day> addcmd <command>`

Adds a command to a door. `<command>` may contain spaces.

```text
/advent edit 12 addcmd say @p opened door 12
```

## `/advent edit <day> clearcmds`

Removes all configured commands from a door.

```text
/advent edit 12 clearcmds
```

## `/advent edit <day> additem`

Adds the item currently in the operator's main hand to a door.

```text
/advent edit 12 additem
```

## `/advent edit <day> clearitems`

Removes all ItemStack rewards from a door.

```text
/advent edit 12 clearitems
```

## `/advent edit <day> addlocation`

Associates the storage container currently targeted by the operator with a
door.

```text
/advent edit 12 addlocation
```

The target must be a storage container. Block locations are only used when
configuration `features.enableBlockLocations` is `true`.

## `/advent edit <day> clearlocations`

Removes every block location associated with a door.

```text
/advent edit 12 clearlocations
```

## `/advent edit <day> test`

Grants the configured reward of a door for testing, using the configured
full-inventory policy.

```text
/advent edit 12 test
```

The day must be between `1` and `24`.
