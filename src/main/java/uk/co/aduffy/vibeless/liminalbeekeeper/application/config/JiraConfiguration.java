package uk.co.aduffy.vibeless.liminalbeekeeper.application.config;

public class JiraConfiguration {

	private String baseUrl;
	private String user;
	private String apiToken;
	/** Jira custom field id for Epic Link (instance-specific). */
	private String epicLinkFieldId = "customfield_10014";
	/** Jira custom field id for Sprint (instance-specific). */
	private String sprintFieldId = "customfield_10020";
	
	public JiraConfiguration() {
	}
	
	public String getBaseUrl() {
		return baseUrl;
	}
	public void setBaseUrl(String baseUrl) {
		this.baseUrl = baseUrl;
	}
	public String getUser() {
		return user;
	}
	public void setUser(String user) {
		this.user = user;
	}
	public String getApiToken() {
		return apiToken;
	}
	public void setApiToken(String apiToken) {
		this.apiToken = apiToken;
	}

	public String getEpicLinkFieldId() {
		return epicLinkFieldId;
	}

	public void setEpicLinkFieldId(String epicLinkFieldId) {
		this.epicLinkFieldId = epicLinkFieldId;
	}

	public String getSprintFieldId() {
		return sprintFieldId;
	}

	public void setSprintFieldId(String sprintFieldId) {
		this.sprintFieldId = sprintFieldId;
	}
}
