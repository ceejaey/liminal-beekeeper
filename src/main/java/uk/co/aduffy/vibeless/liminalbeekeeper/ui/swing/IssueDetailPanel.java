package uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing;

import java.awt.BorderLayout;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.tree.DefaultMutableTreeNode;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import net.atlassian.jira.api.model.Issue;
import uk.co.aduffy.vibeless.liminalbeekeeper.application.SearchResultManager;
import uk.co.aduffy.vibeless.liminalbeekeeper.domain.ScheduledItem;
import uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing.model.IssueStatusTableModel;
import uk.co.aduffy.vibeless.liminalbeekeeper.util.ObjectLoader;

public class IssueDetailPanel extends JPanel {

    private final JTextArea selectedIssueArea = new JTextArea();
    private final ObservableList<ScheduledItem> items = FXCollections.observableArrayList();

    public IssueDetailPanel() {
        super(new BorderLayout());

        selectedIssueArea.setEditable(false);
        selectedIssueArea.setLineWrap(true);
        selectedIssueArea.setWrapStyleWord(true);

        add(new JScrollPane(selectedIssueArea), BorderLayout.CENTER);
        JTable issueStatusTable = new JTable(new IssueStatusTableModel(items));
        issueStatusTable.setAutoCreateRowSorter(true);
        issueStatusTable.setDefaultRenderer(Date.class, new GenericRenderer(){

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
            
        });
        add(new JScrollPane(issueStatusTable), BorderLayout.SOUTH);

        this.addPropertyChangeListener("selectedIssue", e -> {
            refreshDetails();
        });
    }

    private void refreshDetails() {
        Issue issue = getSelectedIssue();
        if (issue == null) {
            selectedIssueArea.setText("");
            items.clear();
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
