package net.atlassian.jira.api.model.changelog;

import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import net.atlassian.jira.api.model.User;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ChangeLog {

	private String id;
	private User author;
	private Date created;
	private List<ChangeLogItem> items;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public User getAuthor() {
		return author;
	}

	public void setAuthor(User author) {
		this.author = author;
	}

	public Date getCreated() {
		return created;
	}

	public void setCreated(Date created) {
		this.created = created;
	}

	public List<ChangeLogItem> getItems() {
		return items;
	}

	public void setItems(List<ChangeLogItem> items) {
		this.items = items;
	}

	@JsonIgnore
	public boolean isStatusChange() {
		for (ChangeLogItem item : this.getItems()) {
			if (item.isStatusChange()) {
				return true;
			}

		}
		return false;
	}

	@JsonIgnoreProperties(ignoreUnknown = true)
	public static class ChangeLogItem {
		private String field;
		private String fieldtype;
		private String fieldId;
		private String fromString;
		private String from;
		private String to;
		private String toString;

		public String getFromString() {
			return fromString;
		}

		public void setFromString(String fromString) {
			this.fromString = fromString;
		}

		public String getFrom() {
			return from;
		}

		public void setFrom(String from) {
			this.from = from;
		}

		public String getField() {
			return field;
		}

		public void setField(String field) {
			this.field = field;
		}

		public String getFieldtype() {
			return fieldtype;
		}

		public void setFieldtype(String fieldtype) {
			this.fieldtype = fieldtype;
		}

		public String getFieldId() {
			return fieldId;
		}

		public void setFieldId(String fieldId) {
			this.fieldId = fieldId;
		}

		public String getTo() {
			return to;
		}

		public void setTo(String to) {
			this.to = to;
		}

		public String getToString() {
			return toString;
		}

		public void setToString(String toString) {
			this.toString = toString;
		}

		@JsonIgnore
		public boolean isStatusChange() {
			if ("status".equals(this.getField())) {
				return true;
			}
			return false;
		}

	}

}
