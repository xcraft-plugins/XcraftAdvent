package de.groovybyte.spigot.xcraftadvent.exception;

import org.bukkit.entity.Player;

public final class MissingPermissionException extends CommandException {
    private final String permission;

    /**
     * Creates a missing-command-permission exception.
     *
     * @param player     player lacking the permission
     * @param permission required permission node
     */
    public MissingPermissionException(Player player, String permission) {
        super("The player " + player.getName() + " is missing the relevant permission \"" + permission + "\"");
        this.permission = permission;
    }

    public String getPermission() {
        return permission;
    }
}
