package uk.co.aduffy.devtooling.liminalbeekeeper.service.atlassian.jira;

import java.io.IOException;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;

import net.atlassian.jira.api.model.Issue;
import uk.co.aduffy.devtooling.liminalbeekeeper.application.config.ApplicationProperties;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class IssueServiceTest {
    
    @BeforeAll
    public void setup() throws IOException {
        ApplicationProperties.initialise();
    }

    @Test
    public void testGetIssue() throws IOException {
        IssueService issueService = new IssueService(ApplicationProperties.CONFIG.getJira());

        String issueKey = "SB-722";

        Issue issue = issueService.getIssue(issueKey);
        Assertions.assertNotNull(issue);
        Assertions.assertEquals(issueKey, issue.getKey());
    }
}
