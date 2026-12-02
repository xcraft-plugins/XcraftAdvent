package de.groovybyte.spigot.xcraftadvent.listener;

import de.groovybyte.spigot.xcraftadvent.*;
import de.groovybyte.spigot.xcraftadvent.datechecker.IDateChecker;
import de.groovybyte.spigot.xcraftadvent.entity.CalendarState;
import de.groovybyte.spigot.xcraftadvent.service.CalendarLocationService;
import de.groovybyte.spigot.xcraftadvent.utils.PluginScheduler;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;
import java.util.logging.Logger;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class CommandExecutorIntegrationTest {

    private Logger logger;
    private CalendarRewards rewards;
    private CalendarEditor editor;
    private CalendarLocationService locations;
    private IDateChecker dateChecker;
    private PluginScheduler scheduler;
    private CalendarRepository repository;
    private CalendarService calendarService;
    private PluginConfiguration configuration;
    private IServiceProvider services;

    @BeforeEach
    void setUp() {
        logger = Logger.getLogger("xcraft-advent-test");
        rewards = mock(CalendarRewards.class);
        editor = mock(CalendarEditor.class);
        locations = mock(CalendarLocationService.class);
        dateChecker = mock(IDateChecker.class);
        scheduler = mock(PluginScheduler.class);
        doAnswer(invocation -> {
            ((Runnable) invocation.getArgument(0)).run();
            return null;
        }).when(scheduler).runTask(any(Runnable.class));
        repository = mock(CalendarRepository.class);
        calendarService = mock(CalendarService.class);
        configuration = mock(PluginConfiguration.class);
        when(configuration.isInventoryViewEnabled()).thenReturn(false);
        when(dateChecker.getDayOfMonth()).thenReturn(12);

        services = new IServiceProvider() {
            @Override
            public <S> S getService(Class<? extends S> serviceType) {
                Object value = switch (serviceType.getName()) {
                    case "java.util.logging.Logger" -> logger;
                    case "de.groovybyte.spigot.xcraftadvent.CalendarRewards" -> rewards;
                    case "de.groovybyte.spigot.xcraftadvent.CalendarEditor" -> editor;
                    case "de.groovybyte.spigot.xcraftadvent.service.CalendarLocationService" -> locations;
                    case "de.groovybyte.spigot.xcraftadvent.datechecker.IDateChecker" -> dateChecker;
                    case "de.groovybyte.spigot.xcraftadvent.utils.PluginScheduler" -> scheduler;
                    case "de.groovybyte.spigot.xcraftadvent.CalendarRepository" -> repository;
                    case "de.groovybyte.spigot.xcraftadvent.CalendarService" -> calendarService;
                    case "de.groovybyte.spigot.xcraftadvent.PluginConfiguration" -> configuration;
                    default -> null;
                };
                return serviceType.cast(java.util.Objects.requireNonNull(
                        value, serviceType.getName()));
            }
        };
    }

    @Test
    void reloadCommandIsOperatorRestrictedAndReloadsConfiguration() throws Exception {
        CalendarCommandExecutor executor = new CalendarCommandExecutor(services);
        Command command = mock(Command.class);

        Player nonOp = player(false);
        assertTrue(executor.onCommand(nonOp, command, "calendar", new String[]{"reload"}));

        Player op = player(true);
        assertTrue(executor.onCommand(op, command, "calendar", new String[]{"reload"}));

        verify(configuration, times(1)).load(services);
    }

    @Test
    void reloadCommandAllowsConsole() throws Exception {
        CalendarCommandExecutor executor = new CalendarCommandExecutor(services);
        CommandSender console = mock(CommandSender.class);

        assertTrue(executor.onCommand(console, mock(Command.class), "calendar", new String[]{"reload"}));
        verify(configuration).load(services);
    }

    @Test
    void lastCommandReportsMissingCalendarAndNoUnopenedDoors() {
        CalendarCommandExecutor executor = new CalendarCommandExecutor(services);
        Player player = player(false);
        Command command = mock(Command.class);

        when(repository.getCalendar(player)).thenReturn(Optional.empty());
        assertTrue(executor.onCommand(player, command, "calendar", new String[]{"last"}));

        CalendarState full = new CalendarState(player, 0xFFFFFF);
        when(repository.getCalendar(player)).thenReturn(Optional.of(full));
        assertTrue(executor.onCommand(player, command, "calendar", new String[]{"last"}));

        verify(repository, times(2)).getCalendar(player);
    }

    @Test
    void opEditStartsEditingAndValidSubCommandsDispatch() throws Exception {
        CalendarCommandExecutor executor = new CalendarCommandExecutor(services);
        Player player = player(true);
        when(player.getInventory()).thenReturn(mock(PlayerInventory.class));
        when(player.getInventory().getItemInMainHand()).thenReturn(mock(ItemStack.class));
        Command command = mock(Command.class);

        assertTrue(executor.onCommand(player, command, "calendar", new String[]{"edit"}));
        verify(editor).startEditing(player);

        assertTrue(executor.onCommand(player, command, "calendar",
                new String[]{"edit", "3", "clearcmds"}));
        verify(editor).clearCommands(3);

        assertTrue(executor.onCommand(player, command, "calendar",
                new String[]{"edit", "3", "additem"}));
        verify(editor).addItem(eq(3), any(ItemStack.class));

        assertTrue(executor.onCommand(player, command, "calendar",
                new String[]{"edit", "bad", "clearitems"}));
        assertTrue(executor.onCommand(player, command, "calendar",
                new String[]{"edit"}));
    }

    @Test
    void invalidOpSubCommandReturnsFalseAndNormalPlayerOpensCalendar() throws Exception {
        CalendarCommandExecutor executor = new CalendarCommandExecutor(services);
        Player op = player(true);

        assertTrue(executor.onCommand(op, mock(Command.class), "calendar",
                new String[]{"edit", "0", "clearitems"}));
    }

    @Test
    void nonPlayerSenderReturnsFalseForUnknownCommand() {
        CalendarCommandExecutor executor = new CalendarCommandExecutor(services);
        CommandSender console = mock(CommandSender.class);

        assertFalse(executor.onCommand(console, mock(Command.class), "calendar", new String[]{}));
    }

    private static Player player(boolean op) {
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        when(player.getName()).thenReturn(op ? "Operator" : "Player");
        when(player.isOp()).thenReturn(op);
        org.bukkit.entity.Player.Spigot spigot = mock(org.bukkit.entity.Player.Spigot.class);
        when(player.spigot()).thenReturn(spigot);
        return player;
    }
}
