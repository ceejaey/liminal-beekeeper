package uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import net.atlassian.jira.api.model.Issue;
import net.atlassian.jira.api.model.IssueDetails;
import net.atlassian.jira.api.model.IssueStatus;
import net.atlassian.jira.api.model.Sprint;
import net.atlassian.jira.api.model.User;
import java.util.List;

import uk.co.aduffy.devtooling.liminalbeekeeper.application.IssueWorklogMetricsCache;
import uk.co.aduffy.devtooling.liminalbeekeeper.application.config.ApplicationProperties;
import uk.co.aduffy.devtooling.liminalbeekeeper.domain.IssueStatusHistory;
import uk.co.aduffy.devtooling.liminalbeekeeper.domain.ScheduledItem;
import uk.co.aduffy.devtooling.liminalbeekeeper.domain.WorklogMetrics;
import uk.co.aduffy.devtooling.liminalbeekeeper.service.SearchResultManager;
import uk.co.aduffy.devtooling.liminalbeekeeper.service.WorklogMetricsCalculator;
import uk.co.aduffy.devtooling.liminalbeekeeper.util.WorklogTimeFormat;

public class IssueTableModel extends GenericModel<Issue> {

    private static final long serialVersionUID = 1L;

    static final String COL_CURRENT_STATUS = "Current Status";
    static final String COL_SPRINT_END_STATUS = "Sprint end status";
    static final String COL_TOTAL_LOGGED = "Total logged";
    static final String COL_SPRINT_LOGGED = "Sprint logged";
    static final String COL_VARIANCE = "Variance";

    private final IssueWorklogMetricsCache metricsCache;
    private Sprint sprint;
    private boolean worklogMetricsEnabled;

    public IssueTableModel(ObservableList<Issue> issues, IssueWorklogMetricsCache metricsCache) {
        super(issues);
        this.metricsCache = metricsCache;
    }

    public IssueTableModel() {
        this(FXCollections.emptyObservableList(), new IssueWorklogMetricsCache());
    }

    public IssueWorklogMetricsCache getMetricsCache() {
        return metricsCache;
    }

    public void setWorklogMetricsEnabled(boolean enabled, Sprint sprint) {
        this.sprint = sprint;
        if (this.worklogMetricsEnabled == enabled) {
            if (enabled) {
                metricsCache.setSprint(sprint);
            }
            return;
        }
        this.worklogMetricsEnabled = enabled;
        if (enabled) {
            addWorklogColumns();
            metricsCache.setSprint(sprint);
        } else {
            removeWorklogColumns();
        }
    }

    public void setSprint(Sprint sprint) {
        this.sprint = sprint;
        if (worklogMetricsEnabled) {
            metricsCache.setSprint(sprint);
        }
        fireTableDataChanged();
    }

    public boolean isWorklogMetricsEnabled() {
        return worklogMetricsEnabled;
    }

    public int findRowIndexByKey(String issueKey) {
        if (issueKey == null) {
            return -1;
        }
        for (int i = 0; i < getRowCount(); i++) {
            Issue issue = getItem(i);
            if (issue != null && issueKey.equals(issue.getKey())) {
                return i;
            }
        }
        return -1;
    }

    public void onMetricsUpdated(String issueKey) {
        int row = findRowIndexByKey(issueKey);
        if (row >= 0) {
            fireTableRowsUpdated(row, row);
        }
    }

    @Override
    protected void defineColumns() {
        addColumn("Key", String.class, Issue::getKey);
        addColumn("Summary", String.class, issue -> {
            IssueDetails fields = issue.getFields();
            return fields != null ? fields.getSummary() : null;
        });
        addColumn(COL_CURRENT_STATUS, IssueStatus.class, issue -> {
            IssueDetails fields = issue.getFields();
            return fields != null ? fields.getStatus() : null;
        });
        addColumn(COL_SPRINT_END_STATUS, String.class, this::sprintEndStatusFor);
        addColumn("Assignee", User.class, issue -> {
            IssueDetails fields = issue.getFields();
            return fields != null ? fields.getAssignee() : null;
        });
        addColumn("Story points", String.class, this::storyPointsFor);
    }

    private void addWorklogColumns() {
        if (containsColumn(COL_TOTAL_LOGGED)) {
            return;
        }
        int hoursPerDay = hoursPerDay();
        addColumn(COL_TOTAL_LOGGED, String.class, issue -> totalLoggedFor(issue, hoursPerDay));
        addColumn(COL_SPRINT_LOGGED, String.class, issue -> sprintLoggedFor(issue, hoursPerDay));
        addColumn(COL_VARIANCE, String.class, issue -> varianceFor(issue, hoursPerDay));
    }

    private void removeWorklogColumns() {
        removeColumn(COL_VARIANCE);
        removeColumn(COL_SPRINT_LOGGED);
        removeColumn(COL_TOTAL_LOGGED);
    }

    private String sprintEndStatusFor(Issue issue) {
        if (sprint == null || sprint.getEndDate() == null || sprint.getStartDate() == null) {
            return "—";
        }
        List<ScheduledItem> history = SearchResultManager.getInstance().getHistoryFor(issue);
        String status = IssueStatusHistory.statusAtSprintEnd(history, sprint);
        if (status == null || status.isBlank()) {
            return "—";
        }
        return status;
    }

    private String storyPointsFor(Issue issue) {
        IssueDetails fields = issue != null ? issue.getFields() : null;
        Double points = fields != null ? fields.getStoryPoints() : null;
        if (points == null) {
            return "—";
        }
        return WorklogTimeFormat.formatDays(points);
    }

    private String totalLoggedFor(Issue issue, int hoursPerDay) {
        IssueWorklogMetricsCache.Entry entry = entryFor(issue);
        if (entry == null) {
            return "—";
        }
        return switch (entry.getState()) {
            case LOADING -> "…";
            case FAILED -> "!";
            case LOADED -> {
                WorklogMetrics metrics = entry.getMetrics();
                yield WorklogTimeFormat.formatSeconds(metrics.getTotalSeconds());
            }
            default -> "—";
        };
    }

    private String sprintLoggedFor(Issue issue, int hoursPerDay) {
        if (sprint == null || sprint.getStartDate() == null || sprint.getEndDate() == null) {
            return "—";
        }
        IssueWorklogMetricsCache.Entry entry = entryFor(issue);
        if (entry == null) {
            return "—";
        }
        return switch (entry.getState()) {
            case LOADING -> "…";
            case FAILED -> "!";
            case LOADED -> {
                WorklogMetrics metrics = entry.getMetrics();
                double days = WorklogMetricsCalculator.secondsToDays(metrics.getSprintSeconds(), hoursPerDay);
                yield WorklogTimeFormat.formatDays(days);
            }
            default -> "—";
        };
    }

    private String varianceFor(Issue issue, int hoursPerDay) {
        if (sprint == null || sprint.getStartDate() == null || sprint.getEndDate() == null) {
            return "—";
        }
        IssueDetails fields = issue != null ? issue.getFields() : null;
        Double storyPoints = fields != null ? fields.getStoryPoints() : null;
        if (storyPoints == null) {
            return "—";
        }
        IssueWorklogMetricsCache.Entry entry = entryFor(issue);
        if (entry == null) {
            return "—";
        }
        return switch (entry.getState()) {
            case LOADING -> "…";
            case FAILED -> "!";
            case LOADED -> {
                WorklogMetrics metrics = entry.getMetrics();
                Double variance = WorklogMetricsCalculator.varianceDays(
                        storyPoints, metrics.getSprintSeconds(), hoursPerDay);
                yield variance == null ? "—" : WorklogTimeFormat.formatVarianceDays(variance);
            }
            default -> "—";
        };
    }

    private IssueWorklogMetricsCache.Entry entryFor(Issue issue) {
        if (issue == null || issue.getKey() == null || metricsCache == null) {
            return null;
        }
        return metricsCache.get(issue.getKey());
    }

    private static int hoursPerDay() {
        if (ApplicationProperties.CONFIG != null && ApplicationProperties.CONFIG.getJira() != null) {
            return ApplicationProperties.CONFIG.getJira().getHoursPerDay();
        }
        return 7;
    }
}
