package uk.co.aduffy.devtooling.liminalbeekeeper.service.atlassian.jira;

import uk.co.aduffy.devtooling.liminalbeekeeper.application.config.ApplicationProperties;

public class AtlassianService {


	private static final AtlassianService instance = new AtlassianService();
	
	public static AtlassianService getInstance() {
		return instance;
	}
	
	// private final IssueBroker issueBroker;
	private final IssueSearchService issueSearch;
	private final IssueService issueService;
	private final WorklogService worklogService;

	public AtlassianService() {
		// this.issueBroker = new IssueBroker(ApplicationProperties.CONFIG.getJira());
		this.issueSearch = new IssueSearchService(ApplicationProperties.CONFIG.getJira());
		this.issueService = new IssueService(ApplicationProperties.CONFIG.getJira());
		this.worklogService = new WorklogService(ApplicationProperties.CONFIG.getJira());
	}

	// public IssueBroker getIssueBroker() {
	// 	return issueBroker;
	// }

	public IssueSearchService getIssueSearch() {
		return issueSearch;
	}

	public IssueService getIssueService() {
		return issueService;
	}

	public WorklogService getWorklogService() {
		return worklogService;
	}

    public JiraBoardService getJiraBoardService() {
        return new JiraBoardService(ApplicationProperties.CONFIG.getJira());
    }
	
}
