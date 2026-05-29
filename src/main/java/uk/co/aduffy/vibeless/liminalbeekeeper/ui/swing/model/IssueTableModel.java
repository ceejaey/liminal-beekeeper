package uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing.model;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import net.atlassian.jira.api.model.Issue;
import net.atlassian.jira.api.model.IssueStatus;
import net.atlassian.jira.api.model.User;

public class IssueTableModel extends GenericModel<Issue> {

    private static final long serialVersionUID = 1L;

    public IssueTableModel() {
        super(FXCollections.emptyObservableList());
    }

    public IssueTableModel(ObservableList<Issue> issues) {
        super(issues);
        
    }

    @Override
    protected void defineColumns() {
        this.addColumn("Key", String.class, issue -> issue.getKey());
        this.addColumn("Summary", String.class, issue -> issue.getFields().getSummary());
        this.addColumn("Status", IssueStatus.class, issue -> issue.getFields().getStatus());
        this.addColumn("Assignee", User.class, issue -> issue.getFields().getAssignee());
    }

    @Override
    public String getColumnName(int column) {
        return switch (column) {
            case 0 -> "Key";
            case 1 -> "Summary";
            case 2 -> "Status";
            case 3 -> "Assignee";
            default -> super.getColumnName(column);
        };
    }

}
