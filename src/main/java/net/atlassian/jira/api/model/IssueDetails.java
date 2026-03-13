package net.atlassian.jira.api.model;

import java.util.Date;
import java.util.List;

public class IssueDetails {

	private Date statuscategorychangedate;
	private Object timespent;
	private Project project;
	private Date created;
	private Date updated;
	private Date lastViewed;

	private Object priority;
	private List<String> labels;
	private List<IssueLink> issuelinks;
	private Object assignee;

	private IssueType issuetype;
	private String summary;
	private Object creator;
	private Object reporer;
	private IssueStatus status;

//	private List<Object> attachment;
//	private List<Object> subtasks;
	private Object description;
//	private List<Object> comment;

	public IssueDetails() {

	}

	public IssueStatus getStatus() {
		return status;
	}

	public void setStatus(IssueStatus status) {
		this.status = status;
	}

	public Date getStatuscategorychangedate() {
		return statuscategorychangedate;
	}

	public void setStatuscategorychangedate(Date statuscategorychangedate) {
		this.statuscategorychangedate = statuscategorychangedate;
	}

	public IssueType getIssuetype() {
		return issuetype;
	}

	public void setIssuetype(IssueType issuetype) {
		this.issuetype = issuetype;
	}

	public Object getTimespent() {
		return timespent;
	}

	public void setTimespent(Object timespent) {
		this.timespent = timespent;
	}

	public Project getProject() {
		return project;
	}

	public void setProject(Project project) {
		this.project = project;
	}

	public Date getCreated() {
		return created;
	}

	public void setCreated(Date created) {
		this.created = created;
	}

	public Date getUpdated() {
		return updated;
	}

	public void setUpdated(Date updated) {
		this.updated = updated;
	}

	public Date getLastViewed() {
		return lastViewed;
	}

	public void setLastViewed(Date lastViewed) {
		this.lastViewed = lastViewed;
	}

	public Object getPriority() {
		return priority;
	}

	public void setPriority(Object priority) {
		this.priority = priority;
	}

	public List<String> getLabels() {
		return labels;
	}

	public void setLabels(List<String> labels) {
		this.labels = labels;
	}

	public List<IssueLink> getIssuelinks() {
		return issuelinks;
	}

	public void setIssuelinks(List<IssueLink> issueLinks) {
		this.issuelinks = issueLinks;
	}

	public Object getAssignee() {
		return assignee;
	}

	public void setAssignee(Object assignee) {
		this.assignee = assignee;
	}

	public String getSummary() {
		return summary;
	}

	public void setSummary(String summary) {
		this.summary = summary;
	}

	public Object getCreator() {
		return creator;
	}

	public void setCreator(Object creator) {
		this.creator = creator;
	}

	public Object getReporer() {
		return reporer;
	}

	public void setReporer(Object reporer) {
		this.reporer = reporer;
	}

	public Object getDescription() {
		return description;
	}

	public void setDescription(Object description) {
		this.description = description;
	}

}
