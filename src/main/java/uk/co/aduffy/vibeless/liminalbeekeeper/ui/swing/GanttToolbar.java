package uk.co.aduffy.vibeless.liminalbeekeeper.ui.swing;

import java.awt.FlowLayout;
import java.text.SimpleDateFormat;
import java.util.Date;

import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import net.atlassian.jira.api.model.Sprint;
import uk.co.aduffy.vibeless.liminalbeekeeper.domain.Range;
import uk.co.aduffy.vibeless.liminalbeekeeper.util.DateRangeUtil;

/**
 * Controls above the Gantt chart: timeline mode and visible date-range display.
 */
public class GanttToolbar extends JPanel {

    private static final String DATE_PATTERN = "dd/MM/yyyy";

    private final GanttRenderer ganttRenderer;
    private final JCheckBox fullTimelineCheckBox = new JCheckBox("Full timeline");
    private final JLabel rangeLabel = new JLabel(" ");
    private final SimpleDateFormat dateFormat = new SimpleDateFormat(DATE_PATTERN);

    private Sprint sprintContext;

    public GanttToolbar(GanttRenderer ganttRenderer) {
        super(new FlowLayout(FlowLayout.LEFT, 8, 2));
        this.ganttRenderer = ganttRenderer;

        fullTimelineCheckBox.addActionListener(e -> applyViewport());
        ganttRenderer.addPropertyChangeListener(
                GanttRenderer.PROPERTY_VISIBLE_DATE_BOUNDS,
                e -> updateRangeLabel());

        add(fullTimelineCheckBox);
        add(rangeLabel);
        updateRangeLabel();
    }

    public void setSprintContext(Sprint sprint) {
        this.sprintContext = sprint;
        boolean hasSprintDates = hasSprintDates();
        fullTimelineCheckBox.setEnabled(hasSprintDates);
        if (!hasSprintDates) {
            fullTimelineCheckBox.setSelected(true);
        }
        applyViewport();
    }

    private void applyViewport() {
        if (fullTimelineCheckBox.isSelected() || !hasSprintDates()) {
            ganttRenderer.setViewportBounds(null);
        } else {
            ganttRenderer.setViewportBounds(
                    DateRangeUtil.toDayRange(sprintContext.getStartDate(), sprintContext.getEndDate()));
        }
        updateRangeLabel();
    }

    private boolean hasSprintDates() {
        return sprintContext != null
                && sprintContext.getStartDate() != null
                && sprintContext.getEndDate() != null;
    }

    private void updateRangeLabel() {
        Range<Date> visible = ganttRenderer.getVisibleDateBounds();
        if (visible == null || visible.getLower() == null || visible.getUpper() == null) {
            rangeLabel.setText("Showing: —");
            rangeLabel.setToolTipText(null);
            return;
        }
        rangeLabel.setText(String.format(
                "Showing: %s – %s",
                dateFormat.format(visible.getLower()),
                dateFormat.format(visible.getUpper())));

        Range<Date> dataExtent = ganttRenderer.getDataExtent();
        if (dataExtent != null && dataExtent.getLower() != null && dataExtent.getUpper() != null
                && !visible.equals(dataExtent)) {
            rangeLabel.setToolTipText(String.format(
                    "Full data: %s – %s",
                    dateFormat.format(dataExtent.getLower()),
                    dateFormat.format(dataExtent.getUpper())));
        } else {
            rangeLabel.setToolTipText(null);
        }
    }
}
