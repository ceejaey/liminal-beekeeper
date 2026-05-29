package uk.co.aduffy.devtooling.liminalbeekeeper.service.atlassian.jira;

import uk.co.aduffy.devtooling.liminalbeekeeper.application.config.JiraConfiguration;

/**
 * Builds human-facing Jira URLs (as opposed to REST API paths).
 */
public final class JiraUrls {

	private JiraUrls() {
	}

	/**
	 * @return browse URL for the issue, e.g. {@code https://example.atlassian.net/browse/KEY-1}, or {@code null} if not constructible
	 */
	public static String issueBrowseUrl(JiraConfiguration config, String issueKey) {
		if (config == null || issueKey == null || issueKey.isBlank()) {
			return null;
		}
		String base = config.getBaseUrl();
		if (base == null || base.isBlank()) {
			return null;
		}
		base = base.replaceAll("/+$", "");
		return base + "/browse/" + issueKey.trim();
	}
}
