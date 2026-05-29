package uk.co.aduffy.vibeless.liminalbeekeeper.application;

import java.util.List;

import net.atlassian.jira.api.model.Issue;
import uk.co.aduffy.vibeless.liminalbeekeeper.domain.ScheduleGroup;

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
