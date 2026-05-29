package uk.co.aduffy.vibeless.liminalbeekeeper.service.atlassian.jira;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;

import org.slf4j.LoggerFactory;

import com.google.gson.Gson;

import net.atlassian.jira.api.model.Issue;
import net.atlassian.jira.api.model.JiraGson;
import uk.co.aduffy.vibeless.liminalbeekeeper.application.CacheManager;
import uk.co.aduffy.vibeless.liminalbeekeeper.application.config.ApplicationProperties;
import uk.co.aduffy.vibeless.liminalbeekeeper.application.config.JiraConfiguration;
import uk.co.aduffy.vibeless.liminalbeekeeper.service.HTTPClient;

public class IssueService {
    
	private JiraConfiguration config;
	
	public IssueService(JiraConfiguration config) {
		this.config = config;
	}
	
	public JiraConfiguration getConfig() {
		return this.config;
	}

	public Issue getIssue(String issueId) throws IOException {
		String url = getConfig().getBaseUrl() + "/rest/api/3/issue/" + issueId+"?fields=*all";//"summary,status,issuelinks";
		LoggerFactory.getLogger(JiraSearchService.class).info("Calling: {}", url);
		
		HttpURLConnection response = new HTTPClient(getConfig()).getConnection(url);
		if (HttpURLConnection.HTTP_OK == response.getResponseCode()) {
			Gson g = JiraGson.createBuilder().setPrettyPrinting().create();
			
			StringBuilder responseBody = new StringBuilder();
			try (BufferedReader br = new BufferedReader(new InputStreamReader(response.getInputStream()))) {
				String line = null;
				while ((line = br.readLine()) != null) {
					responseBody.append(line);
				}
//				IssueBroker.cacheIssue(issueId, responseBody.toString());
				
				Issue page = g.fromJson(responseBody.toString(), Issue.class);
				//System.out.println(g.toJson(page));
				return page;
			}
		}
		return null;
	}

    public static Issue fetchIssueHistory(String ticketId) throws IOException {
		return fetchIssueHistoryCached(ticketId);
	}

	public static Issue fetchIssueHistoryCached(String ticketId) throws IOException {
		CacheManager cache = CacheManager.getInstance();
		String cacheKey = "issue_" + ticketId;

		// Try loading from cache first
		if (cache.exists(cacheKey)) {
			try {
				return cache.get(cacheKey, Issue.class);
			} catch (CacheManager.CacheAccessException e) {
				System.err.println("Warning: Failed to load cache for " + ticketId + ": " + e.getMessage());
				// fall through to live fetch
			}
		}

		// Fall back to API call
		String url = ApplicationProperties.CONFIG.getJira().getBaseUrl() + "/rest/api/3/issue/" + ticketId + "?expand=changelog";
		System.out.println("Fetching: " + url);

		HttpURLConnection response = new HTTPClient(ApplicationProperties.CONFIG.getJira()).getConnection(url);
		if (HttpURLConnection.HTTP_OK == response.getResponseCode()) {
			Gson g = JiraGson.createBuilder().setPrettyPrinting().create();

			StringBuilder responseBody = new StringBuilder();
			try (BufferedReader br = new BufferedReader(new InputStreamReader(response.getInputStream()))) {
				String line;
				while ((line = br.readLine()) != null) {
					responseBody.append(line);
				}

				Issue issue = g.fromJson(responseBody.toString(), Issue.class);

				// Cache the result for future use
				try {
					cache.cache(cacheKey, issue);
				} catch (IOException cacheEx) {
					System.err.println("Warning: Failed to cache issue " + ticketId + ": " + cacheEx.getMessage());
				}

				return issue;
			}
		}

		return null;
	}


	public static Issue fetchIssueHistoryOriginal(String ticketId) throws IOException {
		String url =  ApplicationProperties.CONFIG.getJira().getBaseUrl() + "/rest/api/3/issue/"+ticketId+"?expand=changelog";
		System.out.println("Fetching: " + url);
		HttpURLConnection response = new HTTPClient(ApplicationProperties.CONFIG.getJira()).getConnection(url);
		if (HttpURLConnection.HTTP_OK == response.getResponseCode()) {
			Gson g = JiraGson.createBuilder().setPrettyPrinting().create();

			StringBuilder responseBody = new StringBuilder();
			try (BufferedReader br = new BufferedReader(new InputStreamReader(response.getInputStream()))) {
				String line;
				while ((line = br.readLine()) != null) {
					responseBody.append(line);
				}
				return g.fromJson(responseBody.toString(), Issue.class);
			}
		}
		return null;
	}

}
