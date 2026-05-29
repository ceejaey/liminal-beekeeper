package uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.SwingWorker;
import javax.swing.tree.DefaultMutableTreeNode;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import net.atlassian.jira.api.model.Issue;
import net.atlassian.jira.api.model.User;
import net.atlassian.jira.api.model.worklog.Worklog;
import uk.co.aduffy.vibeless.liminalbeekeeper.application.SearchResultManager;
import uk.co.aduffy.vibeless.liminalbeekeeper.domain.ScheduledItem;
import uk.co.aduffy.vibeless.liminalbeekeeper.service.atlassian.jira.AtlassianService;
import uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing.model.IssueStatusTableModel;
import uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing.model.WorklogTableModel;
import uk.co.aduffy.vibeless.liminalbeekeeper.util.ObjectLoader;

public class IssueDetailPanel extends JPanel {

    private final JTextArea selectedIssueArea = new JTextArea();
    private final ObservableList<ScheduledItem> items = FXCollections.observableArrayList();
    private final ObservableList<Worklog> worklogs = FXCollections.observableArrayList();
    private final JLabel worklogTotalLabel = new JLabel(" ");
    private final WorklogTableModel worklogModel = new WorklogTableModel(worklogs);
    private SwingWorker<List<Worklog>, Void> worklogWorker;

    public IssueDetailPanel() {
        super(new BorderLayout());
        setPreferredSize(new Dimension(360, 0));

        selectedIssueArea.setEditable(false);
        selectedIssueArea.setLineWrap(true);
        selectedIssueArea.setWrapStyleWord(true);

        JTable issueStatusTable = new JTable(new IssueStatusTableModel(items));
        issueStatusTable.setAutoCreateRowSorter(true);
        GenericRenderer dateRenderer = new GenericRenderer() {
            @Override
            public Object getValue(Object value) {
                Object v = value;
                if (v instanceof DefaultMutableTreeNode) {
                    v = ((DefaultMutableTreeNode) v).getUserObject();
                }
                if (v instanceof Date) {
                    return new SimpleDateFormat("dd/MM/yyyy HH:mm").format((Date) v);
                }
                return v;
            }
        };
        issueStatusTable.setDefaultRenderer(Date.class, dateRenderer);

        JTable worklogTable = new JTable(worklogModel);
        worklogTable.setAutoCreateRowSorter(true);
        worklogTable.setDefaultRenderer(Date.class, dateRenderer);
        worklogTable.setDefaultRenderer(User.class, new GenericRenderer() {
            @Override
            public Object getValue(Object value) {
                if (value instanceof User user) {
                    return user.getDisplayName() != null ? user.getDisplayName() : user.toString();
                }
                return value;
            }
        });

        JPanel worklogPanel = new JPanel(new BorderLayout());
        worklogPanel.add(new JLabel("Worklogs"), BorderLayout.NORTH);
        worklogPanel.add(new JScrollPane(worklogTable), BorderLayout.CENTER);
        worklogPanel.add(worklogTotalLabel, BorderLayout.SOUTH);

        JSplitPane southSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        southSplit.setTopComponent(new JScrollPane(issueStatusTable));
        southSplit.setBottomComponent(worklogPanel);
        southSplit.setResizeWeight(0.4);

        JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        mainSplit.setTopComponent(new JScrollPane(selectedIssueArea));
        mainSplit.setBottomComponent(southSplit);
        mainSplit.setResizeWeight(0.35);
        add(mainSplit, BorderLayout.CENTER);

        this.addPropertyChangeListener("selectedIssue", e -> refreshDetails());
    }

    private void refreshDetails() {
        Issue issue = getSelectedIssue();
        if (issue == null) {
            selectedIssueArea.setText("");
            items.clear();
            worklogs.clear();
            worklogTotalLabel.setText(" ");
            cancelWorklogWorker();
            return;
        }
        try {
            selectedIssueArea.setText(ObjectLoader.toJSON(issue));
            items.clear();
            List<ScheduledItem> history = SearchResultManager.getInstance().getHistoryFor(issue);
            items.addAll(history);
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        if (isVisible()) {
            loadWorklogs(issue.getKey());
        } else {
            cancelWorklogWorker();
            worklogs.clear();
            worklogTotalLabel.setText(" ");
        }
    }

    @Override
    public void setVisible(boolean visible) {
        boolean wasVisible = isVisible();
        super.setVisible(visible);
        if (!visible) {
            cancelWorklogWorker();
            return;
        }
        if (!wasVisible) {
            Issue issue = getSelectedIssue();
            if (issue != null) {
                loadWorklogs(issue.getKey());
            }
        }
    }

    private void loadWorklogs(String issueKey) {
        cancelWorklogWorker();
        worklogs.clear();
        worklogTotalLabel.setText("Loading worklogs…");

        worklogWorker = new SwingWorker<>() {
            @Override
            protected List<Worklog> doInBackground() throws Exception {
                return AtlassianService.getInstance().getWorklogService().getAllWorklogsCached(issueKey);
            }

            @Override
            protected void done() {
                if (isCancelled()) {
                    return;
                }
                try {
                    List<Worklog> loaded = get();
                    worklogs.setAll(loaded);
                    long totalSeconds = loaded.stream()
                            .map(Worklog::getTimeSpentSeconds)
                            .filter(s -> s != null)
                            .mapToLong(Long::longValue)
                            .sum();
                    worklogTotalLabel.setText(
                            loaded.size() + " entries, " + formatSeconds(totalSeconds) + " logged");
                } catch (Exception ex) {
                    worklogTotalLabel.setText("Failed to load worklogs: " + ex.getMessage());
                }
            }
        };
        worklogWorker.execute();
    }

    private void cancelWorklogWorker() {
        if (worklogWorker != null && !worklogWorker.isDone()) {
            worklogWorker.cancel(true);
        }
    }

    private static String formatSeconds(long seconds) {
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        if (hours > 0) {
            return hours + "h " + minutes + "m";
        }
        return minutes + "m";
    }

    private Issue selectedIssue;

    public Issue getSelectedIssue() {
        return selectedIssue;
    }

    public void setSelectedIssue(Issue issue) {
        Issue old = this.selectedIssue;
        this.selectedIssue = issue;
        this.firePropertyChange("selectedIssue", old, issue);
    }
}
