package uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing;

import java.awt.BorderLayout;
import java.awt.Dimension;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;

import net.atlassian.jira.api.model.Issue;
import net.atlassian.jira.api.model.IssueStatus;
import uk.co.aduffy.vibeless.liminalbeekeeper.application.SearchResultManager;
import uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing.model.IssueTableModel;

public class IssueResultsPanel extends JPanel {

    private final IssueTableModel issueModel = new IssueTableModel(SearchResultManager.getInstance().getIssues());
    private final GanttRenderer ganttRenderer;
    private final JTable resultsTable;
    private boolean syncingSelection;

    private Issue selectedIssue;

    public IssueResultsPanel() {
        super(new BorderLayout());

        resultsTable = new JTable(issueModel);
        ganttRenderer = new GanttRenderer(SearchResultManager.getInstance().getDatedItems());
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

        resultPanel.setTopComponent(new JScrollPane(resultsTable));
        resultPanel.setBottomComponent(ganttRenderer);
        add(resultPanel, BorderLayout.CENTER);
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
