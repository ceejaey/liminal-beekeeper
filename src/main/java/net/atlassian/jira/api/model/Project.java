package net.atlassian.jira.api.model;

public class Project {

	private String self;// ": "https://your-domain.atlassian.net/rest/api/3/project/EX",
	private String id;//// : "10000",
	private String key;//// : "EX",
	private String name;// ": "Example",

	public String getSelf() {
		return self;
	}

	public void setSelf(String self) {
		this.self = self;
	}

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

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

}
