package uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.util.Map;
import java.util.HashMap;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JViewport;

import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import net.atlassian.jira.api.model.Issue;
import uk.co.aduffy.vibeless.liminalbeekeeper.domain.ScheduleGroup;
import uk.co.aduffy.vibeless.liminalbeekeeper.domain.ScheduledItem;

public class GanttView extends JComponent {

    private Map<String, Color> statusColors = new HashMap<String, Color>();
    {
        statusColors.put("Impeded", Color.decode("#FF0000"));
        statusColors.put("Undefined", Color.decode("#DDDDDD"));
        statusColors.put("To Do", Color.decode("#0B39C0"));
        statusColors.put("In Progress", Color.decode("#D7DAE0"));
        statusColors.put("Deployed", Color.decode("#8BBF9F"));
        statusColors.put("Done", Color.decode("#137748"));
    }


    public Color getColor(String status) {
        if (this.statusColors.get(status)!=null) {
            return this.statusColors.get(status);
        }
        return Color.CYAN;
    }

    private ObservableList<ScheduleGroup<Issue>> datedItems = FXCollections.observableArrayList();

    JPanel container = new JPanel();

    private int rowHeight = 12;

    public GanttView() {
        this(FXCollections.observableArrayList());
    }

    public GanttView(ObservableList<ScheduleGroup<Issue>> datedItems) {
        this.setLayout(new BorderLayout());
        this.add(new JLabel("Gantt Chart Goes here"), BorderLayout.NORTH);
        JScrollPane pane = new JScrollPane(container);
        this.add(pane, BorderLayout.CENTER);

        JViewport rowHeader = new JViewport();

        pane.setRowHeader(rowHeader);
        pane.setColumnHeader(new JViewport());

        this.datedItems = datedItems;
        
        this.container.setLayout(new BoxLayout(container, BoxLayout.PAGE_AXIS));
        this.rowHeight = new JTable().getRowHeight();

        this.datedItems.addListener(new ListChangeListener<ScheduleGroup>() {
            @Override
            public void onChanged(ListChangeListener.Change<? extends ScheduleGroup> c) {
                GanttView.this.relayout();
            }
        });

    }

    int stateWidth = 127;

    private void relayout() {
        System.out.println("Laying Out");
        container.removeAll();
        for (ScheduleGroup<Issue> group: this.datedItems) {
            JPanel rowPanel = new JPanel(new FlowLayout(FlowLayout.LEADING, 0,0)) {
                public void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    g.setColor(Color.DARK_GRAY);
                    g.drawLine(0, getHeight()-1, getWidth(), getHeight()-1);

                }
            };

            rowPanel.add(new JLabel(group.getData().getKey()));
            
            // rowPanel.setLayout(new BoxLayout(rowPanel, BoxLayout.LINE_AXIS));
            // rowPanel.setBorder(BorderFactory.createLineBorder(Color.RED.darker().darker()));

            if (group.getItems() !=null) {
                for (ScheduledItem item: group.getItems()) {
                    JPanel pp = new JPanel();
                    pp.setPreferredSize(new Dimension(stateWidth, rowHeight));
                    pp.setMaximumSize(new Dimension(stateWidth, rowHeight));
                    pp.setBackground(getColor(item.getTitle()));
                    pp.add(new JLabel(item.getTitle()));

                    rowPanel.add(pp);
                }
            }
            container.add(rowPanel);
            container.invalidate();
        }
        container.add(Box.createGlue());

        this.revalidate();
    }

}
