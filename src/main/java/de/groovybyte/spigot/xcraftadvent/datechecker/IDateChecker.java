package de.groovybyte.spigot.xcraftadvent.datechecker;

public interface IDateChecker {

    int getDayOfMonth();

    boolean isActive();

    boolean canCreateNewCalendar();

    boolean canOpenExistingCalendar();
}
