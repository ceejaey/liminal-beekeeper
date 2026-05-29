package uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.model;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.atlassian.jira.api.model.Issue;
import net.atlassian.jira.api.model.IssueDetails;
import net.atlassian.jira.api.model.User;
import net.atlassian.jira.api.model.worklog.Worklog;

/**
 * Builds per-person contributor rows from issue metadata and worklogs.
 */
public final class ContributorAggregator {

	private ContributorAggregator() {
	}

	public static List<ContributorSummary> aggregate(Issue issue, List<Worklog> worklogs) {
		Map<String, ContributorSummary> byKey = new LinkedHashMap<>();

		if (issue != null && issue.getFields() != null) {
			IssueDetails fields = issue.getFields();
			ensureRole(byKey, fields.getAssignee(), "Assignee");
			ensureRole(byKey, fields.getReporter(), "Reporter");
			ensureRole(byKey, fields.getCreator(), "Creator");
		}

		if (worklogs != null) {
			for (Worklog worklog : worklogs) {
				ContributorSummary summary = ensure(byKey, worklog.getAuthor());
				summary.addRole("Worklogger");
				summary.addWorklogEntry(worklog.getTimeSpentSeconds());
			}
		}

		List<ContributorSummary> result = new ArrayList<>(byKey.values());
		result.sort(Comparator
				.comparingLong(ContributorSummary::getTotalSeconds).reversed()
				.thenComparing(ContributorSummary::getDisplayName, String.CASE_INSENSITIVE_ORDER));
		return result;
	}

	private static void ensureRole(Map<String, ContributorSummary> byKey, User user, String role) {
		if (user == null) {
			return;
		}
		ensure(byKey, user).addRole(role);
	}

	private static ContributorSummary ensure(Map<String, ContributorSummary> byKey, User user) {
		String key = userKey(user);
		return byKey.computeIfAbsent(key, k -> new ContributorSummary(user));
	}

	static String userKey(User user) {
		if (user == null) {
			return "";
		}
		if (user.getAccountId() != null && !user.getAccountId().isBlank()) {
			return "account:" + user.getAccountId();
		}
		if (user.getDisplayName() != null && !user.getDisplayName().isBlank()) {
			return "name:" + user.getDisplayName();
		}
		if (user.getSelf() != null && !user.getSelf().isBlank()) {
			return "self:" + user.getSelf();
		}
		return "user:" + System.identityHashCode(user);
	}
}
