package uk.co.aduffy.vibeless.liminalbeekeeper.service.atlassian.jira;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.LoggerFactory;

import com.google.gson.Gson;

import net.atlassian.jira.api.model.Issue;
import net.atlassian.jira.api.model.IssueSearchResults;
import net.atlassian.jira.api.model.JiraGson;
import uk.co.aduffy.vibeless.liminalbeekeeper.application.config.JiraConfiguration;
import uk.co.aduffy.vibeless.liminalbeekeeper.service.HTTPClient;

public class JiraSearchService {

	private JiraConfiguration config;
	
	public JiraSearchService(JiraConfiguration config) {
		this.config = config;
	}
	
	public JiraConfiguration getConfig() {
		return this.config;
	}
	
	public IssueSearchResults search(String jql) throws IOException {
		//TOOD:A2D: add in actual pagination
		String url = getConfig().getBaseUrl() + "/rest/api/3/search";
		url += "?jql=" + URLEncoder.encode(jql, Charset.defaultCharset());
		url += "&maxResults=200";
		LoggerFactory.getLogger(JiraSearchService.class).info("Calling: {}", url);		
		
		return fetchPage(url);
	}
	
	public IssueSearchResults search(String jql, Integer start) throws IOException {
		String url = getConfig().getBaseUrl() + "/rest/api/3/search";
		url += "?jql=" + URLEncoder.encode(jql, Charset.defaultCharset());
		url += "&maxResults=100";
		url += "&startAt=" + start;
		
		LoggerFactory.getLogger(JiraSearchService.class).info("Calling: {}", url);
		return fetchPage(url);
	}
	
	public List<Issue> getAllResultsFor(String jql) throws IOException {
		String url = getConfig().getBaseUrl() + "/rest/api/3/search";
		
		url += "?jql=" + URLEncoder.encode(jql, Charset.defaultCharset());
		url += "&maxResults=100";
		
		LoggerFactory.getLogger(JiraSearchService.class).info("Calling: {}", url);
		
		IssueSearchResults response = fetchPage(url);
		List<Issue> results = processPaginationResults(jql, response);
		return results;
	}
	
	public List<Issue> getAllResultsForProject(String projectId) throws IOException {
		return getAllResultsFor("project = " + projectId);
	}
	
	
	public List<String> fetchAllIssueKeysInProject(String projectId) throws IOException {
		List<Issue> search = getAllResultsForProject(projectId);
		return Issue.getIssueKeys(search);
	}
	
	public IssueSearchResults fetchPage(String url) throws IOException {
		HttpURLConnection response = new HTTPClient(getConfig()).getConnection(url);
		if (HttpURLConnection.HTTP_OK == response.getResponseCode()) {
			Gson g = JiraGson.createBuilder().setPrettyPrinting().create();
			
			StringBuilder responseBody = new StringBuilder();
			try (BufferedReader br = new BufferedReader(new InputStreamReader(response.getInputStream()))) {
				String line = null;
				while ((line = br.readLine()) != null) {
					responseBody.append(line);
					
					System.out.println(line);
				}
				
				IssueSearchResults page = g.fromJson(responseBody.toString(), IssueSearchResults.class);
				return page;
			}
		} else {
			throw new IllegalStateException("Failed to fetch page: " + response.getResponseCode() + " " + response.getResponseMessage());
		}
	}
	
	
	public List<Issue> processPaginationResults(String jql, IssueSearchResults page) throws IOException {
		ArrayList<Issue> results = new ArrayList<>();
		if (page!=null) {
			results.addAll(page.getIssues());
			if (page.getTotal() > (page.getStartAt()  + page.getMaxResults() )) {
				IssueSearchResults search = search(jql, page.getStartAt() + page.getMaxResults());
				if (search!= null) {
					results.addAll(processPaginationResults(jql, search));
				} else {
					throw new IllegalStateException("Unable to complete search");
				}
			}
		}
		return results;
	}
	
	
	
	
}
