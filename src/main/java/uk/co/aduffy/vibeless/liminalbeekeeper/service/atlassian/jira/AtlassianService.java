package uk.co.aduffy.vibeless.liminalbeekeeper.service.atlassian.jira;

import uk.co.aduffy.vibeless.liminalbeekeeper.application.config.ApplicationProperties;

public class AtlassianService {


	private static final AtlassianService instance = new AtlassianService();
	
	public static AtlassianService getInstance() {
		return instance;
	}
	
	// private final IssueBroker issueBroker;
	private final IssueSearchService issueSearch;

	public AtlassianService() {
		// this.issueBroker = new IssueBroker(ApplicationProperties.CONFIG.getJira());
		this.issueSearch = new IssueSearchService(ApplicationProperties.CONFIG.getJira());
	}

	// public IssueBroker getIssueBroker() {
	// 	return issueBroker;
	// }

	public IssueSearchService getIssueSearch() {
		return issueSearch;
	}

    public JiraBoardService getJiraBoardService() {
        return new JiraBoardService(ApplicationProperties.CONFIG.getJira());
    }
	
}
