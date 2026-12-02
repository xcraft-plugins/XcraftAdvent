package de.groovybyte.spigot.xcraftadvent.entity;

import org.bukkit.entity.Player;

import java.util.OptionalInt;
import java.util.UUID;
import java.util.stream.IntStream;

/**
 * Holds the player-specific opened-door state of an advent calendar.
 * It does not award rewards or create or render a view.
 */
public final class CalendarState {

    private final Player owner;
    private int openStatus;

    public CalendarState(Player owner, int openStatus) {
        this.owner = owner;
        this.openStatus = openStatus;
    }

    /**
     * Returns the player who owns this calendar state.
     *
     * @return the owner
     */
    public Player getOwner() {
        return owner;
    }

    /**
     * Checks whether a day is marked as opened.
     *
     * @param day calendar day from 1 to 24
     * @return true when the day is opened
     */
    public boolean isOpen(int day) {
        return day >= 1 && day <= 24
                && ((openStatus >> (day - 1)) & 0b1) == 0b1;
    }

    /**
     * Marks a valid day as opened.
     *
     * @param day calendar day from 1 to 24
     */
    public void markOpened(int day) {
        if (day >= 1 && day <= 24) {
            openStatus |= 0b1 << (day - 1);
        }
    }

    /**
     * Returns whether at least one door has been reached but is still closed.
     *
     * @param currentDay current calendar day
     * @return true when an unopened reached door exists
     */
    public boolean hasClosedDoors(int currentDay) {
        return getNumberOfOpenableDays(currentDay) > 0;
    }

    /**
     * Returns the first reached day that has not been opened.
     *
     * @param currentDay current calendar day
     * @return the first unopened reached day, or empty
     */
    public OptionalInt getFirstUnopenedDay(int currentDay) {
        return openableDays(currentDay)
                .filter(day -> !isOpen(day))
                .findFirst();
    }

    /**
     * Counts reached days that have not been opened.
     *
     * @param currentDay current calendar day
     * @return number of unopened reached days
     */
    public int getNumberOfOpenableDays(int currentDay) {
        return (int) openableDays(currentDay)
                .filter(day -> !isOpen(day))
                .count();
    }

    private IntStream openableDays(int currentDay) {
        int lastDay = Math.clamp(currentDay, 0, 24);
        return IntStream.rangeClosed(1, lastDay);
    }

    public boolean isFullyOpened() {
        return 0b1111_1111_1111_1111_1111_1111 == openStatus;
    }

    /**
     * @return the persisted 24-bit opened-door state
     */
    public int getOpenStatus() {
        return openStatus;
    }

    /**
     * @return the owner's unique identifier
     */
    public UUID getOwnerId() {
        return owner.getUniqueId();
    }

    @Override
    public boolean equals(Object obj) {
        return obj instanceof CalendarState other
                && owner.getUniqueId().equals(other.owner.getUniqueId());
    }

    @Override
    public int hashCode() {
        return owner.getUniqueId().hashCode();
    }

    @Override
    public String toString() {
        return String.format("Calendar[%s]=%b", owner.getName(), openStatus);
    }
}
