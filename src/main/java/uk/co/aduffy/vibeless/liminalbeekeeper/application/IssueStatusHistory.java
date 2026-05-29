package uk.co.aduffy.vibeless.liminalbeekeeper.application;

import java.util.Date;
import java.util.List;

import net.atlassian.jira.api.model.Sprint;
import uk.co.aduffy.vibeless.liminalbeekeeper.domain.Range;
import uk.co.aduffy.vibeless.liminalbeekeeper.domain.ScheduledItem;
import uk.co.aduffy.vibeless.liminalbeekeeper.util.DateRangeUtil;

/**
 * Resolves issue status names from changelog-derived status intervals.
 */
public final class IssueStatusHistory {

	private IssueStatusHistory() {
	}

	/**
	 * Returns the status title active at {@code instant}, or null if none applies.
	 */
	public static String statusAt(List<ScheduledItem> history, Date instant) {
		if (history == null || instant == null) {
			return null;
		}
		for (ScheduledItem item : history) {
			Range<Date> range = item.getRange();
			if (range == null || range.getLower() == null || range.getUpper() == null) {
				continue;
			}
			if (!instant.before(range.getLower()) && !instant.after(range.getUpper())) {
				return item.getTitle();
			}
		}
		return null;
	}

	/**
	 * Status at the end of the sprint calendar day, or null if sprint dates are incomplete.
	 */
	public static String statusAtSprintEnd(List<ScheduledItem> history, Sprint sprint) {
		if (sprint == null || sprint.getStartDate() == null || sprint.getEndDate() == null) {
			return null;
		}
		Range<Date> sprintDays = DateRangeUtil.toDayRange(sprint.getStartDate(), sprint.getEndDate());
		if (sprintDays == null || sprintDays.getUpper() == null) {
			return null;
		}
		return statusAt(history, sprintDays.getUpper());
	}
}
