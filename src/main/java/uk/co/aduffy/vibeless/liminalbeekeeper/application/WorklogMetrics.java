package uk.co.aduffy.vibeless.liminalbeekeeper.application;

import java.util.List;

import net.atlassian.jira.api.model.worklog.Worklog;

/**
 * Aggregated worklog time for one issue.
 */
public class WorklogMetrics {

	private final long totalSeconds;
	private final long sprintSeconds;
	private final List<Worklog> worklogs;

	public WorklogMetrics(long totalSeconds, long sprintSeconds, List<Worklog> worklogs) {
		this.totalSeconds = totalSeconds;
		this.sprintSeconds = sprintSeconds;
		this.worklogs = worklogs;
	}

	public long getTotalSeconds() {
		return totalSeconds;
	}

	public long getSprintSeconds() {
		return sprintSeconds;
	}

	public List<Worklog> getWorklogs() {
		return worklogs;
	}
}
