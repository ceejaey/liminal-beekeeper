package uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.component.issue;

import java.awt.BorderLayout;
import java.awt.Dimension;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;

import javafx.collections.ListChangeListener;
import net.atlassian.jira.api.model.Issue;
import net.atlassian.jira.api.model.IssueStatus;
import net.atlassian.jira.api.model.Sprint;
import uk.co.aduffy.devtooling.liminalbeekeeper.application.IssueWorklogMetricsCache;
import uk.co.aduffy.devtooling.liminalbeekeeper.service.SearchResultManager;
import uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.component.GenericRenderer;
import uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.component.gantt.GanttRenderer;
import uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.component.gantt.GanttToolbar;
import uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.model.IssueTableModel;

public class IssueResultsPanel extends JPanel {

    private final IssueWorklogMetricsCache metricsCache = new IssueWorklogMetricsCache();
    private final IssueTableModel issueModel = new IssueTableModel(
            SearchResultManager.getInstance().getIssues(), metricsCache);
    private final GanttRenderer ganttRenderer;
    private final GanttToolbar ganttToolbar;
    private final JTable resultsTable;
    private boolean syncingSelection;

    private boolean sprintSearchMode;
    private boolean worklogMetricsEnabled;
    private Sprint sprint;

    private Issue selectedIssue;

    public IssueResultsPanel() {
        super(new BorderLayout());

        metricsCache.setListener(issueModel::onMetricsUpdated);

        resultsTable = new JTable(issueModel);
        ganttRenderer = new GanttRenderer(SearchResultManager.getInstance().getDatedItems());
        ganttToolbar = new GanttToolbar(ganttRenderer);
        ganttRenderer.setIssueSelectionListener(issue -> {
            if (syncingSelection) {
                return;
            }
            syncingSelection = true;
            try {
                if (issue == null) {
                    resultsTable.clearSelection();
                } else {
                    int row = issueModel.findRow(issue);
                    if (row >= 0) {
                        resultsTable.getSelectionModel().setSelectionInterval(row, row);
                        resultsTable.scrollRectToVisible(resultsTable.getCellRect(row, 0, true));
                    }
                }
                selectIssue(issue);
            } finally {
                syncingSelection = false;
            }
        });

        JSplitPane resultPanel = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        resultsTable.setPreferredScrollableViewportSize(new Dimension(500, 250));
        resultsTable.setDefaultRenderer(IssueStatus.class, new GenericRenderer() {
            @Override
            public Object getValue(Object value) {
                Object o = value;
                if (o instanceof IssueStatus iss) {
                    o = iss.getName();
                }
                return o;
            }
        });
        resultsTable.setDefaultRenderer(String.class, new GenericRenderer() {
            @Override
            public Object getValue(Object value) {
                return value;
            }
        });
        resultsTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultsTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || syncingSelection) {
                return;
            }
            syncingSelection = true;
            try {
                if (resultsTable.getSelectedRow() == -1) {
                    ganttRenderer.setSelectedIssue(null);
                    selectIssue(null);
                } else {
                    Issue issue = issueModel.getElementAt(resultsTable.getSelectedRow());
                    ganttRenderer.setSelectedIssue(issue);
                    selectIssue(issue);
                }
            } finally {
                syncingSelection = false;
            }
        });

        JPanel ganttStack = new JPanel(new BorderLayout());
        ganttStack.add(ganttToolbar, BorderLayout.NORTH);
        ganttStack.add(ganttRenderer, BorderLayout.CENTER);

        resultPanel.setTopComponent(new JScrollPane(resultsTable));
        resultPanel.setBottomComponent(ganttStack);
        add(resultPanel, BorderLayout.CENTER);

        SearchResultManager.getInstance().getIssues().addListener(issuesListListener());
    }

    private ListChangeListener<Issue> issuesListListener() {
        return c -> {
            while (c.next()) {
                if (c.wasReplaced() || c.wasAdded() || c.wasRemoved()) {
                    onIssuesChanged();
                    break;
                }
            }
        };
    }

    private void onIssuesChanged() {
        reloadWorklogMetrics();
    }

    public void setSprintContext(boolean sprintSearchMode, Sprint sprint, boolean worklogMetricsEnabled) {
        boolean metricsWasEnabled = this.worklogMetricsEnabled;
        this.sprintSearchMode = sprintSearchMode;
        this.sprint = sprint;
        this.worklogMetricsEnabled = worklogMetricsEnabled;

        ganttToolbar.setSprintContext(sprint);

        boolean enableMetrics = sprintSearchMode && worklogMetricsEnabled;
        issueModel.setSprint(sprint);
        issueModel.setWorklogMetricsEnabled(enableMetrics, sprint);

        if (!enableMetrics) {
            metricsCache.cancel();
            metricsCache.clear();
        } else if (!metricsWasEnabled) {
            reloadWorklogMetrics();
        } else {
            metricsCache.setSprint(sprint);
        }
    }

    private void reloadWorklogMetrics() {
        if (worklogMetricsEnabled && sprintSearchMode) {
            metricsCache.load(SearchResultManager.getInstance().getIssues(), sprint);
        }
    }

    public Issue getSelectedIssue() {
        return selectedIssue;
    }

    private void selectIssue(Issue issue) {
        Issue old = this.selectedIssue;
        this.selectedIssue = issue;
        firePropertyChange("selectedIssue", old, issue);
    }
}
