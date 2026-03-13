package uk.co.aduffy.vibeless.liminalbeekeeper.application.config;

public class JiraConfiguration {

	private String baseUrl;
	private String user;
	private String apiToken;
	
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
	
}
