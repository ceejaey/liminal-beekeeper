package uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.model;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.stream.Collectors;

import net.atlassian.jira.api.model.User;

/**
 * Aggregated involvement for one person on an issue (roles + worklog totals).
 */
public class ContributorSummary {

	private final User user;
	private final Set<String> roles = new LinkedHashSet<>();
	private long totalSeconds;
	private int entryCount;

	public ContributorSummary(User user) {
		this.user = user;
	}

	public User getUser() {
		return user;
	}

	public Set<String> getRoles() {
		return roles;
	}

	public void addRole(String role) {
		if (role != null && !role.isBlank()) {
			roles.add(role);
		}
	}

	public long getTotalSeconds() {
		return totalSeconds;
	}

	public int getEntryCount() {
		return entryCount;
	}

	public void addWorklogEntry(Long timeSpentSeconds) {
		entryCount++;
		if (timeSpentSeconds != null) {
			totalSeconds += timeSpentSeconds;
		}
	}

	public String getDisplayName() {
		if (user == null) {
			return "(unknown)";
		}
		if (user.getDisplayName() != null && !user.getDisplayName().isBlank()) {
			return user.getDisplayName();
		}
		if (user.getAccountId() != null) {
			return user.getAccountId();
		}
		return user.toString();
	}

	public String getRolesLabel() {
		return roles.stream().collect(Collectors.joining(", "));
	}
}
