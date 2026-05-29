package net.atlassian.jira.api.model;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class IssueSearchResults {

	private String expand;// ": "names,schema",
	private Integer startAt;// ": 0,
	private Integer maxResults;// ": 50,
	private Integer total;// ": 1,
	private List<Issue> issues;// ":
	/**
	 * Indicates whether the current page is the last page in the result set.
	 * Field provided by Jira's enhanced JQL search (/rest/api/3/search/jql).
	 */
	private Boolean isLast;
	/**
	 * Token used by Jira's enhanced JQL search (/rest/api/3/search/jql) to fetch
	 * the next page of results.
	 */
	private String nextPageToken;

	public String getExpand() {
		return expand;
	}

	public void setExpand(String expand) {
		this.expand = expand;
	}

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

	public List<Issue> getIssues() {
		return issues;
	}

	public void setIssues(List<Issue> issues) {
		this.issues = issues;
	}

	public Boolean getIsLast() {
		return isLast;
	}

	public void setIsLast(Boolean isLast) {
		this.isLast = isLast;
	}

	public String getNextPageToken() {
		return nextPageToken;
	}

	public void setNextPageToken(String nextPageToken) {
		this.nextPageToken = nextPageToken;
	}

}
