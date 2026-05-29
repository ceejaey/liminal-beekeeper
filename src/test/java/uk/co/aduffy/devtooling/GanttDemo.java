package uk.co.aduffy.devtooling;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;

import javax.swing.JFrame;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import net.atlassian.jira.api.model.Issue;
import uk.co.aduffy.devtooling.liminalbeekeeper.domain.Range;
import uk.co.aduffy.devtooling.liminalbeekeeper.domain.ScheduleGroup;
import uk.co.aduffy.devtooling.liminalbeekeeper.domain.ScheduledItem;
import uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.component.gantt.GanttPanelRenderer;
import uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.component.gantt.GanttRenderer;

public class GanttDemo {
    
    public static void main(String[] args) throws ParseException {

        JFrame frame = new JFrame("Hello Beekeeper");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        ObservableList<ScheduleGroup<Issue>> items = FXCollections.observableArrayList();

        SimpleDateFormat df = new SimpleDateFormat("yyyy-MM-dd HH:mm");

        ScheduleGroup<Issue> group = new ScheduleGroup<>();
        group.setTitle("Issue 1");
        group.setItems(Arrays.asList(
            new ScheduledItem("To Do", new Range<>(df.parse("2026-03-01 00:00"), df.parse("2026-03-01 23:59"))),
            new ScheduledItem("In Progress", new Range<>(df.parse("2026-03-02 00:00"), df.parse("2026-03-02 23:59"))),
            new ScheduledItem("Functional", new Range<>(df.parse("2026-03-03 00:00"), df.parse("2026-03-04 23:59"))),
            new ScheduledItem("Done", new Range<>(df.parse("2026-03-05 00:00"), df.parse("2026-03-05 23:59")))
        ));
        Issue i = new Issue();
        i.setKey("1234567890");
        i.setKey("KEY-1");
        group.setData(i);
        items.add(group);


        ScheduleGroup<Issue> group2 = new ScheduleGroup<>();
        group2.setTitle("Issue 2");
        group2.setItems(Arrays.asList(
            new ScheduledItem("To Do", new Range<>(df.parse("2026-03-02 00:00"), df.parse("2026-03-02 23:59"))),
            new ScheduledItem("In Progress", new Range<>(df.parse("2026-03-03 00:00"), df.parse("2026-03-03 23:59")))
        ));
        Issue i2 = new Issue();
        i2.setKey("1234567890");
        i2.setKey("KEY-2");
        group2.setData(i2);
        items.add(group2);
        

        frame.getContentPane().add(new GanttPanelRenderer(items));

        // Set frame size and make it visible
        // frame.setSize(300, 200);
        frame.pack();
        frame.setLocationRelativeTo(null); // center on screen
        frame.setVisible(true);

    }


}
