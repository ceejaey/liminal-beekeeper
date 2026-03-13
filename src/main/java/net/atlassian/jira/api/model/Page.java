package net.atlassian.jira.api.model;

import java.util.List;

public class Page<T> {

	private String self;// ":
						// "https://your-domain.atlassian.net/rest/api/3/project/search?startAt=0&maxResults=2",
	private String nextPage;// ":
							// "https://your-domain.atlassian.net/rest/api/3/project/search?startAt=2&maxResults=2",
	private Integer maxResults;// ": 2,
	private Integer startAt;// ": 0,
	private Integer total;// ": 7,
	private boolean isLast = false;// ": false,

	private List<T> values;

	public Page() {

	}

	public String getSelf() {
		return self;
	}

	public void setSelf(String self) {
		this.self = self;
	}

	public String getNextPage() {
		return nextPage;
	}

	public void setNextPage(String nextPage) {
		this.nextPage = nextPage;
	}

	public Integer getMaxResults() {
		return maxResults;
	}

	public void setMaxResults(Integer maxResults) {
		this.maxResults = maxResults;
	}

	public Integer getStartAt() {
		return startAt;
	}

	public void setStartAt(Integer startAt) {
		this.startAt = startAt;
	}

	public Integer getTotal() {
		return total;
	}

	public void setTotal(Integer total) {
		this.total = total;
	}

	public boolean isLast() {
		return isLast;
	}

	public void setLast(boolean isLast) {
		this.isLast = isLast;
	}

	public List<T> getValues() {
		return values;
	}

	public void setValues(List<T> values) {
		this.values = values;
	}

}
