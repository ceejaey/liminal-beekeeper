package uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.model;

import java.util.List;
import java.util.Date;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import uk.co.aduffy.devtooling.liminalbeekeeper.domain.ScheduledItem;

public class IssueStatusTableModel extends GenericModel<ScheduledItem> {

    private static final long serialVersionUID = 1L;

    public IssueStatusTableModel() {
        super(FXCollections.emptyObservableList());
    }

    public IssueStatusTableModel(ObservableList<ScheduledItem> issues) {
        super(issues);       
    }

    @Override
    protected void defineColumns() {
        this.addColumn("Status", String.class, issue -> issue.getTitle());
        this.addColumn("Start", Date.class, issue -> issue.getRange().getLower());
        this.addColumn("End", Date.class, issue -> issue.getRange().getUpper());
        // this.addColumn("Assignee", Object.class, issue -> issue.getFields().getAssignee());
    }

    @Override
    public String getColumnName(int column) {
        return switch (column) {
            case 0 -> "Status";
            case 1 -> "Start";
            case 2 -> "End";
            default -> super.getColumnName(column);
        };
    }

}
