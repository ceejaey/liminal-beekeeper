package uk.co.aduffy.vibeless.liminalbeekeeper.util;

import java.util.Calendar;
import java.util.Date;

import uk.co.aduffy.vibeless.liminalbeekeeper.domain.Range;

/**
 * Utility class providing methods for working with dates and ranges of dates.
 * Includes methods for constructing weekly, quarterly, and yearly ranges,
 * calculating differences between dates, and converting durations to time strings.
 *
 * <p>This class is non-instantiable and consists only of static utility methods.</p>
 *
 * @author Andrew Duffy
 */
public final class DateRangeUtil {

    private DateRangeUtil() {
        // Prevent instantiation
    }

    /**
     * Returns a {@link Range} representing the year containing the given date.
     *
     * @param date the date
     * @return a Range from the start to end of the year
     */
    public static Range<Date> getYearContaining(Date date) {
        Calendar c = Calendar.getInstance();
        c.setTime(date);

        c.set(Calendar.DAY_OF_YEAR, 1);
        Date start = c.getTime();

        c.set(Calendar.MONTH, Calendar.DECEMBER);
        c.set(Calendar.DAY_OF_MONTH, 31);
        Date end = c.getTime();

        return new Range<>(start, end);
    }

    /**
     * Converts a duration in milliseconds to a HH:MM:SS formatted string.
     *
     * @param time duration in milliseconds
     * @return formatted time string
     */
    public static String toTimeString(long time) {
        long totalSeconds = Math.abs(time) / 1000;

        long seconds = totalSeconds % 60;
        long minutes = (totalSeconds / 60) % 60;
        long hours = (totalSeconds / 3600) % 24;

        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    /**
     * Returns the week range (Monday to Sunday) containing the specified date.
     *
     * @param start the date
     * @return the week range
     */
    public static Range<Date> getWeekRangeForWeek(Date start) {
        return getWeekRangeForWeek(start, true);
    }

    /**
     * Returns the week range containing the specified date, optionally including the weekend.
     *
     * @param start          the date
     * @param includeWeekend whether to include Saturday and Sunday
     * @return the week range
     */
    public static Range<Date> getWeekRangeForWeek(Date start, boolean includeWeekend) {
        Date weekStart = getFirstDateForMondayBeforeDate(start);
        Date weekEndDate = getFirstDateForDayAfterDate(start, includeWeekend ? Calendar.SUNDAY : Calendar.FRIDAY);

        Calendar cal1 = Calendar.getInstance();
        cal1.setTime(weekStart);
        cal1.set(Calendar.HOUR_OF_DAY, 0);
        cal1.set(Calendar.MINUTE, 0);
        cal1.set(Calendar.SECOND, 0);
        cal1.set(Calendar.MILLISECOND, 0);

        Calendar cal2 = Calendar.getInstance();
        cal2.setTime(weekEndDate);
        cal2.set(Calendar.HOUR_OF_DAY, 23);
        cal2.set(Calendar.MINUTE, 59);
        cal2.set(Calendar.SECOND, 59);
        cal2.set(Calendar.MILLISECOND, 999);

        return new Range<>(cal1.getTime(), cal2.getTime());
    }

    /**
     * Checks if the given date falls on the specified day of the week.
     *
     * @param date     the date to check
     * @param dayField the Calendar day constant (e.g. Calendar.MONDAY)
     * @return true if the date is on the specified day, false otherwise
     */
    public static boolean isDateSpecifiedDay(Date date, Integer dayField) {
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        return c.get(Calendar.DAY_OF_WEEK) == dayField;
    }

    /**
     * Returns the Monday before or equal to the given date.
     *
     * @param date the reference date
     * @return the Monday date
     */
    public static Date getFirstDateForMondayBeforeDate(Date date) {
        return getFirstDateForDayBeforeDate(date);
    }

    /**
     * Returns the Monday before or equal to the given date.
     *
     * @param date the reference date
     * @return the Monday date
     */
    public static Date getFirstDateForDayBeforeDate(Date date) {
        Calendar now = Calendar.getInstance();
        now.setTime(date);
        int weekday = now.get(Calendar.DAY_OF_WEEK);
        if (weekday != Calendar.MONDAY) {
            int days = (Calendar.SATURDAY - weekday + 2) % 7;
            now.add(Calendar.DAY_OF_YEAR, days - 7);
        }
        return now.getTime();
    }

    /**
     * Returns the first date after the given date corresponding to the specified day of week.
     *
     * @param date             the reference date
     * @param calendarDayField the Calendar day constant
     * @return the next date matching the specified day
     */
    public static Date getFirstDateForDayAfterDate(Date date, Integer calendarDayField) {
        Calendar c = Calendar.getInstance();
        c.setFirstDayOfWeek(Calendar.MONDAY);
        c.setTime(date);

        int days = 7 - (calendarDayField % 7);
        c.add(Calendar.DAY_OF_YEAR, days);

        return c.getTime();
    }

    /**
     * Calculates the absolute difference in milliseconds between two dates in the given range.
     *
     * @param dateRange the date range
     * @return difference in milliseconds
     */
    public static double calculateDifferenceInMilliSeconds(Range<Date> dateRange) {
        long milis1 = dateRange.getLower().getTime();
        long milis2 = dateRange.getUpper().getTime();
        return Math.abs(milis2 - milis1);
    }

    public static double calculateDifferenceInSeconds(Range<Date> dateRange) {
        return calculateDifferenceInMilliSeconds(dateRange) / 1000;
    }

    public static double calculateDifferenceInMinutes(Range<Date> dateRange) {
        return calculateDifferenceInSeconds(dateRange) / 60;
    }

    public static double calculateDifferenceInHours(Range<Date> dateRange) {
        return calculateDifferenceInMinutes(dateRange) / 60;
    }

    public static double calculateDifferenceInDays(Range<Date> dateRange) {
        return calculateDifferenceInHours(dateRange) / 24;
    }

    /**
     * Calculates the difference between dates in the specified calendar field.
     *
     * @param dateRange     the date range
     * @param calendarfield Calendar field to calculate (e.g. Calendar.SECOND)
     * @return difference in specified unit
     */
    public static double calculateDifferenceBetween(Range<Date> dateRange, Integer calendarfield) {
        double diff = dateRange.getUpper().getTime() - dateRange.getLower().getTime();

        switch (calendarfield) {
            case Calendar.MILLISECOND:
                return diff;
            case Calendar.SECOND:
                return diff / 1000;
            case Calendar.MINUTE:
                return diff / (60 * 1000);
            case Calendar.HOUR:
                return diff / (60 * 60 * 1000);
            case Calendar.DATE:
            case Calendar.DAY_OF_YEAR:
            case Calendar.DAY_OF_WEEK:
                return diff / (24 * 60 * 60 * 1000);
            default:
                throw new IllegalArgumentException("Field specified is not a supported calendar field");
        }
    }

    /**
     * Returns the quarter number for the given month.
     *
     * @param month month index (0-based)
     * @return quarter number (0-based)
     */
    public static int getQuarter(int month) {
        return month / 3;
    }

    /**
     * Returns a {@link Range} representing the quarter containing the given date.
     *
     * @param date the date
     * @return range for the quarter
     */
    public static Range<Date> getQuarterContaining(Date date) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.setTime(date);

        final int quarter = c.get(Calendar.MONTH) / 3;
        c.set(Calendar.MONTH, quarter * 3);
        c.set(Calendar.DAY_OF_MONTH, 1);
        Date start = c.getTime();

        c.add(Calendar.MONTH, 2);
        c.set(Calendar.DAY_OF_MONTH, c.getActualMaximum(Calendar.DAY_OF_MONTH));
        Date end = c.getTime();

        return new Range<>(start, end);
    }

    /**
     * @deprecated use {@link Range#intersects(Range)} directly
     */
    @Deprecated
    public static boolean intersects(int r1start, int r1end, int r2start, int r2end) {
        Range<Integer> r1 = new Range<>(r1start, r1end);
        Range<Integer> r2 = new Range<>(r2start, r2end);
        return r1.intersects(r2);
    }

    /**
     * @deprecated use {@link Range#intersects(Range)} directly
     */
    @Deprecated
    public static boolean intersects(long r1start, long r1end, long r2start, long r2end) {
        Range<Long> r1 = new Range<>(r1start, r1end);
        Range<Long> r2 = new Range<>(r2start, r2end);
        return r1.intersects(r2);
    }

    /**
     * Returns the start of the calendar day for the given instant.
     */
    public static Date startOfDay(Date date) {
        if (date == null) {
            return null;
        }
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }

    /**
     * Returns the end of the calendar day for the given instant.
     */
    public static Date endOfDay(Date date) {
        if (date == null) {
            return null;
        }
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.set(Calendar.HOUR_OF_DAY, 23);
        c.set(Calendar.MINUTE, 59);
        c.set(Calendar.SECOND, 59);
        c.set(Calendar.MILLISECOND, 999);
        return c.getTime();
    }

    /**
     * Normalizes both ends of a range to calendar-day boundaries.
     */
    public static Range<Date> toDayRange(Range<Date> range) {
        if (range == null || range.getLower() == null || range.getUpper() == null) {
            return range;
        }
        return new Range<>(startOfDay(range.getLower()), endOfDay(range.getUpper()));
    }

    /**
     * Normalizes sprint-style start/end dates to a day-aligned range.
     */
    public static Range<Date> toDayRange(Date start, Date end) {
        if (start == null || end == null) {
            return null;
        }
        return new Range<>(startOfDay(start), endOfDay(end));
    }

    /**
     * Returns the range to render: viewport when set, otherwise the full data extent.
     */
    public static Range<Date> resolveVisibleBounds(Range<Date> dataExtent, Range<Date> viewport) {
        if (viewport != null) {
            return viewport;
        }
        return dataExtent;
    }

    /**
     * Returns the intersection of {@code inner} with {@code outer}, or {@code null} if they do not overlap.
     */
    public static Range<Date> clipToBounds(Range<Date> inner, Range<Date> outer) {
        if (inner == null || outer == null
                || inner.getLower() == null || inner.getUpper() == null
                || outer.getLower() == null || outer.getUpper() == null) {
            return null;
        }
        if (!inner.intersects(outer)) {
            return null;
        }
        Date lower = inner.getLower().after(outer.getLower()) ? inner.getLower() : outer.getLower();
        Date upper = inner.getUpper().before(outer.getUpper()) ? inner.getUpper() : outer.getUpper();
        if (lower.after(upper)) {
            return null;
        }
        return new Range<>(lower, upper);
    }

}
