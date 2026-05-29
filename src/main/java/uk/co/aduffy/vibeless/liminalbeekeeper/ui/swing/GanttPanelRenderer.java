package uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import net.atlassian.jira.api.model.Issue;
import uk.co.aduffy.vibeless.liminalbeekeeper.domain.Range;
import uk.co.aduffy.vibeless.liminalbeekeeper.domain.ScheduleGroup;
import uk.co.aduffy.vibeless.liminalbeekeeper.domain.ScheduledItem;
import uk.co.aduffy.vibeless.liminalbeekeeper.util.ObjectLoader;

public class GanttPanelRenderer extends JComponent {

    private ObservableList<ScheduleGroup<Issue>> data = FXCollections.observableArrayList();

	private Palette statusPalette = new Palette();
	int rowHeight = 15;
	private Range<Date> dateBounds;
	// Map<ScheduleGroup<Issue>, List<ScheduledItem>> seriesGrouping;
	
	SimpleDateFormat df = new SimpleDateFormat("dd/MM/yyyy");
    private RenderOptions renderOptions = new RenderOptions();

	int labelWidth = 0;
    int dayWidth = 200;

    private JPanel dateHeaderPanel = new JPanel();
    private JComponent rowHeaderComponent = new JPanel();

    private Font labelFont;

	public GanttPanelRenderer() {
		this(FXCollections.observableArrayList());
	}

	public GanttPanelRenderer(ObservableList<ScheduleGroup<Issue>> dataItems) {
		this.data = dataItems;

        try {
			this.statusPalette = ObjectLoader.load(new File("/Users/aduffy/Development/ADuffy/Projects/vibeless/beekeeper/src/main/resources/status-palette.yaml"), Palette.class);
			System.out.println("loaded palette: " + this.statusPalette.getColours().keySet());
		
		} catch (IOException e) {
			e.printStackTrace();
		}

        this.labelFont = new JLabel().getFont().deriveFont(7f);

        GanttContentPanel contentPanel = new GanttContentPanel();

        JScrollPane pane = new JScrollPane(contentPanel);
        pane.setRowHeaderView(rowHeaderComponent);
        pane.setColumnHeaderView(dateHeaderPanel);
        pane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);

        this.setLayout(new BorderLayout());
        this.add(pane, BorderLayout.CENTER);

        contentPanel.setExents();
        recalcalculateLabels();
    }


    private class GanttContentPanel extends JComponent {

        GanttContentPanel() {
            GanttPanelRenderer.this.data.addListener(new ListChangeListener<ScheduleGroup<Issue>>() {
                @Override
                public void onChanged(ListChangeListener.Change<? extends ScheduleGroup<Issue>> c) {
                    setExents();
                    GanttContentPanel.this.calcuateLayout();
                }
            });
            
        }

        public void calcuateLayout() {
            GanttContentPanel.this.removeAll();
            GanttContentPanel.this.setLayout(new BoxLayout(GanttContentPanel.this, BoxLayout.PAGE_AXIS));

            int yOffset = 0;
            for (ScheduleGroup<Issue> group: GanttPanelRenderer.this.data) {
                JPanel rowPanel = new JPanel();
                rowPanel.setLayout(null);
                
                for (ScheduledItem item: group.getItems()) {
                    JLabel label = new JLabel(item.getTitle());
                    label.setFont(GanttPanelRenderer.this.labelFont);
                    label.setForeground(Color.WHITE);

                    JPanel cellPanel = new JPanel();
                    cellPanel.setBackground(getColor(item));
                    cellPanel.add(label);
                    cellPanel.setToolTipText(item.getTitle());

                    int xOffSet = (int)(GanttRenderer.calculateDifferenceBetween(new Range<>(GanttPanelRenderer.this.dateBounds.getLower(), item.getRange().getLower()), Calendar.DATE) * dayWidth);
                    int width = (int)(GanttRenderer.calculateDifferenceBetween(item.getRange(), Calendar.DATE) * dayWidth);

                    cellPanel.setBounds(xOffSet, yOffset, width, rowHeight);
                    

                    rowPanel.add(cellPanel);
                }
                rowPanel.setBounds(0, yOffset, GanttContentPanel.this.getWidth(), rowHeight);
                this.add(rowPanel);
                this.invalidate();
                yOffset += rowHeight;
            }
            this.doLayout();

            GanttContentPanel.this.invalidate();
            GanttContentPanel.this.revalidate();
        }

        private Color getColor(ScheduledItem item) {
            String key = statusPalette.getColours().get(item.getTitle());
            if (key == null) {
                key = "#999999";
            }
            return Color.decode(key);
        }

        public void setExents() {

            List<Date> dates = new ArrayList<>();
            for (ScheduleGroup<Issue> group: GanttPanelRenderer.this.data) {
                for (ScheduledItem item: group.getItems()) {
                    dates.add(item.getRange().getLower());
                    dates.add(item.getRange().getUpper());
                }
            }

            Collections.sort(dates);
            GanttPanelRenderer.this.dateBounds = new Range<>(dates.get(0), dates.get(dates.size()-1));

            this.calcuateLayout();  
        }

    }

    void recalcalculateLabels() {
        this.rowHeaderComponent.removeAll();
        this.rowHeaderComponent.setLayout(new BoxLayout(this.rowHeaderComponent, BoxLayout.PAGE_AXIS));

       


        if (this.data!=null) {
            for (ScheduleGroup<Issue> group: this.data) {
                JLabel title = new JLabel(group.getTitle());
                title.setFont(labelFont);
                title.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
                title.setHorizontalAlignment(JLabel.CENTER);
                title.setMinimumSize(new Dimension(title.getPreferredSize().width + 10, rowHeight +2));
                title.setPreferredSize(new Dimension(title.getPreferredSize().width + 10, rowHeight +2));
                title.setMaximumSize(new Dimension(title.getMaximumSize().width + 10, rowHeight +2));
                
                this.rowHeaderComponent.add(title);
            }
        }
        this.rowHeaderComponent.invalidate();
        this.rowHeaderComponent.revalidate();



        this.dateHeaderPanel.removeAll();
        this.dateHeaderPanel.setLayout(new BoxLayout(this.dateHeaderPanel, BoxLayout.LINE_AXIS));


        Calendar c = Calendar.getInstance();
        c.setTime(GanttPanelRenderer.this.dateBounds.getLower());

        JLabel title = new JLabel("Key");

        title.setFont(labelFont);
        title.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        title.setHorizontalAlignment(JLabel.CENTER);
        title.setPreferredSize(new Dimension(this.rowHeaderComponent.getPreferredSize().width, rowHeight));
        title.setMaximumSize(new Dimension(this.rowHeaderComponent.getMaximumSize().width, rowHeight));
        // this.dateHeaderPanel.add(title);
        
        while (c.getTime().before(dateBounds.getUpper())) {
            JLabel dateLabel = new JLabel(df.format(c.getTime()));
            dateLabel.setToolTipText(new SimpleDateFormat("dd/MM/yyyy").format(GanttPanelRenderer.this.dateBounds.getLower()));

            
            dateLabel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
            dateLabel.setFont(labelFont);
            dateLabel.setHorizontalAlignment(JLabel.CENTER);
            dateLabel.setPreferredSize(new Dimension(dayWidth, rowHeight));
            dateLabel.setMaximumSize(new Dimension(dayWidth, rowHeight));
            if (c.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY || c.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
                dateLabel.setBackground(this.renderOptions.getWeekendDayColor());
            }
            dateHeaderPanel.add(dateLabel);
            c.add(Calendar.DAY_OF_YEAR, 1);
        }
        this.dateHeaderPanel.invalidate();
        this.dateHeaderPanel.revalidate();
    }


    private class RenderOptions {
		private boolean renderWeekends = true;
		private Color weekendDayColor = Color.decode("#CCCCCC");
		
        public boolean isRenderWeekends() {
			return renderWeekends;
		}
		public void setRenderWeekends(boolean renderWeekends) {
			this.renderWeekends = renderWeekends;
		}
		public Color getWeekendDayColor() {
			return weekendDayColor;
		}
		public void setWeekendDayColor(Color weekendDayColor) {
			this.weekendDayColor = weekendDayColor;
		}
		
	}

}


