package net.atlassian.jira.api.model;

public class IssueLink {

	private Integer id;
	private String self;
	private IssueLinkType type;
	private IssueLinkSummary outwardIssue;
	private IssueLinkSummary inwardIssue;

	public Integer getId() {
		return id;
	}

	public void setId(Integer id) {
		this.id = id;
	}

	public String getSelf() {
		return self;
	}

	public void setSelf(String self) {
		this.self = self;
	}

	public IssueLinkType getType() {
		return type;
	}

	public void setType(IssueLinkType type) {
		this.type = type;
	}

	public IssueLinkSummary getOutwardIssue() {
		return outwardIssue;
	}

	public void setOutwardIssue(IssueLinkSummary outwardIssue) {
		this.outwardIssue = outwardIssue;
	}

	public IssueLinkSummary getInwardIssue() {
		return inwardIssue;
	}

	public void setInwardIssue(IssueLinkSummary inwardIssue) {
		this.inwardIssue = inwardIssue;
	}

}
