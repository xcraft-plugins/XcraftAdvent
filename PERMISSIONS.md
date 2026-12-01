# Permissions

Permission defaults are generated into `plugin.yml` by the build.

| Permission | Default | Purpose |
|---|---|---|
| `calendar.ownAndShow` | denied for players | Legacy combined permission for owning and showing a calendar |
| `calendar.own` | granted to players | Allows the player to own/load a calendar |
| `calendar.show` | granted to players | Allows the player to display a calendar |
| `calendar.doors.open` | granted to operators | Allows the player to open calendar doors |

## Calendar access

The modern access check accepts either:

- `calendar.ownAndShow`, or
- both `calendar.own` and `calendar.show`.

This keeps existing servers compatible with the combined
`calendar.ownAndShow` node used by older releases.

## Ownership

`calendar.own` or the legacy `calendar.ownAndShow` permission allows the
player to be loaded into a calendar for the active calendar period.

## Showing

`calendar.show` or the legacy `calendar.ownAndShow` allows the player to receive an
unopened-door reminder and open the calendar view.

## Opening doors

Opening inventory doors or interacting with physical block locations requires
`calendar.doors.open` in addition to the relevant calendar-access checks.

The permission is granted to operators by default.
