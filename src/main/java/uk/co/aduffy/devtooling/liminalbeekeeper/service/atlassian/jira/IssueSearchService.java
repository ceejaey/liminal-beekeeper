package uk.co.aduffy.devtooling.liminalbeekeeper.service.atlassian.jira;

import java.io.IOException;
import java.net.http.HttpResponse;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;

import net.atlassian.jira.api.model.Issue;
import net.atlassian.jira.api.model.IssueSearchResults;
import net.atlassian.jira.api.model.JiraGson;
import uk.co.aduffy.devtooling.liminalbeekeeper.application.config.JiraConfiguration;
import uk.co.aduffy.devtooling.liminalbeekeeper.service.HTTPClient;

/**
 * Service for performing JQL searches against Jira using the enhanced search
 * endpoint {@code /rest/api/3/search/jql}.
 * <p>
 * This class supersedes {@link JiraSearchService}, which relied on the
 * deprecated {@code /rest/api/3/search} endpoint.
 */
public class IssueSearchService {

	private static final Logger LOGGER = LoggerFactory.getLogger(IssueSearchService.class);

	private final JiraConfiguration config;
	private final HTTPClient httpClient;

	public IssueSearchService(JiraConfiguration config) {
		this.config = config;
		this.httpClient = new HTTPClient(config);
	}

	public JiraConfiguration getConfig() {
		return config;
	}

	/**
	 * Execute an initial JQL search using the enhanced search endpoint with a
	 * default page size.
	 *
	 * @param jql the JQL query to execute
	 * @return the first page of search results
	 */
	public IssueSearchResults search(String jql) throws IOException, InterruptedException {
		return search(jql, null, 100);
	}

	/**
	 * Execute a JQL search for a specific page in an existing search by providing
	 * the {@code nextPageToken} returned from a previous call.
	 *
	 * @param jql           the original JQL query
	 * @param nextPageToken the next page token from a previous response
	 * @return the requested page of search results
	 */
	public IssueSearchResults search(String jql, String nextPageToken) throws IOException, InterruptedException {
		return search(jql, nextPageToken, 100);
	}

	/**
	 * Core search operation that allows control over page size and page token.
	 *
	 * @param jql           the JQL query to execute
	 * @param nextPageToken optional token to fetch a subsequent page
	 * @param maxResults    maximum number of issues to request for this page
	 * @return a page of search results
	 */
	public IssueSearchResults search(String jql, String nextPageToken, int maxResults)
			throws IOException, InterruptedException {

		JqlSearchRequest request = new JqlSearchRequest();
		request.setJql(jql);
		request.setMaxResults(maxResults);
		if (nextPageToken != null && !nextPageToken.isBlank()) {
			request.setNextPageToken(nextPageToken);
		}

		String path = getConfig().getBaseUrl() + "/rest/api/3/search/jql";
		LOGGER.info("Calling Jira enhanced search: {}", path);

		HttpResponse<String> response = httpClient.post(path, request);
		int statusCode = response.statusCode();
		if (statusCode != 200) {
			throw new IllegalStateException(
					"Failed to execute JQL search. HTTP status: " + statusCode + " Body: " + response.body());
		}

		Gson gson = JiraGson.create();
		String responseBody = response.body();
		LoggerFactory.getLogger(IssueSearchService.class).info("Response: {}", responseBody);
		return gson.fromJson(response.body(), IssueSearchResults.class);
	}

	/**
	 * Fetch all issues that match a given JQL query by following pagination tokens
	 * until Jira reports that the last page has been reached.
	 *
	 * @param jql the JQL query to execute
	 * @return all matching issues
	 */
	public List<Issue> getAllResultsFor(String jql) throws IOException, InterruptedException {
		List<Issue> results = new ArrayList<>();

		IssueSearchResults page = search(jql);
		while (page != null && page.getIssues() != null && !page.getIssues().isEmpty()) {
			results.addAll(page.getIssues());

			Boolean isLast = page.getIsLast();
			String nextPageToken = page.getNextPageToken();

			if (Boolean.TRUE.equals(isLast) || nextPageToken == null || nextPageToken.isBlank()) {
				break;
			}

			page = search(jql, nextPageToken);
		}

		return results;
	}

	/**
	 * Convenience method to fetch all issues belonging to a given project key.
	 *
	 * @param projectKey the Jira project key (for example, {@code HSP})
	 * @return all issues in the specified project
	 */
	public List<Issue> getAllResultsForProject(String projectKey) throws IOException, InterruptedException {
		return getAllResultsFor("project = " + projectKey);
	}

	/**
	 * Convenience method to fetch all issue keys for a project.
	 *
	 * @param projectKey the Jira project key
	 * @return a list of issue keys
	 */
	public List<String> fetchAllIssueKeysInProject(String projectKey) throws IOException, InterruptedException {
		List<Issue> search = getAllResultsForProject(projectKey);
		return Issue.getIssueKeys(search);
	}

	/**
	 * Minimal request payload for the enhanced JQL search endpoint. Only the
	 * fields required for this application are represented.
	 */
	private static final class JqlSearchRequest {
		private String jql;
		private Integer maxResults;
		private String nextPageToken;
		private String[] fields = {"*navigable"};

		public String[] getFields() {
			return fields;
		}

		public void setFields(String[] fields) {
			this.fields = fields;
		}

		public String getJql() {
			return jql;
		}

		public void setJql(String jql) {
			this.jql = jql;
		}

		public Integer getMaxResults() {
			return maxResults;
		}

		public void setMaxResults(Integer maxResults) {
			this.maxResults = maxResults;
		}

		public String getNextPageToken() {
			return nextPageToken;
		}

		public void setNextPageToken(String nextPageToken) {
			this.nextPageToken = nextPageToken;
		}
	}
}

