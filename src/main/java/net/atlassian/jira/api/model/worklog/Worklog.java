package net.atlassian.jira.api.model.worklog;

import java.util.Date;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import net.atlassian.jira.api.model.User;
import net.atlassian.jira.api.model.adf.AtlassianDocument;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Worklog {

	private String id;
	private String self;
	private User author;
	private User updateAuthor;
	private Date created;
	private Date updated;
	private Date started;
	private String timeSpent;
	private Long timeSpentSeconds;
	private AtlassianDocument comment;
	private String issueId;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getSelf() {
		return self;
	}

	public void setSelf(String self) {
		this.self = self;
	}

	public User getAuthor() {
		return author;
	}

	public void setAuthor(User author) {
		this.author = author;
	}

	public User getUpdateAuthor() {
		return updateAuthor;
	}

	public void setUpdateAuthor(User updateAuthor) {
		this.updateAuthor = updateAuthor;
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

	public Date getStarted() {
		return started;
	}

	public void setStarted(Date started) {
		this.started = started;
	}

	public String getTimeSpent() {
		return timeSpent;
	}

	public void setTimeSpent(String timeSpent) {
		this.timeSpent = timeSpent;
	}

	public Long getTimeSpentSeconds() {
		return timeSpentSeconds;
	}

	public void setTimeSpentSeconds(Long timeSpentSeconds) {
		this.timeSpentSeconds = timeSpentSeconds;
	}

	public AtlassianDocument getComment() {
		return comment;
	}

	public void setComment(AtlassianDocument comment) {
		this.comment = comment;
	}

	public String getIssueId() {
		return issueId;
	}

	public void setIssueId(String issueId) {
		this.issueId = issueId;
	}
}
