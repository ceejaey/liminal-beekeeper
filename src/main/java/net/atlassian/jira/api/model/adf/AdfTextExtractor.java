package net.atlassian.jira.api.model.adf;

import java.util.List;

public final class AdfTextExtractor {

	private AdfTextExtractor() {
	}

	public static String toPlainText(AtlassianDocument document) {
		if (document == null || document.getContent() == null) {
			return "";
		}
		StringBuilder sb = new StringBuilder();
		appendNodes(document.getContent(), sb);
		return sb.toString().trim();
	}

	private static void appendNodes(List<AdfNode> nodes, StringBuilder sb) {
		if (nodes == null) {
			return;
		}
		for (AdfNode node : nodes) {
			if (node == null) {
				continue;
			}
			if ("text".equals(node.getType()) && node.getText() != null) {
				sb.append(node.getText());
			}
			if ("hardBreak".equals(node.getType())) {
				sb.append('\n');
			}
			appendNodes(node.getContent(), sb);
			if ("paragraph".equals(node.getType()) && sb.length() > 0 && sb.charAt(sb.length() - 1) != '\n') {
				sb.append('\n');
			}
		}
	}
}
