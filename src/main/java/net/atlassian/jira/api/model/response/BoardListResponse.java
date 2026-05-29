package net.atlassian.jira.api.model.response;

import java.util.List;

import net.atlassian.jira.api.model.Board;

public class BoardListResponse {

    private int maxResults;
    private int startAt;
    private int total;
    private boolean isLast;
    private List<Board> values;

    public int getMaxResults() {
        return maxResults;
    }

    public void setMaxResults(int maxResults) {
        this.maxResults = maxResults;
    }

    public int getStartAt() {
        return startAt;
    }

    public void setStartAt(int startAt) {
        this.startAt = startAt;
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public boolean isLast() {
        return isLast;
    }

    public void setLast(boolean isLast) {
        this.isLast = isLast;
    }

    public List<Board> getValues() {
        return values;
    }

    public void setValues(List<Board> values) {
        this.values = values;
    }
}
