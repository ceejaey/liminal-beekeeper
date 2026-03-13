package uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.imageio.ImageIO;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JScrollPane;

import javafx.collections.FXCollections;
import javafx.collections.ListChangeListener;
import javafx.collections.ObservableList;
import net.atlassian.jira.api.model.Issue;
import uk.co.aduffy.vibeless.liminalbeekeeper.domain.Range;
import uk.co.aduffy.vibeless.liminalbeekeeper.domain.ScheduleGroup;
import uk.co.aduffy.vibeless.liminalbeekeeper.domain.ScheduledItem;
import uk.co.aduffy.vibeless.liminalbeekeeper.util.ObjectLoader;


public class GanttRenderer extends JComponent {

    private ObservableList<ScheduleGroup<Issue>> data = FXCollections.observableArrayList();

	private Palette statusPalette = new Palette();
	int rowHeight = 15;
	private Range<Date> dateBounds;
	Map<ScheduleGroup<Issue>, List<ScheduledItem>> seriesGrouping;
	
	int labelWidth = 0;


	public GanttRenderer() {
		this(FXCollections.observableArrayList());
	}

	public GanttRenderer(ObservableList<ScheduleGroup<Issue>> dataItems) {
		this.data = dataItems;
		
		try {
			this.statusPalette = ObjectLoader.load(new File("/Users/aduffy/Development/ADuffy/Working/JavaWorkspace/gantt/src/main/resources/status-palette.yaml"), Palette.class);
			System.out.println("loaded palette: " + this.statusPalette.getColours().keySet());
		
		} catch (IOException e) {
			e.printStackTrace();
		}

        GanttContentPane contentPane = new GanttContentPane();
        

        this.data.addListener(new ListChangeListener<ScheduleGroup<Issue>>() {
            @Override
            public void onChanged(ListChangeListener.Change<? extends ScheduleGroup<Issue>> c) {
                contentPane.setExents();
                GanttRenderer.this.invalidate();
                GanttRenderer.this.revalidate();
            }
        });

		this.labelFont = new JLabel().getFont().deriveFont(7f);

        JScrollPane pane = new JScrollPane(contentPane);
        pane.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        this.setLayout(new BorderLayout());
        this.add(contentPane, BorderLayout.CENTER);

        
	}
	Font labelFont;
	
	public void saveImage(File target) throws IOException {
		BufferedImage paintImage = new BufferedImage(this.getPreferredSize().width, this.getPreferredSize().height, BufferedImage.TYPE_3BYTE_BGR);

		Graphics2D g = paintImage.createGraphics();
		this.paint(g);
		g.dispose();
		ImageIO.write(paintImage, "PNG", target);
		
	}
	
	
	SimpleDateFormat df = new SimpleDateFormat("dd/MM");

    private RenderOptions renderOptions = new RenderOptions();
	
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
                GanttRenderer.this.seriesGrouping = new HashMap<>();
                GanttRenderer.this.dateBounds = null;
                return;
            }
            
            seriesGrouping = new HashMap<>();
            for (ScheduleGroup<Issue> group: GanttRenderer.this.data) {
                seriesGrouping.put(group, group.getItems());
            }
            
             
            Date lowerBound = data.get(0).getItems().get(0).getRange().getLower();
            Date upperBound = data.get(0).getItems().get(0).getRange().getUpper();
            
            dateBounds = new Range<>(lowerBound, upperBound);
            
            labelWidth = 0;
            for (ScheduleGroup<Issue> group: data) {
                for (ScheduledItem i: group.getItems()) {
                    if (dateBounds.getLower().after(i.getRange().getLower())) {
                        dateBounds.setLower(i.getRange().getLower());
                    }
                    
                    if (dateBounds.getUpper().before(i.getRange().getUpper())) {
                        dateBounds.setUpper(i.getRange().getUpper());
                    }    
                }
            }
            
            for (ScheduleGroup<Issue> series: GanttRenderer.this.seriesGrouping.keySet()) {
                int labelW = this.getFontMetrics(this.getFont()).getStringBounds(series.getTitle(), getGraphics()).getBounds().width;
    
                if (labelW > GanttRenderer.this.labelWidth) {
                    GanttRenderer.this.labelWidth = labelW;
                }
            }
            GanttRenderer.this.labelWidth += 10;// add some padding
            int maxWidth = (int)calculateDifferenceInDays(dateBounds, Calendar.HOUR);
            int totalHeight = 2 + (seriesGrouping.size() * rowHeight) + 2 * seriesGrouping.size();
            
            maxWidth += GanttRenderer.this.labelWidth;
            totalHeight += GanttRenderer.this.rowHeight;
            
            this.setPreferredSize(new Dimension(maxWidth, totalHeight));
            this.setMinimumSize(new Dimension(maxWidth+2, totalHeight));
            this.setSize(maxWidth+2, totalHeight);
            this.invalidate();
            this.revalidate();
    
            System.out.println("Preferred Size: " + this.getPreferredSize().width + "x" + this.getPreferredSize().height);
            System.out.println("Size: " + this.getSize().width + "x" + this.getSize().height);
        }

        public void paintComponent(Graphics g) { 
            if (data == null || GanttRenderer.this.dateBounds == null) {
                return;
            }
            
            // if (seriesGrouping == null) {
            // 	setExents();
            // }
            
            
            FontMetrics fontMetrics = this.getFontMetrics(this.getFont());
            g.clearRect(0, 0, this.getWidth(), this.getHeight());
            g.setColor(Color.WHITE);
            g.fillRect(0, 0, this.getWidth(), this.getHeight());
            
            
            int yOffSet = 2;
            yOffSet += g.getFontMetrics().getHeight();
            

            int gridXOffSet = 1 + GanttRenderer.this.labelWidth;
            
            yOffSet+= 2;
            
            if (GanttRenderer.this.dateBounds != null) {
                for (ScheduleGroup<Issue> series: seriesGrouping.keySet()) {
                    Rectangle2D stringBounds = fontMetrics.getStringBounds(series.getTitle(), getGraphics());
        
                    g.setColor(Color.GRAY);
                    g.fillRect(1, yOffSet, GanttRenderer.this.labelWidth, rowHeight);
                    g.setColor(getForeground());
                    g.setFont(GanttRenderer.this.labelFont);
                    g.drawString(series.getTitle(), 3, (int)(yOffSet + stringBounds.getHeight() - 3));
                    
                    paintScheduleItemRow(g, yOffSet, gridXOffSet, series);
                    yOffSet += rowHeight;
                    yOffSet += 2;
                }
        
                
                if (GanttRenderer.this.getRenderOptions().isRenderWeekends()) {
                    paintWeekendHighlight(g, gridXOffSet);
                }
                yOffSet = 0;
                paintDateAxis(g, yOffSet, gridXOffSet);
            }
        }

        private void paintScheduleItemRow(Graphics g, int yOffSet, int gridXOffSet, ScheduleGroup<Issue> series) {
            for (ScheduledItem item: seriesGrouping.get(series)) {
                int w = calculateWidth(item);
                int xOffSet = gridXOffSet + (int)calculateDifferenceInDays(new Range<>(dateBounds.getLower(), item.getRange().getLower()), Calendar.HOUR);
    
                g.setColor(getColor(item));
                g.fillRect(xOffSet, yOffSet, w, rowHeight);
                g.setColor(Color.DARK_GRAY);
                g.drawRect(xOffSet, yOffSet, w, rowHeight);
                
            }
        }

        int dayWidth = 48;

        private int calculateWidth(ScheduledItem item) {
            return (int)calculateDifferenceInDays(item.getRange(), Calendar.HOUR);
        }

        private void paintDateAxis(Graphics g, int yOffSet, int gridXOffSet) {
            Calendar c = Calendar.getInstance();
            c.setTime(GanttRenderer.this.dateBounds.getLower());
            g.setColor(getForeground());
            
            g.setFont(labelFont);
            
            yOffSet += g.getFontMetrics().getHeight();
            
            
            int x = gridXOffSet;
            int y = yOffSet + (int) g.getFontMetrics().getLineMetrics("24/09", g).getHeight();
            while (c.getTime().before(dateBounds.getUpper())) {
                g.drawString(df.format(c.getTime()),x, yOffSet);
                c.add(Calendar.DAY_OF_YEAR, 1);
                x += dayWidth;
            }
            

            g.setColor(Color.decode("#EEEEEE"));
            g.setColor(new Color(g.getColor().getRed(), g.getColor().getGreen(), g.getColor().getBlue(), 120));

            for (int i=gridXOffSet; i< getWidth(); i+= dayWidth) {
                g.drawLine(i, 0, i, getHeight());
            }
            
            yOffSet += g.getFontMetrics().getHeight();
            g.setColor(Color.LIGHT_GRAY);
            g.drawLine(0, yOffSet, getWidth(), yOffSet);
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
	
	
	
	public static double calculateDifferenceInDays(Range<Date> dateRange, Integer calendarfield) {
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
