package uk.co.aduffy.devtooling.liminalbeekeeper.service.atlassian.jira;

import java.io.IOException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import net.atlassian.jira.api.model.IssueSearchResults;
import uk.co.aduffy.devtooling.liminalbeekeeper.application.config.ApplicationProperties;

/**
 * Simple health-check style test that performs a live call against the Jira
 * enhanced JQL search endpoint to verify that authentication and basic search
 * still work.
 * <p>
 * This test expects {@link ApplicationProperties#initialise()} to load valid
 * Jira configuration (base URL, user, API token) from
 * {@code src/main/resources/application-config.yaml}.
 */
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class IssueSearchServiceTest {

	@BeforeAll
	public void setup() throws IOException {
		ApplicationProperties.initialise();
	}

	@Test
	public void healthCheck_searchJqlEndpointIsReachable() throws Exception {
		IssueSearchService service = new IssueSearchService(ApplicationProperties.CONFIG.getJira());

		// A very simple JQL that should be valid in most Jira instances. This does not
		// assert on specific results, only that the call succeeds.
		String jql = "created >= -30d order by created DESC";

		IssueSearchResults results = service.search(jql);

		// If no exception was thrown, the endpoint is reachable and authenticated.
		// We deliberately avoid strict assertions on the contents to keep this as a
		// lightweight health check.
		Assertions.assertNotNull(results);
	}

	@Test
	public void jqlSearch_searchJqlEndpointIsReachable() throws Exception {
		IssueSearchService service = new IssueSearchService(ApplicationProperties.CONFIG.getJira());

		// A very simple JQL that should be valid in most Jira instances. This does not
		// assert on specific results, only that the call succeeds.
		String jql = "sprint= 37 order by created DESC";

		IssueSearchResults results = service.search(jql);

		// If no exception was thrown, the endpoint is reachable and authenticated.
		// We deliberately avoid strict assertions on the contents to keep this as a
		// lightweight health check.
		Assertions.assertNotNull(results);
	}
}

