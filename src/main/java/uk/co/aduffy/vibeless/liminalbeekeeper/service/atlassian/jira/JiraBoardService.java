package uk.co.aduffy.vibeless.liminalbeekeeper.service.atlassian.jira;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import net.atlassian.jira.api.model.Board;
import net.atlassian.jira.api.model.Sprint;
import net.atlassian.jira.api.model.SprintState;
import net.atlassian.jira.api.model.response.BoardListResponse;
import net.atlassian.jira.api.model.response.SprintBoardResponse;
import uk.co.aduffy.vibeless.liminalbeekeeper.application.config.ApplicationProperties;
import uk.co.aduffy.vibeless.liminalbeekeeper.application.config.JiraConfiguration;
import uk.co.aduffy.vibeless.liminalbeekeeper.service.HTTPClient;

public class JiraBoardService {

    private JiraConfiguration config;

    public JiraBoardService(JiraConfiguration config) {
        this.config = config;
    }

    /**
     * Fetches all agile boards, optionally filtered by project key from configuration.
     */
    public List<Board> getAllBoards() throws JsonParseException, JsonMappingException, IOException {
        List<Board> allBoards = new ArrayList<>();
        Gson g = new GsonBuilder().create();

        String projectFocus = ApplicationProperties.CONFIG.getProjectFocus();
        int startAt = 0;
        boolean isLast = false;

        while (!isLast) {
            StringBuilder url = new StringBuilder(config.getBaseUrl())
                    .append("/rest/agile/1.0/board?startAt=").append(startAt)
                    .append("&maxResults=100");
            if (projectFocus != null && !projectFocus.isBlank()) {
                url.append("&projectKeyOrId=").append(projectFocus.trim());
            }

            HttpURLConnection response = new HTTPClient(ApplicationProperties.CONFIG.getJira()).getConnection(url.toString());
            if (HttpURLConnection.HTTP_OK == response.getResponseCode()) {
                StringBuilder responseBody = new StringBuilder();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(response.getInputStream()))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        responseBody.append(line);
                    }
                }
                BoardListResponse boardResponse = g.fromJson(responseBody.toString(), BoardListResponse.class);
                if (boardResponse.getValues() != null) {
                    allBoards.addAll(boardResponse.getValues());
                }
                startAt += boardResponse.getMaxResults();
                isLast = boardResponse.isLast();
            } else {
                throw new IOException("Failed to fetch boards: " + response.getResponseMessage());
            }
        }
        return allBoards;
    }

    /**
     * Fetches all sprints for a given board, across all paginated responses.
     * @param boardId   The board ID
     * @return List of all sprints          
     * @throws JsonParseException       
     * @throws JsonMappingException
     * @throws IOException
     */
    public List<Sprint> getAllSprints(String boardId) throws JsonParseException, JsonMappingException, IOException {
        return this.getAllSprints(boardId, null);
    }

    /**
     * Fetches all sprints for a given board, across all paginated responses.
     *
     * @param boardId The board ID
     * @param state   The state of the sprints to filter by (optional)
     *               (e.g., ACTIVE, CLOSED, FUTURE). If null, all sprints will be fetched.
     *               If you want to fetch all sprints regardless of state,
     *               you can pass null for this parameter.
     * @return List of all sprints
     * @throws JsonParseException
     * @throws JsonMappingException
     * @throws IOException
     */
    public List<Sprint> getAllSprints(String boardId, SprintState state) throws JsonParseException, JsonMappingException, IOException {
        List<Sprint> allSprints = new ArrayList<>();
        Gson g = new GsonBuilder().setPrettyPrinting().create();

        int startAt = 0;
        boolean isLast = false;

        while (!isLast) {
            String url = config.getBaseUrl() + "/rest/agile/1.0/board/" + boardId + "/sprint?startAt=" + startAt + "&maxResults=100";
            if (state != null) {
                url += "&state=" + state.getFieldName();
            }
            System.out.println("Fetching: " + url);
            HttpURLConnection response = new HTTPClient(ApplicationProperties.CONFIG.getJira()).getConnection(url);
            if (HttpURLConnection.HTTP_OK == response.getResponseCode()) {
                StringBuilder responseBody = new StringBuilder();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(response.getInputStream()))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        responseBody.append(line);
                    }
                }
                SprintBoardResponse sprintResponse = g.fromJson(responseBody.toString(), SprintBoardResponse.class);
                allSprints.addAll(sprintResponse.getValues());
                // Prepare for next page
                startAt += sprintResponse.getMaxResults();
                isLast = sprintResponse.isLast();
            } else {
                System.err.println("Error: " + response.getResponseCode());
                System.err.println("Error: " + response.getResponseMessage());
                try (BufferedReader br = new BufferedReader(new InputStreamReader(response.getErrorStream()))) {
                    String line;
                    while ((line = br.readLine()) != null) {
                        System.err.println(line);
                    }
                }
                throw new IOException("Failed to fetch sprints for board " + boardId + ": " + response.getResponseMessage());
            }
        }
        return allSprints;
    }

    public static void main(String[] args) throws JsonParseException, JsonMappingException, IOException {
        ApplicationProperties.initialise();

        String boardId = "12";

        new JiraBoardService(ApplicationProperties.CONFIG.getJira()).getAllSprints(boardId, null)
                .forEach(sprint -> {
                    System.out.println("Sprint: " + sprint.getName() + " (" + sprint.getId() + ")");
                    System.out.println("  State: " + sprint.getState());
                    System.out.println("  Start Date: " + sprint.getStartDate());
                    System.out.println("  End Date: " + sprint.getEndDate());
                });
    }
}
