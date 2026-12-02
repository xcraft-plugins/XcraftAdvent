package de.groovybyte.spigot.xcraftadvent;

import de.groovybyte.spigot.xcraftadvent.entity.BlockLocation;
import de.groovybyte.spigot.xcraftadvent.entity.CalendarState;
import de.groovybyte.spigot.xcraftadvent.entity.DoorReward;
import de.groovybyte.spigot.xcraftadvent.service.CalendarLocationService;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.permissions.Permissible;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CalendarCoreTest {

    @TempDir
    Path tempDir;

    @Test
    void calendarStateTracksReachedAndOpenedDoors() {
        PlayerStub player = new PlayerStub();
        CalendarState state = new CalendarState(player.player, 0);

        assertFalse(state.isOpen(0));
        assertEquals(0, state.getNumberOfOpenableDays(-1));
        assertEquals(5, state.getNumberOfOpenableDays(5));
        assertEquals(1, state.getFirstUnopenedDay(5).orElseThrow());

        state.markOpened(1);
        state.markOpened(25);
        assertTrue(state.isOpen(1));
        assertFalse(state.isOpen(25));
        assertEquals(4, state.getNumberOfOpenableDays(5));
    }

    @Test
    void calendarRewardsLoadAndValidateConfiguredDays() {
        YamlConfiguration config = new YamlConfiguration();
        config.set("rewards.door1.commands", List.of("say hello"));
        CalendarRewards rewards = new CalendarRewards();
        rewards.load(config);

        assertTrue(rewards.get(1).isPresent());
        assertArrayEquals(new String[]{"say hello"}, rewards.get(1).orElseThrow().getCommands());
        assertTrue(rewards.get(24).orElseThrow().isEmpty());
        assertTrue(rewards.get(0).isEmpty());
        assertTrue(rewards.get(25).isEmpty());
        assertThrows(UnsupportedOperationException.class,
                () -> rewards.asMap().put(1, new DoorReward(1, List.of(), List.of())));
    }

    @Test
    void calendarLocationServiceAssociatesClearsAndSavesLocations() {
        CalendarRewards rewards = new CalendarRewards();
        rewards.load(new YamlConfiguration());
        CalendarLocationService locations = new CalendarLocationService(rewards);
        World world = mock(World.class);
        Location location = new Location(world, 2, 3, 4);

        locations.associate(location, 7);

        assertEquals(1, locations.getAssociationCount());
        assertTrue(locations.hasAssociation(BlockLocation.fromLocation(location)));
        assertEquals(7, locations.getDoor(BlockLocation.fromLocation(location)).getDay());

        YamlConfiguration config = new YamlConfiguration();
        locations.save(config);
        assertNotNull(config.getList("rewards.door7.locations"));

        locations.clear(7);
        assertEquals(0, locations.getAssociationCount());
    }

    @Test
    void pluginConfigurationFeatureAndRewardFallbacks() {
        File file = tempDir.resolve("calendar.yml").toFile();
        PluginConfiguration config = new PluginConfiguration(file);
        config.getConfiguration().set(PluginConfiguration.ENABLE_INVENTORY_VIEW, true);
        config.getConfiguration().set(PluginConfiguration.ENABLE_BLOCK_LOCATIONS, true);
        config.getConfiguration().set(PluginConfiguration.FULL_INVENTORY_ACTION, "invalid");

        assertTrue(config.isInventoryViewEnabled());
        assertTrue(config.isBlockLocationsEnabled());
        assertEquals(PluginConfiguration.FullInventoryAction.FAIL_OPENING,
                config.getFullInventoryAction());
    }

    @Test
    void permissionsAcceptCombinedOrSplitNodes() {
        Permissible combined = mock(Permissible.class);
        when(combined.hasPermission(Permissions.OWN_AND_SHOW)).thenReturn(true);

        Permissible split = mock(Permissible.class);
        when(split.hasPermission(Permissions.OWN_CALENDAR)).thenReturn(true);
        when(split.hasPermission(Permissions.SHOW_CALENDAR)).thenReturn(true);

        assertTrue(Permissions.hasCalendarAccess(combined));
        assertTrue(Permissions.hasCalendarAccess(split));
        assertFalse(Permissions.hasCalendarAccess(mock(Permissible.class)));
    }

    private static final class PlayerStub {
        private final Player player = mock(Player.class);

        private PlayerStub() {
            when(player.getUniqueId()).thenReturn(java.util.UUID.randomUUID());
            when(player.getName()).thenReturn("TestPlayer");
        }
    }
}
