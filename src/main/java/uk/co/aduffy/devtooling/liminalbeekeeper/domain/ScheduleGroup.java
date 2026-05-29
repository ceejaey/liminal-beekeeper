package uk.co.aduffy.devtooling.liminalbeekeeper.domain;

import java.util.List;

public class ScheduleGroup<T> {
    
    private String title;
    private List<ScheduledItem> items;
    private T data;
    public T getData() {
        return data;
    }
    public void setData(T data) {
        this.data = data;
    }
    public String getTitle() {
        return title;
    }
    public List<ScheduledItem> getItems() {
        return items;
    }
    public void setTitle(String title) {
        this.title = title;
    }
    public void setItems(List<ScheduledItem> items) {
        this.items = items;
    }  
    
}
