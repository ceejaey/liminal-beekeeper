package net.atlassian.jira.api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.stream.Collectors;

import net.atlassian.jira.api.model.changelog.IssueChangeLog;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Issue {

	private String id;// ": "10002",
	private String self;// ": "https://your-domain.atlassian.net/rest/api/3/issue/10002",
	private String key;// ": "ED-1",

	private IssueDetails fields;
	private IssueChangeLog changelog;

	public Issue() {

	}

	public IssueChangeLog getChangelog() {
		return changelog;
	}

	public void setChangelog(IssueChangeLog changelog) {
		this.changelog = changelog;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getSelf() {
		return self;
	}

	public void setSelf(String self) {
		this.self = self;
	}

	public String getKey() {
		return key;
	}

	public void setKey(String key) {
		this.key = key;
	}

	public IssueDetails getFields() {
		return fields;
	}

	public void setFields(IssueDetails field) {
		this.fields = field;
	}

	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + ((id == null) ? 0 : id.hashCode());
		return result;
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Issue other = (Issue) obj;
		if (id == null) {
			if (other.id != null)
				return false;
		} else if (!id.equals(other.id))
			return false;
		return true;
	}

	public static List<String> getIssueKeys(Collection<Issue> issues) {
		Function<Issue, String> s = i -> {
			return i.getKey();
		};
		return new ArrayList<>(issues.stream().map(s).collect(Collectors.toList()));
	}

	/**
	 * Epic or parent issue key for grouping, when present on fields.
	 */
	public String getEpicOrParentKey() {
		if (this.getFields() == null) {
			return null;
		}
		if (this.getFields().getEpicLink() != null && this.getFields().getEpicLink().getKey() != null) {
			return this.getFields().getEpicLink().getKey();
		}
		if (this.getFields().getParent() != null && this.getFields().getParent().getKey() != null) {
			return this.getFields().getParent().getKey();
		}
		return null;
	}

	public Set<String> getBlockedBy() {
		TreeSet<String> set = new TreeSet<>();
		if (this.getFields() != null && this.getFields().getIssuelinks()!=null) {
			this.getFields().getIssuelinks().forEach(l -> {
				if (l.getInwardIssue() != null) {
					if (!set.contains(l.getInwardIssue().getKey())) {
						//System.out.println("	<" + l.getType().getInward() + ": " + l.getInwardIssue().getKey());
						if ("is blocked by".equals(l.getType().getInward())) {
							set.add(l.getInwardIssue().getKey());
						}
					}
				}
			});
		}
		return set;
	}

	public Set<String> getBlockCausedByMe() {
		TreeSet<String> set = new TreeSet<>();
		if (this.getFields() != null && this.getFields().getIssuelinks()!=null) {
			this.getFields().getIssuelinks().forEach(l -> {
				if (l.getOutwardIssue() != null) {
					if ("blocks".equals(l.getType().getOutward())) {
						set.add(l.getOutwardIssue().getKey());
					}
				}
			});
		}
		return set;
	}
	
	
}
