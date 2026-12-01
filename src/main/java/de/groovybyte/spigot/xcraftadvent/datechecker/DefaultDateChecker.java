package de.groovybyte.spigot.xcraftadvent.datechecker;

import com.google.common.collect.Range;

import java.time.Clock;
import java.time.Month;
import java.time.MonthDay;

public class DefaultDateChecker implements IDateChecker {

    private final Clock clock;
    private final Range<Integer> calendarCreationDates = Range.closed(1, 24);
    private final Range<Integer> calendarOpeningDates = Range.closed(1, 31);

    public DefaultDateChecker() {
        this(Clock.systemDefaultZone());
    }

    public DefaultDateChecker(Clock clock) {
        this.clock = clock;
    }

    private MonthDay currentMonthDay() {
        return MonthDay.now(clock);
    }

    private boolean isDecember() {
        return currentMonthDay().getMonth().equals(Month.DECEMBER);
    }

    @Override
    public int getDayOfMonth() {
        return currentMonthDay().getDayOfMonth();
    }

    @Override
    public boolean isActive() {
        return isDecember();
    }

    @Override
    public boolean canCreateNewCalendar() {
        return isActive() && calendarCreationDates.contains(getDayOfMonth());
    }

    @Override
    public boolean canOpenExistingCalendar() {
        return isActive() && calendarOpeningDates.contains(getDayOfMonth());
    }
}
