# XcraftAdvent

XcraftAdvent is a Spigot/Paper Advent calendar plugin for Minecraft 26.3.
It displays 24 doors, grants configured rewards, persists each player's opened
doors, and optionally connects rewards to real block locations.

## Requirements

- JDK 25
- Gradle 9.9 through the included Gradle wrapper
- A Spigot-compatible server using the configured API version `26.3`

## Building

From the project root:

```shell
./gradlew.bat clean jar
```

On a POSIX shell:

```shell
./gradlew clean jar
```

The `jar` task generates `plugin.yml`, compiles the plugin, and includes
`CHANGELOG.md` in the final archive.

The resulting plugin JAR is written to:

```text
build/libs/XCraftAdvent-2.0.0.jar
```

Useful Gradle tasks:

```shell
./gradlew.bat test
./gradlew.bat build
./gradlew.bat spigotPlugin
```

`build` runs tests and creates the plugin JAR. `spigotPlugin` generates
`build/resources/main/plugin.yml` from the ManaDrop configuration.

## Installation

1. Build the plugin JAR.
2. Copy the JAR to the server's `plugins/` directory.
3. Start the server once to generate `plugins/XcraftAdvent/calendar.cfg`.
4. Configure rewards and feature flags in `calendar.cfg`.
5. Reload the configuration with `/advent reload`.

Player open-status data is stored separately in `plugins/XcraftAdvent/players.data`.

## Documentation

- [Configuration format](CONFIGURATIONS.md)
- [Permissions](PERMISSIONS.md)
- [Commands](COMMANDS.md)
- [Changelog](CHANGELOG.md)
