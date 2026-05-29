package uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import javax.imageio.ImageIO;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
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
import uk.co.aduffy.vibeless.liminalbeekeeper.util.DateRangeUtil;
import uk.co.aduffy.vibeless.liminalbeekeeper.util.ObjectLoader;


public class GanttRenderer extends JComponent {

    public static final String PROPERTY_VISIBLE_DATE_BOUNDS = "visibleDateBounds";
    public static final String PROPERTY_COLUMN_DENSITY = "columnDensity";

    private ObservableList<ScheduleGroup<Issue>> data = FXCollections.observableArrayList();

	private Palette statusPalette = new Palette();
	int rowHeight = 15;
	private Range<Date> dataExtent = defaultDateBounds();
	private Range<Date> viewportBounds;
	private Range<Date> dateBounds = defaultDateBounds();
	// Map<ScheduleGroup<Issue>, List<ScheduledItem>> seriesGrouping;
	
	SimpleDateFormat df = new SimpleDateFormat("dd/MM/yyyy");
    private RenderOptions renderOptions = new RenderOptions();


	int labelWidth = 0;

    private GanttColumnDensity columnDensity = GanttColumnDensity.MEDIUM;
    int dayWidth = GanttColumnDensity.MEDIUM.getDayWidth();
    private int selectedRowIndex = -1;
    private Consumer<Issue> issueSelectionListener;
    private GanttContentPane contentPane;

    private static Range<Date> defaultDateBounds() {
        return DateRangeUtil.getWeekRangeForWeek(new Date());
    }

	public GanttRenderer() {
		this(FXCollections.observableArrayList());
	}

    private JPanel dateHeaderPanel = new JPanel();
    private JComponent rowHeaderComponent = new JPanel();

	public GanttRenderer(ObservableList<ScheduleGroup<Issue>> dataItems) {
		this.data = dataItems;
		
		try {
			this.statusPalette = ObjectLoader.load(new File("/Users/aduffy/Development/ADuffy/Projects/vibeless/beekeeper/src/main/resources/status-palette.yaml"), Palette.class);
			System.out.println("loaded palette: " + this.statusPalette.getColours().keySet());
		
		} catch (IOException e) {
			e.printStackTrace();
		}

        this.contentPane = new GanttContentPane();
		this.data.addListener(new ListChangeListener<ScheduleGroup<Issue>>() {
            @Override
            public void onChanged(ListChangeListener.Change<? extends ScheduleGroup<Issue>> c) {
                if (selectedRowIndex >= data.size()) {
                    selectedRowIndex = -1;
                }
                refreshLayout();
                GanttRenderer.this.invalidate();
                GanttRenderer.this.revalidate();
            }
        });

        this.contentPane.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = rowIndexAtY(e.getY());
                if (row >= 0 && row < data.size()) {
                    selectRow(row, true);
                }
            }
        });

		this.labelFont = new JLabel().getFont().deriveFont(7f);

        JScrollPane pane = new JScrollPane(contentPane);
        pane.setRowHeaderView(rowHeaderComponent);
        pane.setColumnHeaderView(dateHeaderPanel);
        pane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);

        JLabel dateTitle = new JLabel("Date");
        dateTitle.setFont(labelFont);
        dateTitle.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        dateTitle.setHorizontalAlignment(JLabel.CENTER);
        dateTitle.setMinimumSize(new Dimension(dateTitle.getPreferredSize().width + 10, rowHeight +2));
        dateTitle.setPreferredSize(new Dimension(dateTitle.getPreferredSize().width + 10, rowHeight +2));
        dateTitle.setMaximumSize(new Dimension(dateTitle.getMaximumSize().width + 10, rowHeight +2));
        this.rowHeaderComponent.add(dateTitle);

        pane.setCorner(JScrollPane.UPPER_LEFT_CORNER, dateTitle);


        this.setLayout(new BorderLayout());
        this.add(pane, BorderLayout.CENTER);


        refreshLayout();

        
	}

    public void setViewportBounds(Range<Date> bounds) {
        this.viewportBounds = bounds;
        refreshLayout();
    }

    public Range<Date> getVisibleDateBounds() {
        return dateBounds;
    }

    public Range<Date> getDataExtent() {
        return dataExtent;
    }

    public GanttColumnDensity getColumnDensity() {
        return columnDensity;
    }

    public void setColumnDensity(GanttColumnDensity density) {
        if (density == null || density == columnDensity) {
            return;
        }
        GanttColumnDensity old = columnDensity;
        columnDensity = density;
        dayWidth = density.getDayWidth();
        refreshLayout();
        firePropertyChange(PROPERTY_COLUMN_DENSITY, old, density);
    }

    public void refreshLayout() {
        contentPane.setExents();
        recalcalculateLabels();
        contentPane.repaint();
        firePropertyChange(PROPERTY_VISIBLE_DATE_BOUNDS, null, dateBounds);
    }

    public void setIssueSelectionListener(Consumer<Issue> issueSelectionListener) {
        this.issueSelectionListener = issueSelectionListener;
    }

    public void setSelectedIssue(Issue issue) {
        if (issue == null) {
            selectRow(-1, false);
            return;
        }
        for (int i = 0; i < data.size(); i++) {
            Issue rowIssue = data.get(i).getData();
            if (issue.equals(rowIssue) || issue.getKey().equals(rowIssue.getKey())) {
                selectRow(i, false);
                return;
            }
        }
        selectRow(-1, false);
    }

    private void selectRow(int row, boolean notifyListener) {
        selectedRowIndex = row;
        contentPane.repaint();
        rowHeaderComponent.repaint();
        if (notifyListener && issueSelectionListener != null) {
            Issue issue = row >= 0 && row < data.size() ? data.get(row).getData() : null;
            issueSelectionListener.accept(issue);
        }
    }

    private int rowIndexAtY(int y) {
        if (data.isEmpty()) {
            return -1;
        }
        int rowStride = rowHeight + 2;
        return y / rowStride;
    }

	Font labelFont;

    void recalcalculateLabels() {
        this.rowHeaderComponent.removeAll();
        this.rowHeaderComponent.setLayout(new BoxLayout(this.rowHeaderComponent, BoxLayout.PAGE_AXIS));

       


        if (this.data!=null) {
            for (int row = 0; row < this.data.size(); row++) {
                ScheduleGroup<Issue> group = this.data.get(row);
                JLabel title = new JLabel(group.getTitle());
                title.setFont(labelFont);
                title.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
                title.setHorizontalAlignment(JLabel.CENTER);
                title.setMinimumSize(new Dimension(title.getPreferredSize().width + 10, rowHeight +2));
                title.setPreferredSize(new Dimension(title.getPreferredSize().width + 10, rowHeight +2));
                title.setMaximumSize(new Dimension(title.getMaximumSize().width + 10, rowHeight +2));
                if (row == selectedRowIndex) {
                    title.setBackground(new Color(184, 207, 229));
                    title.setOpaque(true);
                }
                this.rowHeaderComponent.add(title);
            }
        }
        this.rowHeaderComponent.invalidate();
        this.rowHeaderComponent.revalidate();



        this.dateHeaderPanel.removeAll();
        this.dateHeaderPanel.setLayout(new BoxLayout(this.dateHeaderPanel, BoxLayout.LINE_AXIS));

        if (GanttRenderer.this.dateBounds == null) {
            return;
        }

        Calendar c = Calendar.getInstance();
        c.setTime(GanttRenderer.this.dateBounds.getLower());

        JLabel title = new JLabel("Key");

        title.setFont(labelFont);
        title.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
        title.setHorizontalAlignment(JLabel.CENTER);
        title.setPreferredSize(new Dimension(this.rowHeaderComponent.getPreferredSize().width, rowHeight));
        title.setMaximumSize(new Dimension(this.rowHeaderComponent.getMaximumSize().width, rowHeight));
        // this.dateHeaderPanel.add(title);
        
        while (c.getTime().before(dateBounds.getUpper())) {
            JLabel dateLabel = new JLabel(df.format(c.getTime()));
            dateLabel.setToolTipText(new SimpleDateFormat("dd/MM/yyyy").format(GanttRenderer.this.dateBounds.getLower()));

            
            dateLabel.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY));
            dateLabel.setFont(labelFont);
            dateLabel.setHorizontalAlignment(JLabel.CENTER);
            dateLabel.setPreferredSize(new Dimension(dayWidth, rowHeight));
            dateLabel.setMaximumSize(new Dimension(dayWidth, rowHeight));
            if (c.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY || c.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY) {
                dateLabel.setBackground(this.getRenderOptions().getWeekendDayColor());
            }
            dateHeaderPanel.add(dateLabel);
            c.add(Calendar.DAY_OF_YEAR, 1);
        }
        this.dateHeaderPanel.invalidate();
        this.dateHeaderPanel.revalidate();
    }
	
	public void saveImage(File target) throws IOException {
		BufferedImage paintImage = new BufferedImage(this.getPreferredSize().width, this.getPreferredSize().height, BufferedImage.TYPE_3BYTE_BGR);

		Graphics2D g = paintImage.createGraphics();
		this.paint(g);
		g.dispose();
		ImageIO.write(paintImage, "PNG", target);
		
	}
	
	
	
	public RenderOptions getRenderOptions() {
		return renderOptions;
	}

	public void setRenderOptions(RenderOptions renderOptions) {
		this.renderOptions = renderOptions;
	}

	private Color getColor(ScheduledItem item) {
		String key = this.statusPalette.getColours().get(item.getTitle());
		if (key == null) {
			key = "#999999";
		}
		return Color.decode(key);
	}
	
	

    class GanttContentPane extends JComponent {

        public void setExents() {
            if (GanttRenderer.this.data == null || GanttRenderer.this.data.isEmpty()) {
                GanttRenderer.this.dataExtent = defaultDateBounds();
                GanttRenderer.this.dateBounds = GanttRenderer.this.dataExtent;
                applyContentSize(GanttRenderer.this.dateBounds, 0);
                return;
            }

            GanttRenderer.this.dataExtent = computeDataExtent();
            Range<Date> resolved = DateRangeUtil.resolveVisibleBounds(
                    GanttRenderer.this.dataExtent, GanttRenderer.this.viewportBounds);
            GanttRenderer.this.dateBounds = DateRangeUtil.toDayRange(resolved);

            labelWidth = 0;
            for (ScheduleGroup<Issue> series : GanttRenderer.this.data) {
                int labelW = this.getFontMetrics(this.getFont()).getStringBounds(series.getTitle(), getGraphics()).getBounds().width;
                if (labelW > GanttRenderer.this.labelWidth) {
                    GanttRenderer.this.labelWidth = labelW;
                }
            }
            GanttRenderer.this.labelWidth += 10;
            applyContentSize(GanttRenderer.this.dateBounds, GanttRenderer.this.data.size());
        }

        private void applyContentSize(Range<Date> visibleBounds, int rowCount) {
            int dayLabelCount = countDayLabels(visibleBounds);
            int timelineWidth = dayLabelCount * dayWidth;
            int totalHeight = rowCount == 0
                    ? GanttRenderer.this.rowHeight + 4
                    : 2 + (rowCount * rowHeight) + 2 * rowCount + GanttRenderer.this.rowHeight;

            this.setPreferredSize(new Dimension(timelineWidth, totalHeight));
            this.setMinimumSize(new Dimension(timelineWidth, totalHeight));
            this.setSize(timelineWidth, totalHeight);
            this.invalidate();
            this.revalidate();
        }

        private int countDayLabels(Range<Date> bounds) {
            if (bounds == null || bounds.getLower() == null || bounds.getUpper() == null) {
                return 0;
            }
            Calendar c = Calendar.getInstance();
            c.setTime(bounds.getLower());
            int count = 0;
            while (c.getTime().before(bounds.getUpper())) {
                count++;
                c.add(Calendar.DAY_OF_YEAR, 1);
            }
            return count;
        }

        private Range<Date> computeDataExtent() {
            Date lowerBound = null;
            Date upperBound = null;
            for (ScheduleGroup<Issue> group : data) {
                if (group.getItems() == null) {
                    continue;
                }
                for (ScheduledItem item : group.getItems()) {
                    if (item.getRange() == null || item.getRange().getLower() == null || item.getRange().getUpper() == null) {
                        continue;
                    }
                    if (lowerBound == null || item.getRange().getLower().before(lowerBound)) {
                        lowerBound = item.getRange().getLower();
                    }
                    if (upperBound == null || item.getRange().getUpper().after(upperBound)) {
                        upperBound = item.getRange().getUpper();
                    }
                }
            }
            if (lowerBound == null || upperBound == null) {
                return defaultDateBounds();
            }
            return new Range<>(lowerBound, upperBound);
        }

        public void paintComponent(Graphics g) { 
            if (data == null || GanttRenderer.this.dateBounds == null) {
                return;
            }

            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            
            g2.clearRect(0, 0, this.getWidth(), this.getHeight());
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, this.getWidth(), this.getHeight());
            
            
            int yOffSet = 0;
            int gridXOffSet = 1;
            if (GanttRenderer.this.dateBounds != null) {
                int rowIndex = 0;
                for (ScheduleGroup<Issue> series: GanttRenderer.this.data) {
                    if (rowIndex == selectedRowIndex) {
                        g2.setColor(new Color(184, 207, 229, 90));
                        g2.fillRect(gridXOffSet, yOffSet, getWidth() - gridXOffSet, rowHeight);
                    }
                    paintScheduleItemRow(g2, yOffSet, gridXOffSet, series);
                    yOffSet += rowHeight;
                    yOffSet += 2;
                    rowIndex++;
                }
        
                
                if (GanttRenderer.this.getRenderOptions().isRenderWeekends()) {
                    paintWeekendHighlight(g2, gridXOffSet);
                }
                yOffSet = 0;
                paintDateAxis(g2, yOffSet, gridXOffSet);
            }
        }

        private void paintScheduleItemRow(Graphics g, int yOffSet, int gridXOffSet, ScheduleGroup<Issue> series) {
            Graphics2D g2 = (Graphics2D) g;
            for (ScheduledItem item: series.getItems()) {
                Range<Date> clipped = DateRangeUtil.clipToBounds(item.getRange(), dateBounds);
                if (clipped == null) {
                    continue;
                }
                int w = calculateWidth(clipped);
                Date gridOrigin = DateRangeUtil.startOfDay(dateBounds.getLower());
                double dayFraction = calculateDifferenceBetween(
                        new Range<>(gridOrigin, clipped.getLower()), Calendar.DATE);
                int xOffSet = gridXOffSet + (int) (dayFraction * dayWidth);

                Color base = getColor(item);
                Color top = base.brighter();
                Color bottom = base.darker();

                GradientPaint gp = new GradientPaint(
                        xOffSet, yOffSet, top,
                        xOffSet, yOffSet + rowHeight, bottom);
                java.awt.Paint previousPaint = g2.getPaint();
                g2.setPaint(gp);
                g2.fillRect(xOffSet, yOffSet, w, rowHeight);
                g2.setPaint(previousPaint);

                g2.setColor(new Color(0, 0, 0, 120));
                g2.drawRect(xOffSet, yOffSet, w, rowHeight);

                // System.out.println("Painting Item: " + item.getTitle() + " at " + xOffSet + " - " + (xOffSet + w) + " with width " + w);
                
            }
        }


        private int calculateWidth(Range<Date> range) {
            return (int) (calculateDifferenceBetween(range, Calendar.DATE) * dayWidth);
        }

        private void paintDateAxis(Graphics g, int yOffSet, int gridXOffSet) {
            Calendar c = Calendar.getInstance();
            c.setTime(GanttRenderer.this.dateBounds.getLower());
            g.setColor(getForeground());
            
            g.setColor(Color.decode("#EEEEEE"));
            g.setColor(new Color(g.getColor().getRed(), g.getColor().getGreen(), g.getColor().getBlue(), 120));

            for (int i=gridXOffSet; i< getWidth(); i+= dayWidth) {
                g.drawLine(i, 0, i, getHeight());
            }
        }

        private void paintWeekendHighlight(Graphics g, int gridXOffSet) {
            g.setColor(GanttRenderer.this.getRenderOptions().getWeekendDayColor());
            g.setColor(new Color(g.getColor().getRed(), g.getColor().getGreen(), g.getColor().getBlue(), 120));

            Calendar c = Calendar.getInstance();
            c.setTime(GanttRenderer.this.dateBounds.getLower());
            int x = gridXOffSet;
            while (c.getTime().before(dateBounds.getUpper())) {
                boolean weekend = c.get(Calendar.DAY_OF_WEEK) == Calendar.SATURDAY || c.get(Calendar.DAY_OF_WEEK) == Calendar.SUNDAY;
                if (weekend) {
                    g.fillRect(x, 0, dayWidth-1, getHeight());
                }
                c.add(Calendar.DAY_OF_YEAR, 1);
                x += dayWidth;
                
            }
            
            
        }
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
	
	
	
	public static double calculateDifferenceBetween(Range<Date> dateRange, Integer calendarfield) {
		// Creates two calendars instances
		Calendar cal1 = Calendar.getInstance();
		Calendar cal2 = Calendar.getInstance();

		// Set the date for both of the calendar instance
		cal1.setTime(dateRange.getLower());
		cal2.setTime(dateRange.getUpper());

		// Get the represented date in milliseconds
		long milis1 = cal1.getTimeInMillis();
		long milis2 = cal2.getTimeInMillis();

		// Calculate difference in milliseconds
		double diff = milis2 - (double)milis1;
		
		double returnValue = -1;
		switch (calendarfield) {
			case Calendar.MILLISECOND:
				returnValue = diff;
				break;
			case Calendar.SECOND:
				returnValue = diff / 1000;
				break;
			case Calendar.MINUTE:
				returnValue = diff / (60 * 1000);
				break;
			case Calendar.HOUR:
				returnValue = (diff / (60 * 60 * 1000));
				break;
			case Calendar.DATE:
				returnValue = diff / (24 * 60 * 60 * 1000);
				break;
			case Calendar.DAY_OF_YEAR:
				returnValue = diff / (24 * 60 * 60 * 1000);
				break;
			case Calendar.DAY_OF_WEEK:
				returnValue = diff / (24 * 60 * 60 * 1000);
				break;
	
			default:
				throw new IllegalArgumentException(
						"Field specified is not member of calendar field");
		}

		return returnValue;
	}

}
