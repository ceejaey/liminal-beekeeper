package uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import net.atlassian.jira.api.model.Issue;
import net.atlassian.jira.api.model.IssueStatus;
import uk.co.aduffy.vibeless.liminalbeekeeper.application.SearchResultManager;
import uk.co.aduffy.vibeless.liminalbeekeeper.domain.ScheduledItem;
import uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing.model.IssueStatusTableModel;
import uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing.model.IssueTableModel;
import uk.co.aduffy.vibeless.liminalbeekeeper.util.ObjectLoader;

public class ApplicationView extends JComponent {

    private final IssueTableModel issueModel = new IssueTableModel(SearchResultManager.getInstance().getIssues());
    private GanttRenderer ganttRenderer;
    private JTable resultsTable;
    private boolean syncingSelection;

    private Issue selectedIssue;
    ObservableList<ScheduledItem> items = FXCollections.observableArrayList();

    private void selectIssue(Issue issue) {
        Issue old = this.selectedIssue;
        this.selectedIssue = issue;
        this.firePropertyChange("selectedIssue", old, issue);
    }

    public ApplicationView() {
        super();
        this.setLayout(new BorderLayout());

        this.add(this.createControlBar(), BorderLayout.NORTH);
        this.add(this.createResultArea(), BorderLayout.CENTER);
        this.add(this.createDetailsPanel(), BorderLayout.EAST);
    }

    private JComponent createDetailsPanel() {

        JTextArea selectedIssueArea = new JTextArea();
        this.addPropertyChangeListener("selectedIssue", e -> {
            if (e.getNewValue() == null) {
                selectedIssueArea.setText("");
                items.clear();
            } else {
                try {
                    String json = ObjectLoader.toJSON(e.getNewValue());
                    selectedIssueArea.setText(json);

                    items.clear();
                    Issue issue = (Issue) e.getNewValue();
                    List<ScheduledItem> history = SearchResultManager.getInstance().getHistoryFor(e.getNewValue());
                    items.addAll(history);

                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
        selectedIssueArea.setEditable(false);
        selectedIssueArea.setLineWrap(true);
        selectedIssueArea.setWrapStyleWord(true);

        JPanel panel = new JPanel(new BorderLayout());

        panel.add(new JScrollPane(selectedIssueArea), BorderLayout.CENTER);
        panel.add(new JScrollPane(new JTable(new IssueStatusTableModel(items))), BorderLayout.SOUTH);

        return panel;
    }

    private JComponent createControlBar() {
        return new IssueSearchToolbar();
    }

    private JComponent createResultArea() {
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
                if (o instanceof IssueStatus) {
                    IssueStatus iss = (IssueStatus) o;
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
        return resultPanel;
    }

}
