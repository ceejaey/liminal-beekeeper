package uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.Test;

import net.atlassian.jira.api.model.Issue;
import net.atlassian.jira.api.model.IssueDetails;
import net.atlassian.jira.api.model.User;
import net.atlassian.jira.api.model.worklog.Worklog;

class ContributorAggregatorTest {

	@Test
	void aggregate_mergesRolesAndSumsWorklogs() {
		User assignee = user("a1", "Alice");
		User reporter = user("r1", "Bob");
		User logger = user("a1", "Alice");

		IssueDetails fields = new IssueDetails();
		fields.setAssignee(assignee);
		fields.setReporter(reporter);
		Issue issue = new Issue();
		issue.setFields(fields);

		Worklog w1 = new Worklog();
		w1.setAuthor(logger);
		w1.setTimeSpentSeconds(3600L);
		Worklog w2 = new Worklog();
		w2.setAuthor(logger);
		w2.setTimeSpentSeconds(1800L);

		List<ContributorSummary> rows = ContributorAggregator.aggregate(issue, List.of(w1, w2));

		assertEquals(2, rows.size());
		ContributorSummary alice = rows.get(0);
		assertEquals("Alice", alice.getDisplayName());
		assertTrue(alice.getRolesLabel().contains("Assignee"));
		assertTrue(alice.getRolesLabel().contains("Worklogger"));
		assertEquals(5400L, alice.getTotalSeconds());
		assertEquals(2, alice.getEntryCount());

		ContributorSummary bob = rows.get(1);
		assertEquals("Bob", bob.getDisplayName());
		assertEquals("Reporter", bob.getRolesLabel());
		assertEquals(0L, bob.getTotalSeconds());
	}

	private static User user(String accountId, String displayName) {
		User user = new User();
		user.setAccountId(accountId);
		user.setDisplayName(displayName);
		return user;
	}
}
