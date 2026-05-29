package uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.component.issue;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.JToggleButton;
import javax.swing.ListCellRenderer;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.border.TitledBorder;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.atlassian.jira.api.model.Board;
import net.atlassian.jira.api.model.Sprint;
import uk.co.aduffy.devtooling.liminalbeekeeper.application.config.ApplicationProperties;
import uk.co.aduffy.devtooling.liminalbeekeeper.domain.SearchResults;
import uk.co.aduffy.devtooling.liminalbeekeeper.service.SearchResultManager;
import uk.co.aduffy.devtooling.liminalbeekeeper.service.atlassian.jira.AtlassianService;
import uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.icons.FontAwesomeIcon;

public class IssueSearchToolbar extends JPanel {

    private static final Logger LOGGER = LoggerFactory.getLogger(IssueSearchToolbar.class);
    private static final String DATE_PATTERN = "yyyy-MM-dd";
    private static final int STATUS_MAX_LENGTH = 120;
    private static final String CARD_SPRINT = "sprint";
    private static final String CARD_JQL = "jql";
    private static final int MODE_TOGGLE_ICON_SIZE = 14;

    private final DefaultComboBoxModel<Board> boardModel = new DefaultComboBoxModel<>();
    private final DefaultComboBoxModel<Sprint> sprintModel = new DefaultComboBoxModel<>();
    private final JComboBox<Board> boardSelector = new JComboBox<>(boardModel);
    private final JComboBox<Sprint> sprintSelector = new JComboBox<>(sprintModel);
    private final JTextField jqlPreviewField = new JTextField();
    private final JCheckBox showWorklogMetricsCheckBox = new JCheckBox("Show worklog time & variance");
    private final JTextField jqlField = new JTextField(40);
    private final JLabel statusLabel = new JLabel(" ");
    private final JPanel cardPanel = new JPanel(new CardLayout(4, 2));
    private final JToggleButton sprintModeButton = new JToggleButton("Sprint", true);
    private final JToggleButton jqlModeButton = new JToggleButton("JQL");
    private JButton jqlSearchButton;

    private Integer lastBoardId;
    private Integer lastSprintId;
    private int searchGeneration;
    private int busyCount;

    private boolean suppressBoardEvent;
    private boolean suppressSprintEvent;

    private String currentSearchCard = CARD_SPRINT;
    private SprintContextListener sprintContextListener;

    public interface SprintContextListener {
        void onSprintContextChanged(boolean sprintSearchMode, Sprint sprint, boolean worklogMetricsEnabled);
    }

    public void setSprintContextListener(SprintContextListener listener) {
        this.sprintContextListener = listener;
    }

    public IssueSearchToolbar() {
        super(new BorderLayout(4, 4));

        ButtonGroup modeGroup = new ButtonGroup();
        modeGroup.add(sprintModeButton);
        modeGroup.add(jqlModeButton);

        JToggleButton toggleButton = new JToggleButton("Sprint");
        toggleButton.setSelected(true);
        toggleButton.setHorizontalTextPosition(SwingConstants.RIGHT);
        toggleButton.setIconTextGap(6);
        updateModeToggle(toggleButton);
        toggleButton.addChangeListener(e -> {
            updateModeToggle(toggleButton);
            if (toggleButton.isSelected()) {
                showSearchMode(CARD_SPRINT);
            } else {
                showSearchMode(CARD_JQL);
            }
        });

        JPanel modeToggleBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 2, 0));
        modeToggleBar.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 6));
        modeToggleBar.add(toggleButton);

        cardPanel.add(createSprintPanel(), CARD_SPRINT);
        cardPanel.add(createJqlPanel(), CARD_JQL);

        JPanel searchBody = new JPanel(new BorderLayout(0, 0));
        searchBody.add(modeToggleBar, BorderLayout.WEST);
        searchBody.add(cardPanel, BorderLayout.CENTER);

        add(searchBody, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        boardSelector.addActionListener(e -> onBoardSelected());
        sprintSelector.setRenderer(new SprintListCellRenderer());
        sprintSelector.addActionListener(e -> onSprintSelected());
        showWorklogMetricsCheckBox.setToolTipText(
                "Load worklogs for all issues in the results table (Total logged, Sprint logged, Variance)");
        showWorklogMetricsCheckBox.addActionListener(e -> notifySprintContextChanged());

        loadBoards();
    }

    private void updateModeToggle(JToggleButton toggle) {
        boolean sprint = toggle.isSelected();
        toggle.setText(sprint ? "Sprint" : "JQL");
        toggle.setIcon(sprint
                ? FontAwesomeIcon.FA_CALENDAR_DAYS.getIcon(MODE_TOGGLE_ICON_SIZE)
                : FontAwesomeIcon.FA_CODE.getIcon(MODE_TOGGLE_ICON_SIZE));
        toggle.setToolTipText(sprint ? "Search by board and sprint" : "Search by JQL");
    }

    private void showSearchMode(String cardName) {
        currentSearchCard = cardName;
        CardLayout layout = (CardLayout) cardPanel.getLayout();
        layout.show(cardPanel, cardName);
        updateControlsEnabled();
        cardPanel.revalidate();
        notifySprintContextChanged();
    }

    private void notifySprintContextChanged() {
        if (sprintContextListener == null) {
            return;
        }
        boolean sprintSearchMode = CARD_SPRINT.equals(currentSearchCard);
        Sprint sprint = sprintSearchMode ? (Sprint) sprintSelector.getSelectedItem() : null;
        boolean worklogMetrics = sprintSearchMode && showWorklogMetricsCheckBox.isSelected();
        sprintContextListener.onSprintContextChanged(sprintSearchMode, sprint, worklogMetrics);
    }

    private JPanel createSprintPanel() {
        jqlPreviewField.setEditable(false);

        

        JPanel selectors = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        selectors.add(new JLabel("Board:"));
        selectors.add(boardSelector);
        selectors.add(new JLabel("Sprint:"));
        selectors.add(sprintSelector);

        JPanel preview = new JPanel(new BorderLayout(4, 0));
        preview.add(new JLabel("JQL:"), BorderLayout.WEST);
        preview.add(jqlPreviewField, BorderLayout.CENTER);

        JPanel metricsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        metricsRow.add(showWorklogMetricsCheckBox);

        JPanel panel = new JPanel(new BorderLayout(4, 0));
        panel.add(selectors, BorderLayout.NORTH);
        panel.add(preview, BorderLayout.CENTER);
        panel.add(metricsRow, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel createJqlPanel() {
        jqlSearchButton = new JButton("Search");
        jqlSearchButton.setMnemonic('S');

        Runnable runJqlSearch = () -> {
            String jql = jqlField.getText();
            if (jql != null && !jql.isBlank()) {
                executeSearch(jql.trim());
            } else {
                setStatus("Enter a JQL query to search.");
            }
        };

        jqlSearchButton.addActionListener(e -> runJqlSearch.run());
        jqlField.addActionListener(e -> runJqlSearch.run());

        JPanel panel = new JPanel(new BorderLayout(4, 0));
        panel.add(jqlField, BorderLayout.CENTER);
        panel.add(jqlSearchButton, BorderLayout.EAST);
        return panel;
    }

    private void loadBoards() {
        beginBusy();
        setStatus("Loading boards…");

        new SwingWorker<List<Board>, Void>() {
            @Override
            protected List<Board> doInBackground() throws Exception {
                return AtlassianService.getInstance().getJiraBoardService().getAllBoards();
            }

            @Override
            protected void done() {
                try {
                    List<Board> boards = get();
                    boardModel.removeAllElements();
                    for (Board board : boards) {
                        boardModel.addElement(board);
                    }
                    selectInitialBoard();
                    if (boardModel.getSize() == 0) {
                        setStatus("No boards found.");
                    } else {
                        setStatus(boardModel.getSize() + " board(s) loaded.");
                    }
                } catch (Exception ex) {
                    LOGGER.error("Failed to load boards", ex);
                    setStatus("Failed to load boards: " + truncate(ex.getMessage()));
                } finally {
                    endBusy();
                }
            }
        }.execute();
    }

    private void selectInitialBoard() {
        Integer defaultBoardId = ApplicationProperties.CONFIG.getDefaultBoardId();
        int selectIndex = -1;

        if (defaultBoardId != null) {
            for (int i = 0; i < boardModel.getSize(); i++) {
                if (boardModel.getElementAt(i).getId() == defaultBoardId) {
                    selectIndex = i;
                    break;
                }
            }
        }
        if (selectIndex < 0 && lastBoardId != null) {
            for (int i = 0; i < boardModel.getSize(); i++) {
                if (boardModel.getElementAt(i).getId() == lastBoardId) {
                    selectIndex = i;
                    break;
                }
            }
        }
        if (selectIndex < 0 && boardModel.getSize() > 0) {
            selectIndex = 0;
        }

        if (selectIndex >= 0) {
            suppressBoardEvent = true;
            boardSelector.setSelectedIndex(selectIndex);
            suppressBoardEvent = false;
            onBoardSelected();
        }
    }

    private void onBoardSelected() {
        if (suppressBoardEvent) {
            return;
        }
        Board board = (Board) boardSelector.getSelectedItem();
        if (board == null) {
            return;
        }
        lastBoardId = board.getId();
        loadSprints(String.valueOf(board.getId()));
    }

    private void loadSprints(String boardId) {
        beginBusy();
        setStatus("Loading sprints…");

        new SwingWorker<List<Sprint>, Void>() {
            @Override
            protected List<Sprint> doInBackground() throws Exception {
                return AtlassianService.getInstance().getJiraBoardService().getAllSprints(boardId);
            }

            @Override
            protected void done() {
                try {
                    List<Sprint> sprints = get();
                    sprints.sort(Comparator.comparing(Sprint::getStartDate, Comparator.nullsLast(Comparator.naturalOrder())));
                    Collections.reverse(sprints);

                    sprintModel.removeAllElements();
                    for (Sprint sprint : sprints) {
                        sprintModel.addElement(sprint);
                    }

                    selectInitialSprint();

                    if (sprints.isEmpty()) {
                        jqlPreviewField.setText("");
                        setStatus("No sprints for this board.");
                    } else {
                        setStatus(sprints.size() + " sprint(s) loaded.");
                    }
                } catch (Exception ex) {
                    LOGGER.error("Failed to load sprints for board {}", boardId, ex);
                    sprintModel.removeAllElements();
                    jqlPreviewField.setText("");
                    setStatus("Failed to load sprints: " + truncate(ex.getMessage()));
                } finally {
                    endBusy();
                }
            }
        }.execute();
    }

    private void selectInitialSprint() {
        int selectIndex = -1;
        if (lastSprintId != null) {
            for (int i = 0; i < sprintModel.getSize(); i++) {
                if (sprintModel.getElementAt(i).getId() == lastSprintId) {
                    selectIndex = i;
                    break;
                }
            }
        }
        if (selectIndex < 0 && sprintModel.getSize() > 0) {
            return;
        }
        if (selectIndex >= 0) {
            suppressSprintEvent = true;
            sprintSelector.setSelectedIndex(selectIndex);
            suppressSprintEvent = false;
            onSprintSelected();
        }
    }

    private void onSprintSelected() {
        if (suppressSprintEvent) {
            return;
        }
        Sprint sprint = (Sprint) sprintSelector.getSelectedItem();
        if (sprint == null) {
            return;
        }
        lastSprintId = sprint.getId();
        String jql = buildSprintJql(sprint.getId());
        jqlPreviewField.setText(jql);
        notifySprintContextChanged();
        executeSearch(jql);
    }

    static String buildSprintJql(int sprintId) {
        return String.format("sprint = %d ORDER BY created DESC", sprintId);
    }

    private void executeSearch(String jql) {
        final int generation = ++searchGeneration;
        beginBusy();
        setStatus("Searching…");

        new SwingWorker<SearchResults, Void>() {
            private Exception failure;

            @Override
            protected SearchResults doInBackground() {
                try {
                    return SearchResultManager.getInstance().fetchSearchResults(jql);
                } catch (Exception ex) {
                    failure = ex;
                    return null;
                }
            }

            @Override
            protected void done() {
                if (generation != searchGeneration) {
                    endBusy();
                    return;
                }
                try {
                    if (failure != null) {
                        throw failure;
                    }
                    SearchResults results = get();
                    if (results == null) {
                        setStatus("Search failed.");
                    } else {
                        SearchResultManager.getInstance().applyResults(results);
                        notifySprintContextChanged();
                        int count = results.getIssues().size();
                        setStatus(count + (count == 1 ? " issue" : " issues") + " found.");
                    }
                } catch (Exception ex) {
                    LOGGER.error("Search failed", ex);
                    setStatus("Search failed: " + truncate(ex.getMessage()));
                } finally {
                    endBusy();
                }
            }
        }.execute();
    }

    private void beginBusy() {
        busyCount++;
        updateControlsEnabled();
    }

    private void endBusy() {
        if (busyCount > 0) {
            busyCount--;
        }
        updateControlsEnabled();
    }

    private void updateControlsEnabled() {
        boolean enabled = busyCount == 0;
        boolean jqlMode = jqlModeButton.isSelected();

        sprintModeButton.setEnabled(enabled);
        jqlModeButton.setEnabled(enabled);
        boardSelector.setEnabled(enabled && !jqlMode);
        sprintSelector.setEnabled(enabled && !jqlMode);
        jqlPreviewField.setEnabled(enabled && !jqlMode);
        showWorklogMetricsCheckBox.setEnabled(enabled && !jqlMode);
        showWorklogMetricsCheckBox.setVisible(!jqlMode);
        jqlField.setEnabled(enabled && jqlMode);
        if (jqlSearchButton != null) {
            jqlSearchButton.setEnabled(enabled && jqlMode);
        }
    }

    private void setStatus(String message) {
        statusLabel.setText(message != null ? message : " ");
    }

    private static String truncate(String message) {
        if (message == null || message.isBlank()) {
            return "Unknown error";
        }
        if (message.length() <= STATUS_MAX_LENGTH) {
            return message;
        }
        return message.substring(0, STATUS_MAX_LENGTH - 3) + "...";
    }

    private static class SprintListCellRenderer implements ListCellRenderer<Sprint> {
        private final ListCellRenderer<? super Sprint> delegate =
                new JComboBox<Sprint>().getRenderer();
        private final SimpleDateFormat dateFormat = new SimpleDateFormat(DATE_PATTERN);

        @Override
        public Component getListCellRendererComponent(
                javax.swing.JList<? extends Sprint> list,
                Sprint sprint,
                int index,
                boolean isSelected,
                boolean cellHasFocus) {
            Component c = delegate.getListCellRendererComponent(list, sprint, index, isSelected, cellHasFocus);
            if (sprint != null && c instanceof JLabel label) {
                label.setText(formatSprintLabel(sprint));
            }
            return c;
        }

        private String formatSprintLabel(Sprint sprint) {
            StringBuilder sb = new StringBuilder(sprint.getName());
            if (sprint.getState() != null && !sprint.getState().isBlank()) {
                sb.append(" (").append(sprint.getState()).append(")");
            }
            String start = formatDate(sprint.getStartDate());
            String end = formatDate(sprint.getEndDate());
            if (start != null || end != null) {
                sb.append(" · ");
                if (start != null) {
                    sb.append(start);
                }
                if (end != null) {
                    sb.append(" – ").append(end);
                } else if (start != null) {
                    sb.append(" –");
                }
            }
            return sb.toString();
        }

        private String formatDate(Date date) {
            if (date == null) {
                return null;
            }
            return dateFormat.format(date);
        }
    }
}
