package uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing;

import java.awt.BorderLayout;

import javax.swing.JComponent;

import net.atlassian.jira.api.model.Issue;

public class ApplicationView extends JComponent {

    public ApplicationView() {
        super();
        setLayout(new BorderLayout());

        IssueResultsPanel resultsPanel = new IssueResultsPanel();
        IssueDetailPanel detailPanel = new IssueDetailPanel();
        IssueSearchToolbar searchToolbar = new IssueSearchToolbar();

        searchToolbar.setSprintContextListener(resultsPanel::setSprintContext);

        add(searchToolbar, BorderLayout.NORTH);
        add(resultsPanel, BorderLayout.CENTER);
        add(detailPanel, BorderLayout.EAST);

        resultsPanel.addPropertyChangeListener("selectedIssue",
                e -> detailPanel.setSelectedIssue((Issue) e.getNewValue()));
    }
}
