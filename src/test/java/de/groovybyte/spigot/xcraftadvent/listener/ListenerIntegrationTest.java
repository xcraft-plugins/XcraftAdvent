package de.groovybyte.spigot.xcraftadvent.listener;

import de.groovybyte.spigot.xcraftadvent.*;
import de.groovybyte.spigot.xcraftadvent.datechecker.IDateChecker;
import de.groovybyte.spigot.xcraftadvent.service.CalendarLocationService;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.HumanEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.InventoryView;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.*;

class ListenerIntegrationTest {

    @Test
    void connectionListenerLoadsAndUnloadsCalendars() throws Exception {
        Player player = player();
        CalendarService calendars = mock(CalendarService.class);
        IServiceProvider services = provider(Map.of(CalendarService.class, calendars));
        ConnectionListener listener = new ConnectionListener(services);

        listener.onPlayerJoin(new PlayerJoinEvent(player, ""));
        listener.onPlayerQuit(new PlayerQuitEvent(player, ""));

        verify(calendars).loadCalendar(player);
        verify(calendars).unloadCalendar(player);
    }

    @Test
    void inventoryClickIgnoresNonPlayer() {
        HumanEntity human = mock(HumanEntity.class);
        InventoryClickEvent event = mock(InventoryClickEvent.class);
        when(event.getWhoClicked()).thenReturn(human);

        InventoryListener listener = new InventoryListener(provider(Map.of(
                CalendarEditor.class, mock(CalendarEditor.class),
                CalendarService.class, mock(CalendarService.class),
                JavaPlugin.class, mock(JavaPlugin.class))));

        listener.onInventoryClick(event);
        verify(event, never()).setCancelled(true);
    }

    @Test
    void inventoryCloseIgnoresNonPlayer() {
        HumanEntity human = mock(HumanEntity.class);
        InventoryView view = mock(InventoryView.class);
        when(view.getPlayer()).thenReturn(human);
        InventoryCloseEvent event = new InventoryCloseEvent(view);
        CalendarEditor editor = mock(CalendarEditor.class);

        InventoryListener listener = new InventoryListener(provider(Map.of(
                CalendarEditor.class, editor,
                CalendarService.class, mock(CalendarService.class),
                JavaPlugin.class, mock(JavaPlugin.class))));
        listener.onInventoryClose(event);

        verify(editor, never()).stopEditing();
    }

    @Test
    void doorListenerDisabledAndWrongActionAreNoOps() {
        Player player = player();
        PluginConfiguration config = mock(PluginConfiguration.class);
        when(config.isBlockLocationsEnabled()).thenReturn(false);
        DoorLocationListener listener = new DoorLocationListener(provider(Map.of(
                CalendarLocationService.class, mock(CalendarLocationService.class),
                CalendarService.class, mock(CalendarService.class),
                CalendarRepository.class, mock(CalendarRepository.class),
                IDateChecker.class, mock(IDateChecker.class),
                PluginConfiguration.class, config)));

        Block block = mock(Block.class);
        PlayerInteractEvent event = new PlayerInteractEvent(
                player, Action.LEFT_CLICK_BLOCK, null, block, BlockFace.UP);
        listener.onPlayerInteract(event);
        assertFalse(event.isCancelled());

        InventoryOpenEvent open = new InventoryOpenEvent(mock(InventoryView.class));
        listener.onInventoryOpen(open);
        assertFalse(open.isCancelled());
    }

    private static Player player() {
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(player.getName()).thenReturn("TestPlayer");
        org.bukkit.entity.Player.Spigot spigot = mock(org.bukkit.entity.Player.Spigot.class);
        when(player.spigot()).thenReturn(spigot);
        return player;
    }

    private static IServiceProvider provider(Map<Class<?>, Object> values) {
        return new IServiceProvider() {
            @Override
            public <S> S getService(Class<? extends S> serviceType) {
                return serviceType.cast(Objects.requireNonNull(
                        values.get(serviceType), serviceType.getName()));
            }
        };
    }
}
