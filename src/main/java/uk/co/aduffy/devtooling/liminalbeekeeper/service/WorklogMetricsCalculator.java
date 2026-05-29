package uk.co.aduffy.devtooling.liminalbeekeeper.service;

import java.util.Date;
import java.util.List;

import net.atlassian.jira.api.model.Sprint;
import net.atlassian.jira.api.model.worklog.Worklog;
import uk.co.aduffy.devtooling.liminalbeekeeper.domain.Range;
import uk.co.aduffy.devtooling.liminalbeekeeper.domain.WorklogMetrics;
import uk.co.aduffy.devtooling.liminalbeekeeper.util.DateRangeUtil;

/**
 * Sums worklog time and converts seconds to working days.
 */
public final class WorklogMetricsCalculator {

	private WorklogMetricsCalculator() {
	}

	public static WorklogMetrics compute(List<Worklog> worklogs, Sprint sprint) {
		long total = 0;
		long sprintTotal = 0;
		Range<Date> sprintRange = sprintDayRange(sprint);
		if (worklogs != null) {
			for (Worklog worklog : worklogs) {
				Long seconds = worklog.getTimeSpentSeconds();
				if (seconds == null) {
					continue;
				}
				total += seconds;
				if (sprintRange != null && isWithinRange(worklog.getStarted(), sprintRange)) {
					sprintTotal += seconds;
				}
			}
		}
		return new WorklogMetrics(total, sprintTotal, worklogs);
	}

	public static WorklogMetrics recomputeSprintSlice(List<Worklog> worklogs, Sprint sprint) {
		long total = 0;
		long sprintTotal = 0;
		Range<Date> sprintRange = sprintDayRange(sprint);
		if (worklogs != null) {
			for (Worklog worklog : worklogs) {
				Long seconds = worklog.getTimeSpentSeconds();
				if (seconds == null) {
					continue;
				}
				total += seconds;
				if (sprintRange != null && isWithinRange(worklog.getStarted(), sprintRange)) {
					sprintTotal += seconds;
				}
			}
		}
		return new WorklogMetrics(total, sprintTotal, worklogs);
	}

	public static double secondsToDays(long seconds, int hoursPerDay) {
		if (hoursPerDay <= 0) {
			throw new IllegalArgumentException("hoursPerDay must be positive");
		}
		return seconds / (hoursPerDay * 3600.0);
	}

	public static Double varianceDays(Double storyPoints, long sprintSeconds, int hoursPerDay) {
		if (storyPoints == null) {
			return null;
		}
		return storyPoints - secondsToDays(sprintSeconds, hoursPerDay);
	}

	static Range<Date> sprintDayRange(Sprint sprint) {
		if (sprint == null || sprint.getStartDate() == null || sprint.getEndDate() == null) {
			return null;
		}
		return DateRangeUtil.toDayRange(sprint.getStartDate(), sprint.getEndDate());
	}

	static boolean isWithinRange(Date started, Range<Date> range) {
		if (started == null || range == null || range.getLower() == null || range.getUpper() == null) {
			return false;
		}
		return !started.before(range.getLower()) && !started.after(range.getUpper());
	}
}
