package net.atlassian.jira.api.model.adf;

import java.util.List;

public class AtlassianDocument {

	private String type;
	private Integer version;
	private List<AdfNode> content;

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public Integer getVersion() {
		return version;
	}

	public void setVersion(Integer version) {
		this.version = version;
	}

	public List<AdfNode> getContent() {
		return content;
	}

	public void setContent(List<AdfNode> content) {
		this.content = content;
	}

	@Override
	public String toString() {
		return AdfTextExtractor.toPlainText(this);
	}
}
