package uk.co.aduffy.devtooling.liminalbeekeeper.domain;

import java.util.Date;

public class ScheduledItem {
 
    private String title;
    private Range<Date> range;

    public ScheduledItem() {
    }
    
    public ScheduledItem(String title, Range<Date> range) {
        this.title = title;
        this.range = range;
    }
    public String getTitle() {
        return title;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public Range<Date> getRange() {
        return range;
    }
    public void setRange(Range<Date> range) {
        this.range = range;
    }

    

}
