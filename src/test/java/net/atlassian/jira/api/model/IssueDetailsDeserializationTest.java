package net.atlassian.jira.api.model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.google.gson.Gson;

import net.atlassian.jira.api.model.adf.AdfTextExtractor;
import uk.co.aduffy.devtooling.liminalbeekeeper.application.config.ApplicationProperties;

class IssueDetailsDeserializationTest {

	@BeforeAll
	static void initConfig() throws IOException {
		ApplicationProperties.initialise();
	}

	@Test
	void deserializesStandardAndCustomFields() throws IOException {
		String json = readResource("jira/issue-fields-sample.json");
		Gson gson = JiraGson.create();
		IssueDetails fields = gson.fromJson(json, IssueDetails.class);

		assertEquals("Sample issue", fields.getSummary());
		assertNotNull(fields.getCreated());
		assertEquals(Long.valueOf(7200), fields.getTimespent());
		assertNotNull(fields.getTimetracking());
		assertEquals("2d", fields.getTimetracking().getOriginalEstimate());

		assertNotNull(fields.getAssignee());
		assertEquals("Alex Dev", fields.getAssignee().getDisplayName());
		assertNotNull(fields.getReporter());
		assertEquals("Reporter User", fields.getReporter().getDisplayName());

		assertNotNull(fields.getPriority());
		assertEquals("Major", fields.getPriority().getName());

		assertNotNull(fields.getStatus());
		assertEquals("In Progress", fields.getStatus().getName());
		assertNotNull(fields.getStatus().getStatusCategory());
		assertEquals("indeterminate", fields.getStatus().getStatusCategory().getKey());

		assertNotNull(fields.getParent());
		assertEquals("SB-100", fields.getParent().getKey());
		assertEquals(1, fields.getSubtasks().size());
		assertEquals("SB-101", fields.getSubtasks().get(0).getKey());

		assertNotNull(fields.getEpicLink());
		assertEquals("SB-100", fields.getEpicLink().getKey());
		assertNotNull(fields.getSprints());
		assertEquals(1, fields.getSprints().size());
		assertEquals("Sprint 1", fields.getSprints().get(0).getName());

		assertNotNull(fields.getDescription());
		assertEquals("Line one of description", AdfTextExtractor.toPlainText(fields.getDescription()));

		assertEquals(Double.valueOf(3), fields.getStoryPoints());
	}

	@Test
	void reporterFieldNotBoundToRemovedTypo() throws IOException {
		String json = "{\"reporter\":{\"displayName\":\"Only Reporter\"}}";
		IssueDetails fields = JiraGson.create().fromJson(json, IssueDetails.class);
		assertNotNull(fields.getReporter());
		assertEquals("Only Reporter", fields.getReporter().getDisplayName());
		assertNull(fields.getAssignee());
	}

	private static String readResource(String path) throws IOException {
		try (InputStreamReader reader = new InputStreamReader(
				Objects.requireNonNull(IssueDetailsDeserializationTest.class.getClassLoader().getResourceAsStream(path)),
				StandardCharsets.UTF_8)) {
			StringBuilder sb = new StringBuilder();
			char[] buf = new char[4096];
			int n;
			while ((n = reader.read(buf)) >= 0) {
				sb.append(buf, 0, n);
			}
			return sb.toString();
		}
	}
}
