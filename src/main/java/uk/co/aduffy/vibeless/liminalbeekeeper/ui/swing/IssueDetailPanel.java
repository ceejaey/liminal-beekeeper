package uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.net.URI;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JToggleButton;
import javax.swing.Scrollable;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.tree.DefaultMutableTreeNode;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import net.atlassian.jira.api.model.Issue;
import net.atlassian.jira.api.model.IssueDetails;
import net.atlassian.jira.api.model.IssueStatus;
import net.atlassian.jira.api.model.IssueType;
import net.atlassian.jira.api.model.Priority;
import net.atlassian.jira.api.model.User;
import net.atlassian.jira.api.model.adf.AdfTextExtractor;
import net.atlassian.jira.api.model.adf.AtlassianDocument;
import net.atlassian.jira.api.model.worklog.Worklog;
import uk.co.aduffy.vibeless.liminalbeekeeper.application.SearchResultManager;
import uk.co.aduffy.vibeless.liminalbeekeeper.application.config.ApplicationProperties;
import uk.co.aduffy.vibeless.liminalbeekeeper.domain.ScheduledItem;
import uk.co.aduffy.vibeless.liminalbeekeeper.service.atlassian.jira.AtlassianService;
import uk.co.aduffy.vibeless.liminalbeekeeper.service.atlassian.jira.JiraUrls;
import uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing.icons.FontAwesomeIcon;
import uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing.model.ContributorAggregator;
import uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing.model.ContributorSummary;
import uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing.model.ContributorSummaryTableModel;
import uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing.model.IssueStatusTableModel;
import uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing.model.WorklogTableModel;

public class IssueDetailPanel extends JPanel {

	private static final String NONE = "(no description available)";
	private static final int TAB_ICON_SIZE = 14;
	private static final int META_TOGGLE_ICON_SIZE = 14;
	private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy HH:mm");

	private final JLabel summaryLabel = new JLabel(" ");
	private final JLabel statusLabel = new JLabel(" ");
	private final JLabel priorityLabel = new JLabel(" ");
	private final JLabel typeLabel = new JLabel(" ");
	private final JLabel assigneeLabel = new JLabel(" ");
	private final JLabel reporterLabel = new JLabel(" ");
	private final JLabel datesLabel = new JLabel(" ");
	private final JTextArea descriptionArea = new JTextArea();
	private final JLabel contributorsHeadlineLabel = new JLabel(" ");
	private final JLabel worklogTotalLabel = new JLabel(" ");

	private final ObservableList<ScheduledItem> items = FXCollections.observableArrayList();
	private final ObservableList<Worklog> worklogs = FXCollections.observableArrayList();
	private final ObservableList<ContributorSummary> contributors = FXCollections.observableArrayList();

	private final ContributorSummaryTableModel contributorModel = new ContributorSummaryTableModel(contributors);
	private final WorklogTableModel worklogModel = new WorklogTableModel(worklogs);

	private JPanel metaPanel;
	private JScrollPane headerScrollPane;
	private String currentTitleText;
	private String currentDatesText;
	private String currentJiraBrowseUrl;

	private SwingWorker<List<Worklog>, Void> worklogWorker;

	public IssueDetailPanel() {
		super(new BorderLayout());
		setPreferredSize(new Dimension(400, 0));

		summaryLabel.setFont(summaryLabel.getFont().deriveFont(Font.BOLD));
		summaryLabel.addMouseListener(new MouseAdapter() {
			@Override
			public void mouseClicked(MouseEvent e) {
				openJiraInBrowser();
			}
		});

		descriptionArea.setEditable(false);
		descriptionArea.setLineWrap(true);
		descriptionArea.setWrapStyleWord(true);
		descriptionArea.setRows(4);
		descriptionArea.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 0));

		JPanel issueHeaderPanel = buildIssueHeaderPanel();
		headerScrollPane = new JScrollPane(issueHeaderPanel);
		headerScrollPane.getViewport().addComponentListener(new ComponentAdapter() {
			@Override
			public void componentResized(ComponentEvent e) {
				updateWrappingLabels();
			}
		});

		GenericRenderer dateRenderer = new GenericRenderer() {
			@Override
			public Object getValue(Object value) {
				Object v = value;
				if (v instanceof DefaultMutableTreeNode) {
					v = ((DefaultMutableTreeNode) v).getUserObject();
				}
				if (v instanceof Date) {
					return DATE_FORMAT.format((Date) v);
				}
				return v;
			}
		};

		JTable issueStatusTable = new JTable(new IssueStatusTableModel(items));
		issueStatusTable.setAutoCreateRowSorter(true);
		issueStatusTable.setDefaultRenderer(Date.class, dateRenderer);

		JTable contributorTable = new JTable(contributorModel);
		contributorTable.setAutoCreateRowSorter(true);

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

		JPanel contributorsTab = new JPanel(new BorderLayout(0, 4));
		contributorsTab.add(contributorsHeadlineLabel, BorderLayout.NORTH);
		contributorsTab.add(new JScrollPane(contributorTable), BorderLayout.CENTER);

		JPanel historyTab = new JPanel(new BorderLayout());
		historyTab.add(new JScrollPane(issueStatusTable), BorderLayout.CENTER);

		JPanel worklogsTab = new JPanel(new BorderLayout(0, 4));
		worklogsTab.add(new JScrollPane(worklogTable), BorderLayout.CENTER);
		worklogsTab.add(worklogTotalLabel, BorderLayout.SOUTH);

		JTabbedPane detailTabs = new JTabbedPane(JTabbedPane.TOP);
		addDetailTab(detailTabs, "Contributors", FontAwesomeIcon.FA_USERS, contributorsTab);
		addDetailTab(detailTabs, "History", FontAwesomeIcon.FA_CLOCK_ROTATE_LEFT, historyTab);
		addDetailTab(detailTabs, "Worklogs", FontAwesomeIcon.FA_CLOCK, worklogsTab);

		JSplitPane mainSplit = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
		mainSplit.setTopComponent(headerScrollPane);
		mainSplit.setBottomComponent(detailTabs);
		mainSplit.setResizeWeight(0.45);
		add(mainSplit, BorderLayout.CENTER);

		this.addPropertyChangeListener("selectedIssue", e -> refreshDetails());
	}

	private JPanel buildIssueHeaderPanel() {
		metaPanel = new JPanel();
		metaPanel.setLayout(new BoxLayout(metaPanel, BoxLayout.Y_AXIS));
		metaPanel.add(metaFieldRow("Status:", statusLabel));
		metaPanel.add(metaFieldRow("Priority:", priorityLabel));
		metaPanel.add(metaFieldRow("Type:", typeLabel));
		metaPanel.add(metaFieldRow("Assignee:", assigneeLabel));
		metaPanel.add(metaFieldRow("Reporter:", reporterLabel));
		metaPanel.add(metaFieldRow("Dates:", datesLabel));
		metaPanel.setVisible(false);

		JToggleButton metaVisibleButton = new JToggleButton();
		metaVisibleButton.setSelected(false);
		metaVisibleButton.setFocusPainted(false);
		metaVisibleButton.setMargin(new Insets(2, 4, 2, 4));
		metaVisibleButton.setBorder(BorderFactory.createEmptyBorder(0, 4, 0, 4));
		updateMetaToggle(metaVisibleButton);
		metaVisibleButton.addChangeListener(e -> {
			metaPanel.setVisible(metaVisibleButton.isSelected());
			updateMetaToggle(metaVisibleButton);
			revalidateHeader();
		});

		JPanel titlePanel = new JPanel(new BorderLayout(4, 0));
		titlePanel.add(summaryLabel, BorderLayout.CENTER);
		titlePanel.add(metaVisibleButton, BorderLayout.EAST);

		JPanel headerPanel = new JPanel(new BorderLayout(0, 4));
		headerPanel.add(titlePanel, BorderLayout.NORTH);
		headerPanel.add(metaPanel, BorderLayout.CENTER);

		JPanel panel = new ViewportWidthPanel(new BorderLayout(0, 6));
		panel.add(headerPanel, BorderLayout.NORTH);
		panel.add(descriptionArea, BorderLayout.SOUTH);
		return panel;
	}

	private JPanel metaFieldRow(String labelText, JLabel valueLabel) {
		JPanel row = new JPanel(new BorderLayout(8, 0));
		row.add(metaLabel(labelText), BorderLayout.WEST);
		row.add(valueLabel, BorderLayout.CENTER);
		return row;
	}

	private void updateMetaToggle(JToggleButton toggle) {
		boolean expanded = toggle.isSelected();
		Icon icon = expanded
				? FontAwesomeIcon.FA_CHEVRON_UP.getIcon(META_TOGGLE_ICON_SIZE)
				: FontAwesomeIcon.FA_CHEVRON_DOWN.getIcon(META_TOGGLE_ICON_SIZE);
		toggle.setIcon(icon);
		String tooltip = expanded ? "Hide issue details" : "Show issue details";
		toggle.setToolTipText(tooltip);
		toggle.getAccessibleContext().setAccessibleName(tooltip);
	}

	private void revalidateHeader() {
		Container viewport = headerScrollPane != null ? headerScrollPane.getViewport() : null;
		if (viewport != null) {
			viewport.revalidate();
			viewport.repaint();
		}
	}

	private void updateWrappingLabels() {
		if (currentTitleText == null && currentDatesText == null) {
			return;
		}
		int width = headerScrollPane != null ? headerScrollPane.getViewport().getWidth() : 0;
		if (width <= 0) {
			if (currentTitleText != null) {
				summaryLabel.setText(currentTitleText);
			}
			if (currentDatesText != null) {
				datesLabel.setText(currentDatesText);
			}
			return;
		}
		int wrapWidth = Math.max(80, width - 8);
		if (currentTitleText != null) {
			boolean link = currentJiraBrowseUrl != null && !currentJiraBrowseUrl.isBlank();
			summaryLabel.setText(toHtmlWrap(currentTitleText, wrapWidth, link));
		}
		if (currentDatesText != null) {
			datesLabel.setText(toHtmlWrap(currentDatesText, wrapWidth, false));
		}
	}

	private static String toHtmlWrap(String text, int widthPx, boolean underline) {
		if (text == null || text.isBlank()) {
			return " ";
		}
		String escaped = escapeHtml(text);
		String body = underline ? "<u>" + escaped + "</u>" : escaped;
		return "<html><body style='width:" + widthPx + "px'>" + body + "</body></html>";
	}

	private static String escapeHtml(String text) {
		return text.replace("&", "&amp;")
				.replace("<", "&lt;")
				.replace(">", "&gt;");
	}

	private static void addDetailTab(JTabbedPane tabs, String title, FontAwesomeIcon icon, JPanel content) {
		Icon tabIcon = icon.getIcon(TAB_ICON_SIZE);
		tabs.addTab(title, tabIcon, content);
		int index = tabs.getTabCount() - 1;
		tabs.setToolTipTextAt(index, title);
	}

	private static JLabel metaLabel(String text) {
		JLabel label = new JLabel(text);
		label.setFont(label.getFont().deriveFont(Font.ITALIC));
		return label;
	}

	private void refreshDetails() {
		Issue issue = getSelectedIssue();
		if (issue == null) {
			clearOverview();
			items.clear();
			worklogs.clear();
			contributors.clear();
			setHeadlineLabels(" ", " ");
			cancelWorklogWorker();
			return;
		}
		try {
			populateOverview(issue);
			items.clear();
			List<ScheduledItem> history = SearchResultManager.getInstance().getHistoryFor(issue);
			items.addAll(history);
		} catch (Exception ex) {
			ex.printStackTrace();
		}
		if (isVisible()) {
			loadWorklogs(issue);
		} else {
			cancelWorklogWorker();
			worklogs.clear();
			contributors.clear();
			setHeadlineLabels(" ", " ");
		}
	}

	private void setHeadlineLabels(String contributorsText, String worklogText) {
		contributorsHeadlineLabel.setText(contributorsText);
		worklogTotalLabel.setText(worklogText);
	}

	private void clearOverview() {
		currentTitleText = null;
		currentDatesText = null;
		summaryLabel.setText(" ");
		statusLabel.setText(" ");
		priorityLabel.setText(" ");
		typeLabel.setText(" ");
		assigneeLabel.setText(" ");
		reporterLabel.setText(" ");
		datesLabel.setText(" ");
		descriptionArea.setText("");
		setJiraLink(null, null);
	}

	private void populateOverview(Issue issue) {
		IssueDetails fields = issue.getFields();
		String key = issue.getKey() != null ? issue.getKey() : "";
		String summary = fields != null && fields.getSummary() != null ? fields.getSummary() : NONE;
		String titleText = key.isEmpty() ? summary : key + ": " + summary;

		if (fields == null) {
			statusLabel.setText(NONE);
			priorityLabel.setText(NONE);
			typeLabel.setText(NONE);
			assigneeLabel.setText(NONE);
			reporterLabel.setText(NONE);
			currentDatesText = null;
			datesLabel.setText(" ");
			descriptionArea.setText("");
		} else {
			statusLabel.setText(formatNamed(fields.getStatus()));
			priorityLabel.setText(formatNamed(fields.getPriority()));
			typeLabel.setText(formatNamed(fields.getIssuetype()));
			assigneeLabel.setText(formatUser(fields.getAssignee()));
			reporterLabel.setText(formatUser(fields.getReporter()));
			currentDatesText = formatDates(fields);
			datesLabel.setText(currentDatesText);
			descriptionArea.setText(formatDescription(fields.getDescription()));
			descriptionArea.setCaretPosition(0);
		}

		String browseUrl = JiraUrls.issueBrowseUrl(
				ApplicationProperties.CONFIG.getJira(),
				issue.getKey());
		setJiraLink(titleText, browseUrl);
	}

	private void setJiraLink(String titleText, String browseUrl) {
		currentJiraBrowseUrl = browseUrl;
		currentTitleText = titleText;
		if (browseUrl == null || browseUrl.isBlank()) {
			summaryLabel.setToolTipText(null);
			summaryLabel.setEnabled(false);
			summaryLabel.setCursor(Cursor.getDefaultCursor());
		} else {
			summaryLabel.setToolTipText(browseUrl);
			summaryLabel.setEnabled(true);
			summaryLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		}
		updateWrappingLabels();
	}

	private void openJiraInBrowser() {
		if (currentJiraBrowseUrl == null || currentJiraBrowseUrl.isBlank()) {
			return;
		}
		try {
			if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
				Desktop.getDesktop().browse(URI.create(currentJiraBrowseUrl));
			} else {
				JOptionPane.showMessageDialog(this,
						"Opening links in a browser is not supported on this platform.",
						"Open in Jira",
						JOptionPane.WARNING_MESSAGE);
			}
		} catch (Exception ex) {
			JOptionPane.showMessageDialog(this,
					"Failed to open Jira: " + ex.getMessage(),
					"Open in Jira",
					JOptionPane.ERROR_MESSAGE);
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
				loadWorklogs(issue);
			}
			SwingUtilities.invokeLater(() -> {
				updateWrappingLabels();
				revalidateHeader();
			});
		}
	}

	private void loadWorklogs(Issue issue) {
		String issueKey = issue.getKey();
		cancelWorklogWorker();
		worklogs.clear();
		contributors.clear();
		setHeadlineLabels("Loading…", "Loading worklogs…");

		final Issue issueSnapshot = issue;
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
					List<ContributorSummary> summary = ContributorAggregator.aggregate(issueSnapshot, loaded);

					contributors.setAll(summary);

					long totalSeconds = loaded.stream()
							.map(Worklog::getTimeSpentSeconds)
							.filter(s -> s != null)
							.mapToLong(Long::longValue)
							.sum();
					int withTime = (int) summary.stream().filter(c -> c.getTotalSeconds() > 0).count();
					setHeadlineLabels(
							"Total logged: " + formatSeconds(totalSeconds)
									+ " · " + summary.size() + " people"
									+ (withTime > 0 ? " · " + withTime + " with worklogs" : ""),
							loaded.size() + " entries, " + formatSeconds(totalSeconds) + " logged");
				} catch (Exception ex) {
					setHeadlineLabels(" ", "Failed to load worklogs: " + ex.getMessage());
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
		if (seconds == 0) {
			return "0m";
		}
		return minutes + "m";
	}

	private static String formatUser(User user) {
		if (user == null) {
			return NONE;
		}
		if (user.getDisplayName() != null && !user.getDisplayName().isBlank()) {
			return user.getDisplayName();
		}
		return user.getAccountId() != null ? user.getAccountId() : NONE;
	}

	private static String formatNamed(IssueStatus status) {
		return status != null && status.getName() != null ? status.getName() : NONE;
	}

	private static String formatNamed(Priority priority) {
		return priority != null && priority.getName() != null ? priority.getName() : NONE;
	}

	private static String formatNamed(IssueType type) {
		return type != null && type.getName() != null ? type.getName() : NONE;
	}

	private static String formatDescription(AtlassianDocument description) {
		if (description == null) {
			return NONE;
		}
		String text = AdfTextExtractor.toPlainText(description);
		return text.isBlank() ? NONE : text;
	}

	private static String formatDates(IssueDetails fields) {
		StringBuilder sb = new StringBuilder();
		appendDate(sb, "Created", fields.getCreated());
		appendDate(sb, "Updated", fields.getUpdated());
		appendDate(sb, "Resolved", fields.getResolutiondate());
		if (fields.getDuedate() != null) {
			appendDate(sb, "Due", fields.getDuedate());
		}
		return sb.length() == 0 ? " " : sb.toString();
	}

	private static void appendDate(StringBuilder sb, String label, Date date) {
		if (date == null) {
			return;
		}
		if (sb.length() > 0) {
			sb.append("  ·  ");
		}
		sb.append(label).append(' ').append(DATE_FORMAT.format(date));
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

	/**
	 * Panel whose width tracks the scroll viewport so children wrap instead of scrolling horizontally.
	 */
	private static final class ViewportWidthPanel extends JPanel implements Scrollable {

		private static final int BLOCK_INCREMENT = 64;
		private static final int UNIT_INCREMENT = 16;

		ViewportWidthPanel(java.awt.LayoutManager layout) {
			super(layout);
		}

		@Override
		public Dimension getPreferredScrollableViewportSize() {
			return getPreferredSize();
		}

		@Override
		public int getScrollableUnitIncrement(Rectangle visibleRect, int orientation, int direction) {
			return UNIT_INCREMENT;
		}

		@Override
		public int getScrollableBlockIncrement(Rectangle visibleRect, int orientation, int direction) {
			return BLOCK_INCREMENT;
		}

		@Override
		public boolean getScrollableTracksViewportWidth() {
			return true;
		}

		@Override
		public boolean getScrollableTracksViewportHeight() {
			return false;
		}

		@Override
		public Dimension getPreferredSize() {
			Dimension d = super.getPreferredSize();
			Container parent = getParent();
			if (parent != null && parent.getWidth() > 0) {
				d.width = parent.getWidth();
			}
			return d;
		}
	}
}
