package net.atlassian.jira.api.model;

import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import net.atlassian.jira.api.model.adf.AtlassianDocument;
import net.atlassian.jira.api.model.worklog.WorklogPage;

@JsonIgnoreProperties(ignoreUnknown = true)
public class IssueDetails {

	private Date statuscategorychangedate;
	private Long timespent;
	private Long timeoriginalestimate;
	private Long timeestimate;
	private TimeTracking timetracking;
	private Long aggregatetimespent;
	private Long aggregatetimeoriginalestimate;
	private Long aggregatetimeestimate;

	private Project project;
	private Date created;
	private Date updated;
	private Date lastViewed;
	private Date duedate;
	private Date resolutiondate;

	private Priority priority;
	private List<String> labels;
	private List<IssueLink> issuelinks;
	private User assignee;

	private IssueType issuetype;
	private String summary;
	private User creator;
	@JsonAlias("reporer")
	private User reporter;
	private IssueStatus status;
	private Resolution resolution;

	private IssueRef parent;
	private List<IssueRef> subtasks;
	private IssueRef epicLink;
	private List<Sprint> sprints;
	/** Story points (team uses as person-days); populated from configured custom field. */
	private Double storyPoints;

	private AtlassianDocument description;
	private WorklogPage worklog;

	private List<Version> fixVersions;
	private List<Version> versions;
	private List<Component> components;
	private Progress progress;
	private Progress aggregateprogress;

	public IssueDetails() {
	}

	public Date getStatuscategorychangedate() {
		return statuscategorychangedate;
	}

	public void setStatuscategorychangedate(Date statuscategorychangedate) {
		this.statuscategorychangedate = statuscategorychangedate;
	}

	public Long getTimespent() {
		return timespent;
	}

	public void setTimespent(Long timespent) {
		this.timespent = timespent;
	}

	public Long getTimeoriginalestimate() {
		return timeoriginalestimate;
	}

	public void setTimeoriginalestimate(Long timeoriginalestimate) {
		this.timeoriginalestimate = timeoriginalestimate;
	}

	public Long getTimeestimate() {
		return timeestimate;
	}

	public void setTimeestimate(Long timeestimate) {
		this.timeestimate = timeestimate;
	}

	public TimeTracking getTimetracking() {
		return timetracking;
	}

	public void setTimetracking(TimeTracking timetracking) {
		this.timetracking = timetracking;
	}

	public Long getAggregatetimespent() {
		return aggregatetimespent;
	}

	public void setAggregatetimespent(Long aggregatetimespent) {
		this.aggregatetimespent = aggregatetimespent;
	}

	public Long getAggregatetimeoriginalestimate() {
		return aggregatetimeoriginalestimate;
	}

	public void setAggregatetimeoriginalestimate(Long aggregatetimeoriginalestimate) {
		this.aggregatetimeoriginalestimate = aggregatetimeoriginalestimate;
	}

	public Long getAggregatetimeestimate() {
		return aggregatetimeestimate;
	}

	public void setAggregatetimeestimate(Long aggregatetimeestimate) {
		this.aggregatetimeestimate = aggregatetimeestimate;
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

	public Date getDuedate() {
		return duedate;
	}

	public void setDuedate(Date duedate) {
		this.duedate = duedate;
	}

	public Date getResolutiondate() {
		return resolutiondate;
	}

	public void setResolutiondate(Date resolutiondate) {
		this.resolutiondate = resolutiondate;
	}

	public Priority getPriority() {
		return priority;
	}

	public void setPriority(Priority priority) {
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

	public User getAssignee() {
		return assignee;
	}

	public void setAssignee(User assignee) {
		this.assignee = assignee;
	}

	public IssueType getIssuetype() {
		return issuetype;
	}

	public void setIssuetype(IssueType issuetype) {
		this.issuetype = issuetype;
	}

	public String getSummary() {
		return summary;
	}

	public void setSummary(String summary) {
		this.summary = summary;
	}

	public User getCreator() {
		return creator;
	}

	public void setCreator(User creator) {
		this.creator = creator;
	}

	public User getReporter() {
		return reporter;
	}

	public void setReporter(User reporter) {
		this.reporter = reporter;
	}

	public IssueStatus getStatus() {
		return status;
	}

	public void setStatus(IssueStatus status) {
		this.status = status;
	}

	public Resolution getResolution() {
		return resolution;
	}

	public void setResolution(Resolution resolution) {
		this.resolution = resolution;
	}

	public IssueRef getParent() {
		return parent;
	}

	public void setParent(IssueRef parent) {
		this.parent = parent;
	}

	public List<IssueRef> getSubtasks() {
		return subtasks;
	}

	public void setSubtasks(List<IssueRef> subtasks) {
		this.subtasks = subtasks;
	}

	public IssueRef getEpicLink() {
		return epicLink;
	}

	public void setEpicLink(IssueRef epicLink) {
		this.epicLink = epicLink;
	}

	public List<Sprint> getSprints() {
		return sprints;
	}

	public void setSprints(List<Sprint> sprints) {
		this.sprints = sprints;
	}

	public Double getStoryPoints() {
		return storyPoints;
	}

	public void setStoryPoints(Double storyPoints) {
		this.storyPoints = storyPoints;
	}

	public AtlassianDocument getDescription() {
		return description;
	}

	public void setDescription(AtlassianDocument description) {
		this.description = description;
	}

	public WorklogPage getWorklog() {
		return worklog;
	}

	public void setWorklog(WorklogPage worklog) {
		this.worklog = worklog;
	}

	public List<Version> getFixVersions() {
		return fixVersions;
	}

	public void setFixVersions(List<Version> fixVersions) {
		this.fixVersions = fixVersions;
	}

	public List<Version> getVersions() {
		return versions;
	}

	public void setVersions(List<Version> versions) {
		this.versions = versions;
	}

	public List<Component> getComponents() {
		return components;
	}

	public void setComponents(List<Component> components) {
		this.components = components;
	}

	public Progress getProgress() {
		return progress;
	}

	public void setProgress(Progress progress) {
		this.progress = progress;
	}

	public Progress getAggregateprogress() {
		return aggregateprogress;
	}

	public void setAggregateprogress(Progress aggregateprogress) {
		this.aggregateprogress = aggregateprogress;
	}
}
