package net.atlassian.jira.api.model.changelog;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class IssueChangeLog {

	private Integer startAt;
	private Integer maxResults;
	private Integer total;
	private List<ChangeLog> histories;

	public Integer getStartAt() {
		return startAt;
	}

	public void setStartAt(Integer startAt) {
		this.startAt = startAt;
	}

	public Integer getMaxResults() {
		return maxResults;
	}

	public void setMaxResults(Integer maxResults) {
		this.maxResults = maxResults;
	}

	public Integer getTotal() {
		return total;
	}

	public void setTotal(Integer total) {
		this.total = total;
	}

	public List<ChangeLog> getHistories() {
		return histories;
	}

	public void setHistories(List<ChangeLog> histories) {
		this.histories = histories;
	}

}
