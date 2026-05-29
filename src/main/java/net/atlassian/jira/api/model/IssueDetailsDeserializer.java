package net.atlassian.jira.api.model;

import java.lang.reflect.Type;
import java.util.List;

import com.google.gson.Gson;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;

import uk.co.aduffy.devtooling.liminalbeekeeper.application.config.ApplicationProperties;
import uk.co.aduffy.devtooling.liminalbeekeeper.application.config.JiraConfiguration;

/**
 * Deserializes issue fields and maps tenant-specific custom field ids (epic link, sprint, story points)
 * from {@link JiraConfiguration}.
 */
public class IssueDetailsDeserializer implements JsonDeserializer<IssueDetails> {

	private final Gson gson;

	public IssueDetailsDeserializer(Gson gson) {
		this.gson = gson;
	}

	@Override
	public IssueDetails deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context)
			throws JsonParseException {
		IssueDetails details = gson.fromJson(json, IssueDetails.class);
		if (!json.isJsonObject()) {
			return details;
		}
		JsonObject object = json.getAsJsonObject();
		JiraConfiguration config = ApplicationProperties.CONFIG != null ? ApplicationProperties.CONFIG.getJira() : null;
		if (config == null) {
			return details;
		}
		String epicFieldId = config.getEpicLinkFieldId();
		if (epicFieldId != null && object.has(epicFieldId) && !object.get(epicFieldId).isJsonNull()) {
			details.setEpicLink(gson.fromJson(object.get(epicFieldId), IssueRef.class));
		}
		String sprintFieldId = config.getSprintFieldId();
		if (sprintFieldId != null && object.has(sprintFieldId) && !object.get(sprintFieldId).isJsonNull()) {
			Type listType = com.google.gson.reflect.TypeToken.getParameterized(List.class, Sprint.class).getType();
			details.setSprints(gson.fromJson(object.get(sprintFieldId), listType));
		}
		String storyPointsFieldId = config.getStoryPointsFieldId();
		if (storyPointsFieldId != null && object.has(storyPointsFieldId) && !object.get(storyPointsFieldId).isJsonNull()) {
			JsonElement storyPointsEl = object.get(storyPointsFieldId);
			if (storyPointsEl.isJsonPrimitive()) {
				JsonPrimitive primitive = storyPointsEl.getAsJsonPrimitive();
				if (primitive.isNumber()) {
					details.setStoryPoints(primitive.getAsDouble());
				}
			}
		}
		return details;
	}
}
