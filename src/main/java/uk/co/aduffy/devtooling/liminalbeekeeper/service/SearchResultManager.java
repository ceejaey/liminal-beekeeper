package uk.co.aduffy.devtooling.liminalbeekeeper.service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.slf4j.LoggerFactory;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import net.atlassian.jira.api.model.Issue;
import net.atlassian.jira.api.model.IssueSearchResults;
import net.atlassian.jira.api.model.changelog.ChangeLog;
import net.atlassian.jira.api.model.changelog.ChangeLog.ChangeLogItem;
import uk.co.aduffy.devtooling.liminalbeekeeper.application.CacheManager;
import uk.co.aduffy.devtooling.liminalbeekeeper.domain.Range;
import uk.co.aduffy.devtooling.liminalbeekeeper.domain.ScheduleGroup;
import uk.co.aduffy.devtooling.liminalbeekeeper.domain.ScheduledItem;
import uk.co.aduffy.devtooling.liminalbeekeeper.domain.SearchResults;
import uk.co.aduffy.devtooling.liminalbeekeeper.service.atlassian.jira.AtlassianService;
import uk.co.aduffy.devtooling.liminalbeekeeper.service.atlassian.jira.IssueService;
import uk.co.aduffy.devtooling.liminalbeekeeper.util.HashUtil;
import uk.co.aduffy.devtooling.liminalbeekeeper.util.comparator.GenericComparator;
import uk.co.aduffy.devtooling.liminalbeekeeper.util.comparator.NullSafeComparator;

public class SearchResultManager {

    private static SearchResultManager instance;

    public static SearchResultManager getInstance() {
        if (instance == null) {
            instance = new SearchResultManager();
        }
        return instance;
    }
    private String initialState = "Undefined";

    private ObservableList<Issue> issues = FXCollections.observableArrayList();
    private ObservableList<ScheduleGroup<Issue>> datedItems = FXCollections.observableArrayList();

    private IssueSearchResults lastSearchResults;

    private SearchResultManager() {

    }

    /**
     * Loads and builds search results without updating observable lists.
     * Safe to call from a background thread.
     */
    public SearchResults fetchSearchResults(String jql) throws Exception {
        String cacheKey = "search_" + HashUtil.hash(jql);
        IssueSearchResults searchResults = null;
        if (CacheManager.getInstance().exists(cacheKey)) {
            LoggerFactory.getLogger(SearchResultManager.class).debug("Using cached search results: {}", cacheKey);
            searchResults = CacheManager.getInstance().get(cacheKey, IssueSearchResults.class);
        }

        if (searchResults == null) {
            searchResults = AtlassianService.getInstance().getIssueSearch().search(jql);
            CacheManager.getInstance().cache(cacheKey, searchResults);
        }

        this.lastSearchResults = searchResults;
        //TODO: A2D: add pagination lookup

        List<ScheduleGroup<Issue>> dated = new ArrayList<>();
        for (Issue i : searchResults.getIssues()) {

            ScheduleGroup<Issue> scheduleGroup = new ScheduleGroup<>();
            scheduleGroup.setTitle(i.getKey());
            scheduleGroup.setItems(new ArrayList<>());
            scheduleGroup.setData(i);

            Issue issue = IssueService.fetchIssueHistory(i.getKey());
            List<ChangeLog> histories = issue.getChangelog().getHistories();
            histories.sort(new NullSafeComparator<ChangeLog>(false) {
                private GenericComparator gc = new GenericComparator();

                @Override
                public int safeCompare(ChangeLog o1, ChangeLog o2) {
                    return gc.compare(o1.getCreated(), o2.getCreated());
                }
            });
            Date lastDate = issue.getFields().getCreated();
            String nextState = initialState;

            for (ChangeLog row : histories) {
                List<ChangeLogItem> items = row.getItems();
                for (ChangeLogItem ci : items) {
                    if ("status".equals(ci.getField())) {
                        ScheduledItem item = new ScheduledItem();
                        item.setTitle(ci.getFromString());
                        item.setRange(new Range<>(lastDate, row.getCreated()));
                        scheduleGroup.getItems().add(item);

                        lastDate = row.getCreated();
                        nextState = ci.getToString();
                    }
                }
            }
            ScheduledItem item = new ScheduledItem();
            item.setTitle(nextState);
            item.setRange(new Range<>(lastDate, new Date()));
            scheduleGroup.getItems().add(item);

            dated.add(scheduleGroup);
        }

        return new SearchResults(searchResults.getIssues(), dated);
    }

    /**
     * Publishes fetched results to the shared observable lists. Must run on the Swing EDT.
     */
    public void applyResults(SearchResults results) {
        this.issues.setAll(results.getIssues());
        this.datedItems.setAll(results.getScheduleGroups());
    }

    public void search(String jql) throws Exception {
        applyResults(fetchSearchResults(jql));
    }


    public ObservableList<Issue> getIssues() {
        return this.issues;
    }

    public ObservableList<ScheduleGroup<Issue>> getDatedItems() {
        return this.datedItems;
    }

    public List<ScheduledItem> getHistoryFor(Object newValue) {
        if (this.datedItems!=null) {
            for (ScheduleGroup<Issue> group: this.datedItems) {
                if (group.getData().equals(newValue)) {
                    return group.getItems();
                }
            }
        }        
        return new ArrayList<>();
    }   

}
