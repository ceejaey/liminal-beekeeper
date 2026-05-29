package uk.co.aduffy.devtooling.liminalbeekeeper.service.atlassian.jira;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;

import org.slf4j.LoggerFactory;

import net.atlassian.jira.api.model.JiraGson;
import net.atlassian.jira.api.model.worklog.Worklog;
import net.atlassian.jira.api.model.worklog.WorklogPage;
import uk.co.aduffy.devtooling.liminalbeekeeper.application.CacheManager;
import uk.co.aduffy.devtooling.liminalbeekeeper.application.config.JiraConfiguration;
import uk.co.aduffy.devtooling.liminalbeekeeper.service.HTTPClient;

public class WorklogService {

	private static final int PAGE_SIZE = 100;

	private final JiraConfiguration config;

	public WorklogService(JiraConfiguration config) {
		this.config = config;
	}

	public List<Worklog> getAllWorklogs(String issueKey) throws IOException {
		List<Worklog> all = new ArrayList<>();
		int startAt = 0;
		Integer total = null;

		do {
			String url = config.getBaseUrl() + "/rest/api/3/issue/" + issueKey + "/worklog?startAt=" + startAt
					+ "&maxResults=" + PAGE_SIZE;
			LoggerFactory.getLogger(WorklogService.class).debug("Fetching worklogs: {}", url);

			HttpURLConnection response = new HTTPClient(config).getConnection(url);
			if (HttpURLConnection.HTTP_OK != response.getResponseCode()) {
				throw new IOException("Failed to fetch worklogs for " + issueKey + ": HTTP " + response.getResponseCode());
			}

			StringBuilder responseBody = new StringBuilder();
			try (BufferedReader br = new BufferedReader(new InputStreamReader(response.getInputStream()))) {
				String line;
				while ((line = br.readLine()) != null) {
					responseBody.append(line);
				}
			}

			WorklogPage page = JiraGson.create().fromJson(responseBody.toString(), WorklogPage.class);
			if (page.getWorklogs() != null) {
				all.addAll(page.getWorklogs());
			}
			if (total == null && page.getTotal() != null) {
				total = page.getTotal();
			}
			int pageSize = page.getMaxResults() != null ? page.getMaxResults() : PAGE_SIZE;
			startAt += pageSize;
			if (page.getWorklogs() == null || page.getWorklogs().isEmpty()) {
				break;
			}
			if (total != null && startAt >= total) {
				break;
			}
		} while (total == null || startAt < total);

		all.sort(Comparator.comparing(Worklog::getStarted, Comparator.nullsLast(Comparator.reverseOrder())));
		return all;
	}

	public List<Worklog> getAllWorklogsCached(String issueKey) throws IOException {
		CacheManager cache = CacheManager.getInstance();
		String cacheKey = "worklog_" + issueKey;
		if (cache.exists(cacheKey)) {
			try {
				Worklog[] cached = cache.get(cacheKey, Worklog[].class);
				if (cached != null) {
					return new ArrayList<>(Arrays.asList(cached));
				}
			} catch (CacheManager.CacheAccessException e) {
				LoggerFactory.getLogger(WorklogService.class)
						.warn("Failed to load worklog cache for {}: {}", issueKey, e.getMessage());
			}
		}

		List<Worklog> worklogs = getAllWorklogs(issueKey);
		try {
			cache.cache(cacheKey, worklogs.toArray(new Worklog[0]));
		} catch (IOException e) {
			LoggerFactory.getLogger(WorklogService.class)
					.warn("Failed to cache worklogs for {}: {}", issueKey, e.getMessage());
		}
		return worklogs;
	}
}
