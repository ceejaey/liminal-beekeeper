package uk.co.aduffy.devtooling.liminalbeekeeper.application;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;

import net.atlassian.jira.api.model.Issue;
import net.atlassian.jira.api.model.Sprint;
import net.atlassian.jira.api.model.worklog.Worklog;
import uk.co.aduffy.devtooling.liminalbeekeeper.domain.WorklogMetrics;
import uk.co.aduffy.devtooling.liminalbeekeeper.service.WorklogMetricsCalculator;
import uk.co.aduffy.devtooling.liminalbeekeeper.service.atlassian.jira.AtlassianService;

/**
 * Lazy-loaded per-issue worklog metrics for the results table.
 */
public class IssueWorklogMetricsCache {

	public enum LoadState {
		ABSENT,
		LOADING,
		LOADED,
		FAILED
	}

	public static final class Entry {
		private final LoadState state;
		private final WorklogMetrics metrics;
		private final String errorMessage;

		private Entry(LoadState state, WorklogMetrics metrics, String errorMessage) {
			this.state = state;
			this.metrics = metrics;
			this.errorMessage = errorMessage;
		}

		public static Entry loading() {
			return new Entry(LoadState.LOADING, null, null);
		}

		public static Entry loaded(WorklogMetrics metrics) {
			return new Entry(LoadState.LOADED, metrics, null);
		}

		public static Entry failed(String message) {
			return new Entry(LoadState.FAILED, null, message);
		}

		public LoadState getState() {
			return state;
		}

		public WorklogMetrics getMetrics() {
			return metrics;
		}

		public String getErrorMessage() {
			return errorMessage;
		}
	}

	public interface Listener {
		void onMetricsUpdated(String issueKey);
	}

	private final Map<String, Entry> entries = new ConcurrentHashMap<>();
	private final Map<String, List<Worklog>> worklogsByKey = new ConcurrentHashMap<>();

	private Sprint sprint;
	private Listener listener;
	private SwingWorker<Void, String> worker;
	private int loadGeneration;

	public void setListener(Listener listener) {
		this.listener = listener;
	}

	public void setSprint(Sprint sprint) {
		this.sprint = sprint;
		recomputeSprintMetrics();
	}

	public Entry get(String issueKey) {
		return entries.get(issueKey);
	}

	public void clear() {
		cancel();
		entries.clear();
		worklogsByKey.clear();
	}

	public void cancel() {
		if (worker != null && !worker.isDone()) {
			worker.cancel(true);
		}
		worker = null;
	}

	public void load(List<Issue> issues, Sprint sprint) {
		cancel();
		entries.clear();
		worklogsByKey.clear();
		this.sprint = sprint;
		if (issues == null || issues.isEmpty()) {
			return;
		}
		final int generation = ++loadGeneration;
		for (Issue issue : issues) {
			if (issue != null && issue.getKey() != null) {
				entries.put(issue.getKey(), Entry.loading());
			}
		}
		notifyAllIssues(issues);

		worker = new SwingWorker<>() {
			@Override
			protected Void doInBackground() {
				for (Issue issue : issues) {
					if (isCancelled() || generation != loadGeneration) {
						return null;
					}
					String key = issue.getKey();
					if (key == null) {
						continue;
					}
					try {
						List<Worklog> worklogs = AtlassianService.getInstance()
								.getWorklogService()
								.getAllWorklogsCached(key);
						if (isCancelled() || generation != loadGeneration) {
							return null;
						}
						worklogsByKey.put(key, worklogs);
						WorklogMetrics metrics = WorklogMetricsCalculator.compute(worklogs, sprint);
						entries.put(key, Entry.loaded(metrics));
						publish(key);
					} catch (Exception ex) {
						if (isCancelled() || generation != loadGeneration) {
							return null;
						}
						entries.put(key, Entry.failed(ex.getMessage()));
						publish(key);
					}
				}
				return null;
			}

			@Override
			protected void process(List<String> chunks) {
				for (String key : chunks) {
					notifyIssue(key);
				}
			}
		};
		worker.execute();
	}

	private void recomputeSprintMetrics() {
		for (Map.Entry<String, List<Worklog>> e : worklogsByKey.entrySet()) {
			WorklogMetrics metrics = WorklogMetricsCalculator.recomputeSprintSlice(e.getValue(), sprint);
			Entry existing = entries.get(e.getKey());
			if (existing != null && existing.getState() == LoadState.LOADED) {
				entries.put(e.getKey(), Entry.loaded(metrics));
				notifyIssue(e.getKey());
			}
		}
	}

	private void notifyAllIssues(List<Issue> issues) {
		if (listener == null) {
			return;
		}
		SwingUtilities.invokeLater(() -> {
			for (Issue issue : issues) {
				if (issue != null && issue.getKey() != null) {
					listener.onMetricsUpdated(issue.getKey());
				}
			}
		});
	}

	private void notifyIssue(String issueKey) {
		if (listener == null) {
			return;
		}
		SwingUtilities.invokeLater(() -> listener.onMetricsUpdated(issueKey));
	}
}
