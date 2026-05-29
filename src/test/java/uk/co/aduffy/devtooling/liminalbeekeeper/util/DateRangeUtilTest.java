package uk.co.aduffy.devtooling.liminalbeekeeper.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

import org.junit.jupiter.api.Test;

import uk.co.aduffy.devtooling.liminalbeekeeper.domain.Range;

class DateRangeUtilTest {

    private static final SimpleDateFormat DF = new SimpleDateFormat("yyyy-MM-dd HH:mm");

    @Test
    void startOfDay_and_endOfDay_normalizeCalendarDay() throws ParseException {
        Date instant = DF.parse("2026-03-15 14:30:00");
        Date start = DateRangeUtil.startOfDay(instant);
        Date end = DateRangeUtil.endOfDay(instant);

        Calendar c = Calendar.getInstance();
        c.setTime(start);
        assertEquals(0, c.get(Calendar.HOUR_OF_DAY));
        assertEquals(0, c.get(Calendar.MINUTE));
        assertEquals(15, c.get(Calendar.DAY_OF_MONTH));

        c.setTime(end);
        assertEquals(23, c.get(Calendar.HOUR_OF_DAY));
        assertEquals(59, c.get(Calendar.MINUTE));
        assertEquals(15, c.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    void toDayRange_normalizesBothEnds() throws ParseException {
        Range<Date> input = new Range<>(
                DF.parse("2026-03-01 08:00"),
                DF.parse("2026-03-14 18:00"));
        Range<Date> dayRange = DateRangeUtil.toDayRange(input);

        assertEquals(DateRangeUtil.startOfDay(input.getLower()), dayRange.getLower());
        assertEquals(DateRangeUtil.endOfDay(input.getUpper()), dayRange.getUpper());
    }

    @Test
    void resolveVisibleBounds_prefersViewportWhenSet() throws ParseException {
        Range<Date> data = new Range<>(DF.parse("2026-01-01 00:00"), DF.parse("2026-12-31 23:59"));
        Range<Date> viewport = new Range<>(DF.parse("2026-03-01 00:00"), DF.parse("2026-03-31 23:59"));

        assertEquals(viewport, DateRangeUtil.resolveVisibleBounds(data, viewport));
        assertEquals(data, DateRangeUtil.resolveVisibleBounds(data, null));
    }

    @Test
    void clipToBounds_returnsIntersection() throws ParseException {
        Range<Date> item = new Range<>(DF.parse("2026-02-20 00:00"), DF.parse("2026-03-10 00:00"));
        Range<Date> visible = new Range<>(DF.parse("2026-03-01 00:00"), DF.parse("2026-03-31 23:59"));

        Range<Date> clipped = DateRangeUtil.clipToBounds(item, visible);
        assertNotNull(clipped);
        assertEquals(DF.parse("2026-03-01 00:00"), clipped.getLower());
        assertEquals(DF.parse("2026-03-10 00:00"), clipped.getUpper());
    }

    @Test
    void clipToBounds_returnsNullWhenNoOverlap() throws ParseException {
        Range<Date> item = new Range<>(DF.parse("2026-01-01 00:00"), DF.parse("2026-01-31 23:59"));
        Range<Date> visible = new Range<>(DF.parse("2026-03-01 00:00"), DF.parse("2026-03-31 23:59"));

        assertNull(DateRangeUtil.clipToBounds(item, visible));
    }

    @Test
    void clipToBounds_returnsFullItemWhenInsideVisible() throws ParseException {
        Range<Date> visible = new Range<>(DF.parse("2026-03-01 00:00"), DF.parse("2026-03-31 23:59"));
        Range<Date> item = new Range<>(DF.parse("2026-03-05 00:00"), DF.parse("2026-03-10 00:00"));

        Range<Date> clipped = DateRangeUtil.clipToBounds(item, visible);
        assertNotNull(clipped);
        assertEquals(item.getLower(), clipped.getLower());
        assertEquals(item.getUpper(), clipped.getUpper());
    }

    @Test
    void clipToBounds_returnsNullForNullInputs() {
        Range<Date> range = new Range<>(new Date(), new Date());
        assertNull(DateRangeUtil.clipToBounds(null, range));
        assertNull(DateRangeUtil.clipToBounds(range, null));
    }

    @Test
    void getWeekRangeForWeek_spansMondayThroughSunday() throws ParseException {
        Date wednesday = DF.parse("2026-03-11 12:00");
        Range<Date> week = DateRangeUtil.getWeekRangeForWeek(wednesday);

        Calendar c = Calendar.getInstance();
        c.setTime(week.getLower());
        assertEquals(Calendar.MONDAY, c.get(Calendar.DAY_OF_WEEK));
        assertEquals(9, c.get(Calendar.DAY_OF_MONTH));

        c.setTime(week.getUpper());
        assertEquals(Calendar.SUNDAY, c.get(Calendar.DAY_OF_WEEK));
        assertEquals(15, c.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    void getWeekRangeForWeek_excludesWeekendWhenRequested() throws ParseException {
        Date wednesday = DF.parse("2026-03-11 12:00");
        Range<Date> week = DateRangeUtil.getWeekRangeForWeek(wednesday, false);

        Calendar c = Calendar.getInstance();
        c.setTime(week.getUpper());
        assertEquals(Calendar.FRIDAY, c.get(Calendar.DAY_OF_WEEK));
        assertEquals(13, c.get(Calendar.DAY_OF_MONTH));
    }
}
