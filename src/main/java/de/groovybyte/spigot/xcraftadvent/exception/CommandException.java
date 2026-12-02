package de.groovybyte.spigot.xcraftadvent.exception;

/**
 * Base exception for command validation failures.
 */
public sealed abstract class CommandException extends XcraftAdventException
        permits MissingPermissionException {

    protected CommandException(String message) {
        super(message);
    }
}
