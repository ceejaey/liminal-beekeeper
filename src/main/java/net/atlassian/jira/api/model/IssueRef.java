package net.atlassian.jira.api.model;

public class IssueRef {

	private String id;
	private String key;
	private String self;
	private IssueRefFields fields;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
	}

	public String getSelf() {
		return self;
	}

	public void setSelf(String self) {
		this.self = self;
	}

	public IssueRefFields getFields() {
		return fields;
	}

	public void setFields(IssueRefFields fields) {
		this.fields = fields;
	}

	public String getSummary() {
		return fields != null ? fields.getSummary() : null;
	}

	public IssueStatus getStatus() {
		return fields != null ? fields.getStatus() : null;
	}

	public static class IssueRefFields {
		private String summary;
		private IssueStatus status;

		public String getSummary() {
			return summary;
		}

		public void setSummary(String summary) {
			this.summary = summary;
		}

		public IssueStatus getStatus() {
			return status;
		}

		public void setStatus(IssueStatus status) {
			this.status = status;
		}
	}

	@Override
	public String toString() {
		return key != null ? key : id;
	}
}
