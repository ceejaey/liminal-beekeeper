package uk.co.aduffy.devtooling.liminalbeekeeper.util;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

/**
 * Utility class providing common date-related operations such as calculating
 * start and end of day times, range checks, date differences, and parsing UTC dates.
 *
 * <p>This class is non-instantiable and consists only of static utility methods.</p>
 *
 * @author Andrew Duffy
 */
public final class DateUtil {

    private DateUtil() {
        // Prevent instantiation
    }

    /**
     * Returns a {@link Date} representing the start of the day (00:00:00.000)
     * for the given date.
     *
     * @param date the input date
     * @return the start of day date, or null if input is null
     */
    public static Date getStartOfDayTime(Date date) {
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
     * Returns a {@link Date} representing the end of the day (23:59:59.000)
     * for the given date.
     *
     * @param date the input date
     * @return the end of day date, or null if input is null
     */
    public static Date getEndofDayTime(Date date) {
        if (date == null) {
            return null;
        }
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.set(Calendar.HOUR_OF_DAY, 23);
        c.set(Calendar.MINUTE, 59);
        c.set(Calendar.SECOND, 59);
        c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }

    /**
     * Checks if the searchDate is within the specified date range (inclusive).
     * If rangeEnd is before rangeStart, they are swapped.
     *
     * @param rangeStart the start date of the range
     * @param rangeEnd   the end date of the range
     * @param searchDate the date to check
     * @return true if searchDate is within the range, false otherwise
     */
    public static boolean isDateInRange(Date rangeStart, Date rangeEnd, Date searchDate) {
        if (searchDate != null && rangeStart != null && rangeEnd != null) {
            if (rangeEnd.before(rangeStart)) {
                Date tempDate = rangeStart;
                rangeStart = rangeEnd;
                rangeEnd = tempDate;
            }

            return !searchDate.before(rangeStart) && !searchDate.after(rangeEnd);
        }
        return false;
    }

    /**
     * Calculates the difference between two dates in whole days.
     *
     * @param date1 the start date
     * @param date2 the end date
     * @return difference in days (can be negative)
     */
    public static long calculateDifferenceInDays(Date date1, Date date2) {
        long diff = date2.getTime() - date1.getTime();
        return TimeUnit.DAYS.convert(diff, TimeUnit.MILLISECONDS);
    }

    /**
     * Calculates the absolute difference between two dates in whole days.
     *
     * @param date1 the first date
     * @param date2 the second date
     * @return absolute difference in days
     */
    public static long calculateAbsoluteDifferenceInDays(Date date1, Date date2) {
        return Math.abs(calculateDifferenceInDays(date1, date2));
    }

    /**
     * Parses a UTC date string in yyyy-MM-dd format to a {@link Date} object.
     *
     * @param string the UTC date string
     * @return parsed Date object
     * @throws ParseException if the string is not in the expected format
     */
    public static Date fromUTC(String string) throws ParseException {
        if (string == null) {
            return null;
        } else if (!string.matches("\\d{4}-\\d{2}-\\d{2}")) {
            throw new ParseException("Unrecognised format", 0);
        }

        DateFormat df = new SimpleDateFormat("yyyy-MM-dd");
        df.setTimeZone(TimeZone.getTimeZone("UTC"));
        return df.parse(string);
    }

}
