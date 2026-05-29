package uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.component.gantt;

/**
 * Preset widths for each day column on the Gantt timeline.
 */
public enum GanttColumnDensity {

    SLIM(28, "Slim", "Compact columns for reviewing several weeks at once"),
    MEDIUM(100, "Medium", "Balanced columns for a typical two-week sprint block"),
    WIDE(240, "Wide", "Wide columns for day-level detail across a two-week period");

    private final int dayWidth;
    private final String label;
    private final String description;

    GanttColumnDensity(int dayWidth, String label, String description) {
        this.dayWidth = dayWidth;
        this.label = label;
        this.description = description;
    }

    public int getDayWidth() {
        return dayWidth;
    }

    public String getLabel() {
        return label;
    }

    public String getDescription() {
        return description;
    }
}
