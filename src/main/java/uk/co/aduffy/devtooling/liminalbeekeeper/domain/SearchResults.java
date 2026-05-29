package uk.co.aduffy.devtooling.liminalbeekeeper.domain;

import java.util.List;

import net.atlassian.jira.api.model.Issue;

public class SearchResults {

    private final List<Issue> issues;
    private final List<ScheduleGroup<Issue>> scheduleGroups;

    public SearchResults(List<Issue> issues, List<ScheduleGroup<Issue>> scheduleGroups) {
        this.issues = issues;
        this.scheduleGroups = scheduleGroups;
    }

    public List<Issue> getIssues() {
        return issues;
    }

    public List<ScheduleGroup<Issue>> getScheduleGroups() {
        return scheduleGroups;
    }
}
