# Changelog:

## todo:
- player status checking/listing

## 2.1.0
- added `/advent last` for displaying the oldest unopened reached door and the number of unopened reached doors
- login notifications now include the oldest unopened reached door and total unopened door count
- consolidated split calendar permissions with backward-compatible `calendar.ownAndShow` handling
- separated calendar state, persistence, rewards, location handling, and inventory view responsibilities
- centralized player-facing exception messages in `Messages`
- added structured calendar, command, permission, and door-opening exceptions
- added unit and integration tests for calendar logic, listeners, and commands
- added JSpecify annotations and strict NullAway analysis
- fixed listener, repository, permission, and inventory-view issues

## 2.0.0
- and the Spigot API 26.3 build target for JDK 25
- fix editor GUI navigation between calendar days
- add physical block-location doors for right-clicking and opening registered storage containers
- added `/advent edit <day> addlocation` and `/advent edit <day> clearlocations`
- added `/advent edit <day> additem` and `/advent edit <day> clearitems`
- refreshed opened-door display items in the calendar inventory
- added configuration, permission, command, and build documentation
- added plugin constants and synchronized command labels, aliases, and  permissions across build metadata and code
- split the monolithic plugin class into dedicated command, connection, inventory, and physical-door listeners
- introduced `IServiceProvider` dependency injection
- separated calendar state, rewards, persistence, configuration, and inventory view responsibilities
- added a dedicated persisted player-calendar repository

## 1.5.0
- migrated the project to Gradle from Maven

## 1.4.0
- fixed maven project

## 1.3.1
- added operation delay debug messages for save/load

## 1.3.0
- added command `/advent edit <day> test`

## 1.2.0
- converted the project to Maven
- fixed repeated opening after midnight

## 1.1.0
- only show the calendar on join if there is a door to open
- only show the calendar in Survival mode
- allow `/advent reload` from the console
- prevent players outside the valid calendar period from opening doors
- stop saving all player states when saving one player

## 1.0.1
- renamed XCraftAdvent to XcraftAdvent
- fixed opened-door feedback after rejoin
- fixed the calendar date not updating at midnight

## 1.0.0
- initial plugin
