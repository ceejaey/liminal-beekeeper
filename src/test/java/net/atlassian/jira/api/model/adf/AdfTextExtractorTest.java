package net.atlassian.jira.api.model.adf;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.Test;

class AdfTextExtractorTest {

	@Test
	void extractsPlainTextFromDocument() {
		AdfNode text = new AdfNode();
		text.setType("text");
		text.setText("Hello");

		AdfNode paragraph = new AdfNode();
		paragraph.setType("paragraph");
		paragraph.setContent(List.of(text));

		AtlassianDocument doc = new AtlassianDocument();
		doc.setType("doc");
		doc.setVersion(1);
		doc.setContent(List.of(paragraph));

		assertEquals("Hello", AdfTextExtractor.toPlainText(doc));
	}

	@Test
	void returnsEmptyForNullDocument() {
		assertEquals("", AdfTextExtractor.toPlainText(null));
	}
}
