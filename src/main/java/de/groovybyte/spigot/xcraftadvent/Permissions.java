package de.groovybyte.spigot.xcraftadvent;

import org.bukkit.permissions.Permissible;

public class Permissions {

    /* fix: give item only in gm 0 */
    //public final String PERM_admin_peek = "calendar.admin.showAny";
    public final static String OWN_CALENDAR = PluginConstants.PERMISSION_OWN_CALENDAR;
    public final static String SHOW_CALENDAR = PluginConstants.PERMISSION_SHOW_CALENDAR;
    public final static String OPEN_CALENDAR_DOORS = PluginConstants.PERMISSION_OPEN_CALENDAR_DOORS;
    /**
     * Combined permission that acts as an alternative to {@link #OWN_CALENDAR}
     * AND {@link #SHOW_CALENDAR}. Granted via the command permission in plugin.yml
     * for backward compatibility with the 2.0.0-alpha2 JAR.
     */
    public final static String OWN_AND_SHOW = PluginConstants.PERMISSION_OWN_AND_SHOW;

    /**
     * Checks whether a player has calendar access: either the combined
     * {@link #OWN_AND_SHOW} permission OR both {@link #OWN_CALENDAR} and
     * {@link #SHOW_CALENDAR} individually.
     */
    public static boolean hasCalendarAccess(Permissible permissible) {
        return canOwnCalendar(permissible) && canShowCalendar(permissible);
    }

    /**
     * Checks whether a player may open calendar doors.
     *
     * @param permissible player or other permission source
     * @return true when the door-opening permission is granted
     */
    public static boolean canOpenDoors(Permissible permissible) {
        return permissible.hasPermission(OPEN_CALENDAR_DOORS);
    }

    /**
     * Checks whether a player may own/load a calendar.
     *
     * @param permissible player or other permission source
     * @return true when combined or individual ownership permission is granted
     */
    public static boolean canOwnCalendar(Permissible permissible) {
        return permissible.hasPermission(OWN_AND_SHOW)
                || permissible.hasPermission(OWN_CALENDAR);
    }

    /**
     * Checks whether a player may show an owned calendar.
     *
     * @param permissible player or other permission source
     * @return true when combined or individual show permission is granted
     */
    public static boolean canShowCalendar(Permissible permissible) {
        return permissible.hasPermission(OWN_AND_SHOW)
                || permissible.hasPermission(SHOW_CALENDAR);
    }

}
