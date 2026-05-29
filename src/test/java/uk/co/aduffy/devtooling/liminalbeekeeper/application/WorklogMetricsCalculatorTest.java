package uk.co.aduffy.devtooling.liminalbeekeeper.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;

import net.atlassian.jira.api.model.Sprint;
import net.atlassian.jira.api.model.worklog.Worklog;
import uk.co.aduffy.devtooling.liminalbeekeeper.domain.WorklogMetrics;
import uk.co.aduffy.devtooling.liminalbeekeeper.service.WorklogMetricsCalculator;

class WorklogMetricsCalculatorTest {

	@Test
	void sevenHoursEqualsOneWorkingDay() {
		assertEquals(1.0, WorklogMetricsCalculator.secondsToDays(7 * 3600L, 7), 0.001);
	}

	@Test
	void sumsTotalAndSprintScopedSeconds() throws Exception {
		Sprint sprint = new Sprint();
		sprint.setStartDate(parse("2024-01-10"));
		sprint.setEndDate(parse("2024-01-12"));

		Worklog inSprint = worklog("2024-01-11", 3600L);
		Worklog outOfSprint = worklog("2024-01-20", 1800L);

		WorklogMetrics metrics = WorklogMetricsCalculator.compute(List.of(inSprint, outOfSprint), sprint);
		assertEquals(5400L, metrics.getTotalSeconds());
		assertEquals(3600L, metrics.getSprintSeconds());
	}

	@Test
	void varianceIsEstimateMinusSprintDays() {
		Double variance = WorklogMetricsCalculator.varianceDays(3.0, 7 * 3600L, 7);
		assertEquals(2.0, variance, 0.001);
	}

	@Test
	void varianceNullWhenNoStoryPoints() {
		assertNull(WorklogMetricsCalculator.varianceDays(null, 3600L, 7));
	}

	private static Worklog worklog(String started, long seconds) throws Exception {
		Worklog w = new Worklog();
		w.setStarted(parse(started));
		w.setTimeSpentSeconds(seconds);
		return w;
	}

	private static Date parse(String yyyyMmDd) throws Exception {
		return new SimpleDateFormat("yyyy-MM-dd").parse(yyyyMmDd);
	}
}
