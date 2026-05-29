package net.atlassian.jira.api.model.adf;

import java.util.List;
import java.util.Map;

public class AdfNode {

	private String type;
	private String text;
	private List<AdfNode> content;
	private Map<String, Object> attrs;

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getText() {
		return text;
	}

	public void setText(String text) {
		this.text = text;
	}

	public List<AdfNode> getContent() {
		return content;
	}

	public void setContent(List<AdfNode> content) {
		this.content = content;
	}

	public Map<String, Object> getAttrs() {
		return attrs;
	}

	public void setAttrs(Map<String, Object> attrs) {
		this.attrs = attrs;
	}
}
