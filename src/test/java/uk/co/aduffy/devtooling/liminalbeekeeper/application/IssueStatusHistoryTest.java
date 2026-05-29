package uk.co.aduffy.devtooling.liminalbeekeeper.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import org.junit.jupiter.api.Test;

import net.atlassian.jira.api.model.Sprint;
import uk.co.aduffy.devtooling.liminalbeekeeper.domain.IssueStatusHistory;
import uk.co.aduffy.devtooling.liminalbeekeeper.domain.Range;
import uk.co.aduffy.devtooling.liminalbeekeeper.domain.ScheduledItem;
import uk.co.aduffy.devtooling.liminalbeekeeper.util.DateRangeUtil;

class IssueStatusHistoryTest {

	@Test
	void statusAtReturnsIntervalContainingInstant() throws Exception {
		Date jan1 = parse("2024-01-01");
		Date jan5 = parse("2024-01-05");
		Date jan10 = parse("2024-01-10");
		List<ScheduledItem> history = List.of(
				new ScheduledItem("To Do", new Range<>(jan1, jan5)),
				new ScheduledItem("In Progress", new Range<>(jan5, jan10)),
				new ScheduledItem("Done", new Range<>(jan10, parse("2024-02-01"))));

		assertEquals("To Do", IssueStatusHistory.statusAt(history, parse("2024-01-03")));
		assertEquals("In Progress", IssueStatusHistory.statusAt(history, parse("2024-01-07")));
		assertEquals("Done", IssueStatusHistory.statusAt(history, parse("2024-01-15")));
	}

	@Test
	void statusAtSprintEndUsesEndOfSprintDay() throws Exception {
		Sprint sprint = new Sprint();
		sprint.setStartDate(parse("2024-01-01"));
		sprint.setEndDate(parse("2024-01-07"));

		Date jan1 = parse("2024-01-01");
		Date jan8 = parse("2024-01-08");
		List<ScheduledItem> history = List.of(
				new ScheduledItem("To Do", new Range<>(jan1, jan8)),
				new ScheduledItem("Done", new Range<>(jan8, parse("2024-02-01"))));

		Date sprintEnd = DateRangeUtil.toDayRange(sprint.getStartDate(), sprint.getEndDate()).getUpper();
		assertEquals("To Do", IssueStatusHistory.statusAt(history, sprintEnd));
		assertEquals("To Do", IssueStatusHistory.statusAtSprintEnd(history, sprint));
	}

	@Test
	void statusAtSprintEndNullWhenSprintIncomplete() {
		assertNull(IssueStatusHistory.statusAtSprintEnd(List.of(), new Sprint()));
	}

	private static Date parse(String yyyyMmDd) throws Exception {
		return new SimpleDateFormat("yyyy-MM-dd").parse(yyyyMmDd);
	}
}
