package net.atlassian.jira.api.model.worklog;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import org.junit.jupiter.api.Test;

import net.atlassian.jira.api.model.JiraGson;
import net.atlassian.jira.api.model.adf.AdfTextExtractor;

class WorklogDeserializationTest {

	@Test
	void deserializesWorklogPage() throws IOException {
		String json = readResource("jira/worklog-page-sample.json");
		WorklogPage page = JiraGson.create().fromJson(json, WorklogPage.class);

		assertEquals(Integer.valueOf(1), page.getTotal());
		assertEquals(1, page.getWorklogs().size());

		Worklog entry = page.getWorklogs().get(0);
		assertEquals("100028", entry.getId());
		assertEquals("2h", entry.getTimeSpent());
		assertEquals(Long.valueOf(7200), entry.getTimeSpentSeconds());
		assertNotNull(entry.getAuthor());
		assertEquals("Alex Dev", entry.getAuthor().getDisplayName());
		assertNotNull(entry.getStarted());
		assertEquals("Implemented feature", AdfTextExtractor.toPlainText(entry.getComment()));
	}

	private static String readResource(String path) throws IOException {
		try (InputStreamReader reader = new InputStreamReader(
				Objects.requireNonNull(WorklogDeserializationTest.class.getClassLoader().getResourceAsStream(path)),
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
