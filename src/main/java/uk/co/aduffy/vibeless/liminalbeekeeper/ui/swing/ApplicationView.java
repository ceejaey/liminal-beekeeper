package uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import com.google.gson.Gson;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import net.atlassian.jira.api.model.Issue;
import net.atlassian.jira.api.model.IssueStatus;
import net.atlassian.jira.api.model.Sprint;
import uk.co.aduffy.vibeless.liminalbeekeeper.application.SearchResultManager;
import uk.co.aduffy.vibeless.liminalbeekeeper.service.atlassian.jira.AtlassianService;
import uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing.model.IssueTableModel;
import uk.co.aduffy.vibeless.liminalbeekeeper.util.ObjectLoader;

public class ApplicationView extends JComponent {
    
    private final DefaultComboBoxModel<Sprint> availableSprintModel = new DefaultComboBoxModel<>();

    private final JComboBox<Sprint> sprintSelector = new JComboBox<>(availableSprintModel);
    private final IssueTableModel issueModel = new IssueTableModel(SearchResultManager.getInstance().getIssues());
    JTextField jqlField = new JTextField();

    private Issue selectedIssue;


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
        
        JTextArea selectedIssueArea = new JTextArea();
        this.addPropertyChangeListener("selectedIssue", e -> {
            if (e.getNewValue() == null) {
                selectedIssueArea.setText("");
            } else {
                try {
                    String json = ObjectLoader.toJSON(e.getNewValue());
                    selectedIssueArea.setText(json);
                } catch (Exception ex) {
                    ex.printStackTrace();
                }
            }
        });
        selectedIssueArea.setEditable(false);
        selectedIssueArea.setLineWrap(true);
        selectedIssueArea.setWrapStyleWord(true);
        selectedIssueArea.setPreferredSize(new Dimension(500, 250));
        this.add(new JScrollPane(selectedIssueArea), BorderLayout.EAST);
    }

    private JComponent createControlBar() {
        JTextField boardIdField = new JTextField(5);
        JButton refreshSprintButton = new JButton(">>");
        boardIdField.addActionListener(e -> {
            refreshAvailableSprints(boardIdField.getText());
        });
        refreshSprintButton.addActionListener(e -> {
            refreshAvailableSprints(boardIdField.getText());
        });

        sprintSelector.addActionListener(e -> {
            sprintSelectionEvent((Sprint)sprintSelector.getSelectedItem());
        });

        JPanel sprintSelectionPanel = new JPanel();
        sprintSelectionPanel.setLayout(new BoxLayout(sprintSelectionPanel, BoxLayout.LINE_AXIS));
        sprintSelectionPanel.add(new JLabel("Board:"));
        sprintSelectionPanel.add(boardIdField);
        sprintSelectionPanel.add(refreshSprintButton);
        sprintSelectionPanel.add(new JLabel("Sprint:"));
        sprintSelectionPanel.add(sprintSelector);


        JButton refreshSearchButton = new JButton(">>");

        JPanel jqlPanel = new JPanel();
        jqlPanel.setLayout(new BoxLayout(jqlPanel, BoxLayout.LINE_AXIS));
        jqlField.addActionListener(e -> {
            jqlFieldChange();
        });
        refreshSearchButton.addActionListener(e -> {
            jqlFieldChange();
        });
        jqlPanel.add(jqlField);
        jqlPanel.add(refreshSearchButton);

        JPanel container = new JPanel();
        container.setLayout(new BorderLayout());
        container.add(sprintSelectionPanel, BorderLayout.NORTH);
        container.add(jqlPanel, BorderLayout.CENTER);
        // container.add(Box.createHorizontalGlue());
        // container.add(new JLabel("Liminal Beekeeper"));
        return container;
    }

    private JComponent createResultArea() {
        JTable jTable = new JTable(issueModel);
        // GanttView ganttView = new GanttView(SearchResultManager.getInstance().getDatedItems());
        GanttRenderer ganttView = new GanttRenderer(SearchResultManager.getInstance().getDatedItems());


        JSplitPane resultPanel = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        JScrollPane jScrollPane = new JScrollPane(ganttView);
        jTable.setPreferredScrollableViewportSize(new Dimension(500,250));
        jTable.setDefaultRenderer(IssueStatus.class, new GenericRenderer() {
            @Override
            public Object getValue(Object value) {
                Object o = value;
                if (o instanceof IssueStatus) {
                    IssueStatus iss = (IssueStatus)o;
                    o = iss.getName();
                }
                return o;
            }
        });
        jTable.getSelectionModel().setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        jTable.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting()) {
                return;
            }
            if (jTable.getSelectedRow() == -1) {
                this.selectIssue(null);
            } else{
                this.selectIssue(issueModel.getElementAt(e.getFirstIndex()));
            }
        });

        resultPanel.setTopComponent(new JScrollPane(jTable));
        resultPanel.setBottomComponent(jScrollPane);
        return resultPanel;
    }

    private void refreshAvailableSprints(String text) {
        System.out.println("Refreshing Available Sprints: " + text);
        
        List<Sprint> sprints = new ArrayList<>();
        if (text!=null && !text.trim().isBlank()) {
            try {
                List<Sprint> sprintResults = AtlassianService.getInstance().getJiraBoardService().getAllSprints(text);

                //TODO:A2D: add proper sorting based on dates
                sprintResults.sort(Comparator.comparing(Sprint::getStartDate));
                Collections.reverse(sprintResults);
                sprints.addAll(sprintResults);
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        }
        availableSprintModel.removeAllElements();
        availableSprintModel.addAll(sprints);
    }

    private void sprintSelectionEvent(Sprint sprint) {
        System.out.println("Selected Sprint: " + sprint+": " + sprint.getId());
        jqlField.setText(String.format("sprint= %s order by created DESC", sprint.getId()));
    }

    private void jqlFieldChange() {
        SearchResultManager.getInstance().search(jqlField.getText());      
    }

}
