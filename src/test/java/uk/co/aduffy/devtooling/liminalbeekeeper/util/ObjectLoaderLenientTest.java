package uk.co.aduffy.devtooling.liminalbeekeeper.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.File;
import java.nio.file.Files;

import org.junit.jupiter.api.Test;

import net.atlassian.jira.api.model.Issue;
import net.atlassian.jira.api.model.IssueDetails;

class ObjectLoaderLenientTest {

	@Test
	void ignoresUnknownFieldsAndMapsLegacyReporterAlias() throws Exception {
		String json = """
				{
				  "key": "SB-1",
				  "id": "10001",
				  "fields": {
				    "summary": "Test",
				    "reporer": { "displayName": "Legacy Reporter" },
				    "unknownFutureField": "ignored"
				  },
				  "expand": "changelog"
				}
				""";
		File temp = Files.createTempFile("issue-cache-", ".json").toFile();
		temp.deleteOnExit();
		Files.writeString(temp.toPath(), json);

		Issue issue = ObjectLoader.load(temp, Issue.class);
		assertEquals("SB-1", issue.getKey());
		IssueDetails fields = issue.getFields();
		assertNotNull(fields);
		assertEquals("Test", fields.getSummary());
		assertNotNull(fields.getReporter());
		assertEquals("Legacy Reporter", fields.getReporter().getDisplayName());
	}
}
