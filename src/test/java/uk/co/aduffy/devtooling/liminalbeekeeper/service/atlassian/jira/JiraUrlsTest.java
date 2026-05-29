package uk.co.aduffy.devtooling.liminalbeekeeper.service.atlassian.jira;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

import uk.co.aduffy.devtooling.liminalbeekeeper.application.config.JiraConfiguration;

class JiraUrlsTest {

	@Test
	void issueBrowseUrl_trimsTrailingSlashAndBuildsPath() {
		JiraConfiguration config = new JiraConfiguration();
		config.setBaseUrl("https://example.atlassian.net/");
		assertEquals("https://example.atlassian.net/browse/ABC-1", JiraUrls.issueBrowseUrl(config, "ABC-1"));
	}

	@Test
	void issueBrowseUrl_returnsNullWhenMissingInputs() {
		JiraConfiguration config = new JiraConfiguration();
		config.setBaseUrl("https://example.atlassian.net");
		assertNull(JiraUrls.issueBrowseUrl(null, "ABC-1"));
		assertNull(JiraUrls.issueBrowseUrl(config, null));
		assertNull(JiraUrls.issueBrowseUrl(config, "  "));
	}
}
