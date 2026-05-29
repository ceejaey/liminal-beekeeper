package net.atlassian.jira.api.model;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Shared Gson configuration for Jira REST API models.
 */
public final class JiraGson {

	private JiraGson() {
	}

	public static Gson create() {
		return createBuilder().create();
	}

	public static GsonBuilder createBuilder() {
		GsonBuilder builder = new GsonBuilder();
		Gson delegate = builder.create();
		builder.registerTypeAdapter(IssueDetails.class, new IssueDetailsDeserializer(delegate));
		return builder;
	}
}
