package de.groovybyte.spigot.xcraftadvent.view;

import de.groovybyte.spigot.xcraftadvent.entity.CalendarState;

public interface ICalendarView {
    /**
     * @return the calendar state displayed by this view
     */
    CalendarState getCalendar();

    /**
     * Opens this view for its owner.
     */
    void show();

    /**
     * Refreshes the rendered calendar state.
     */
    void update();

}
