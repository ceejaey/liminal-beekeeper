package uk.co.aduffy.devtooling.liminalbeekeeper.application.config;

import uk.co.aduffy.devtooling.liminalbeekeeper.util.ParseUtil;

public class ApplicationConfiguration {

	private JiraConfiguration jira;
	private String cacheFolder = "cache/data/";
	private IssueGrouping issueGroupingMode = IssueGrouping.NONE;
	private String outputFile;
	private String projectFocus;
	private Integer defaultBoardId;
	private boolean singleProject = true;
	private String dateFormat = ParseUtil.DATE_TIME_FORMAT;

	public ApplicationConfiguration() {
	}

	public boolean isSingleProject() {
		return singleProject;
	}

	public void setSingleProject(boolean singleProject) {
		this.singleProject = singleProject;
	}

	public String getProjectFocus() {
		return projectFocus;
	}

	public void setProjectFocus(String projectFocus) {
		this.projectFocus = projectFocus;
	}

	public Integer getDefaultBoardId() {
		return defaultBoardId;
	}

	public void setDefaultBoardId(Integer defaultBoardId) {
		this.defaultBoardId = defaultBoardId;
	}

	public IssueGrouping getIssueGroupingMode() {
		return issueGroupingMode;
	}

	public void setIssueGroupingMode(IssueGrouping issueGroupsBy) {
		this.issueGroupingMode = issueGroupsBy;
	}

	public JiraConfiguration getJira() {
		return jira;
	}

	public void setJira(JiraConfiguration jira) {
		this.jira = jira;
	}

	public String getCacheFolder() {
		return cacheFolder;
	}

	public void setCacheFolder(String cacheFolder) {
		this.cacheFolder = cacheFolder;
	}

	public String getOutputFile() {
		return outputFile;
	}

	public void setOutputFile(String outputFile) {
		this.outputFile = outputFile;
	}

	public String getDateFormat() {
		return dateFormat;
	}

	public void setDateFormat(String dateFormat) {
		this.dateFormat = dateFormat;
	}

	
	

}
