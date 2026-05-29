package uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing;

import java.awt.BorderLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JToggleButton;
import javax.swing.SwingUtilities;

import net.atlassian.jira.api.model.Issue;
import uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.component.issue.IssueDetailPanel;
import uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.component.issue.IssueResultsPanel;
import uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.component.issue.IssueSearchToolbar;
import uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.icons.FontAwesomeIcon;

public class ApplicationView extends JComponent {

    private static final int DETAIL_TOGGLE_ICON_SIZE = 14;
    private static final int DEFAULT_DETAIL_WIDTH = 360;
    private static final int MIN_DETAIL_WIDTH = 120;

    private final JSplitPane mainSplit;
    private final IssueDetailPanel detailPanel;
    private int savedDetailWidth = DEFAULT_DETAIL_WIDTH;

    public ApplicationView() {
        super();
        setLayout(new BorderLayout());

        IssueResultsPanel resultsPanel = new IssueResultsPanel();
        detailPanel = new IssueDetailPanel();
        IssueSearchToolbar searchToolbar = new IssueSearchToolbar();

        searchToolbar.setSprintContextListener(resultsPanel::setSprintContext);

        mainSplit = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, resultsPanel, detailPanel);
        mainSplit.setResizeWeight(0.75);
        mainSplit.setContinuousLayout(true);
        detailPanel.setMinimumSize(new java.awt.Dimension(MIN_DETAIL_WIDTH, 0));

        JToggleButton detailToggle = new JToggleButton();
        detailToggle.setSelected(false);
        detailToggle.setFocusPainted(false);
        detailToggle.setMargin(new Insets(2, 4, 2, 4));
        detailToggle.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
        updateDetailToggle(detailToggle);
        detailToggle.addChangeListener(e -> {
            updateDetailToggle(detailToggle);
            if (detailToggle.isSelected()) {
                showDetailDrawer();
            } else {
                hideDetailDrawer();
            }
        });

        JPanel topBar = new JPanel(new BorderLayout());
        topBar.add(searchToolbar, BorderLayout.CENTER);
        topBar.add(detailToggle, BorderLayout.EAST);

        add(topBar, BorderLayout.NORTH);
        add(mainSplit, BorderLayout.CENTER);

        detailPanel.setVisible(false);
        mainSplit.setDividerLocation(1.0);

        SwingUtilities.invokeLater(this::hideDetailDrawer);

        resultsPanel.addPropertyChangeListener("selectedIssue",
                e -> detailPanel.setSelectedIssue((Issue) e.getNewValue()));
    }

    private void showDetailDrawer() {
        detailPanel.setVisible(true);
        int splitWidth = mainSplit.getWidth();
        if (splitWidth <= 0) {
            // Fallback for initial layout before the split pane has a size:
            // give most space to the results panel and a smaller slice to details.
            mainSplit.setDividerLocation(0.75);
        } else {
            int maxDetailWidth = splitWidth / 2;
            int detailWidth = Math.max(MIN_DETAIL_WIDTH, Math.min(savedDetailWidth, maxDetailWidth));
            double proportion = (splitWidth - detailWidth) / (double) splitWidth;
            mainSplit.setDividerLocation(proportion);
        }
        revalidate();
        repaint();
    }

    private void hideDetailDrawer() {
        int loc = mainSplit.getDividerLocation();
        int splitWidth = mainSplit.getWidth();
        if (splitWidth > 0) {
            int detailWidth = splitWidth - loc;
            if (detailWidth >= MIN_DETAIL_WIDTH) {
                savedDetailWidth = detailWidth;
            }
        }
        detailPanel.setVisible(false);
        mainSplit.setDividerLocation(1.0);
        revalidate();
        repaint();
    }

    private static void updateDetailToggle(JToggleButton toggle) {
        boolean visible = toggle.isSelected();
        toggle.setIcon(visible
                ? FontAwesomeIcon.FA_ANGLES_RIGHT.getIcon(DETAIL_TOGGLE_ICON_SIZE)
                : FontAwesomeIcon.FA_ANGLES_LEFT.getIcon(DETAIL_TOGGLE_ICON_SIZE));
        String tooltip = visible ? "Hide issue details" : "Show issue details";
        toggle.setToolTipText(tooltip);
        toggle.getAccessibleContext().setAccessibleName(tooltip);
    }
}
