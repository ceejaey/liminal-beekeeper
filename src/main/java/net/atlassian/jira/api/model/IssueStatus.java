package net.atlassian.jira.api.model;

public class IssueStatus {

	private String self;
	private String description;
	private String iconUrl;
	private String name;
	private String id;
	private IssueStatusCategory statusCategory;

	public String getSelf() {
		return self;
	}

	public void setSelf(String self) {
		this.self = self;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public String getIconUrl() {
		return iconUrl;
	}

	public void setIconUrl(String iconUrl) {
		this.iconUrl = iconUrl;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public IssueStatusCategory getStatusCategory() {
		return statusCategory;
	}

	public void setStatusCategory(IssueStatusCategory statusCategory) {
		this.statusCategory = statusCategory;
	}
	
	public static class IssueStatusCategory {
		private String self;
		private Integer id;
		private String key;
		private String colorName;
		private String name;
		public String getSelf() {
			return self;
		}
		public void setSelf(String self) {
			this.self = self;
		}
		public Integer getId() {
			return id;
		}
		public void setId(Integer id) {
			this.id = id;
		}
		public String getKey() {
			return key;
		}
		public void setKey(String key) {
			this.key = key;
		}
		public String getColorName() {
			return colorName;
		}
		public void setColorName(String colorName) {
			this.colorName = colorName;
		}
		public String getName() {
			return name;
		}
		public void setName(String name) {
			this.name = name;
		}
		
		
		
	}

}
