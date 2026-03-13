package uk.co.aduffy.vibeless.liminalbeekeeper;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import uk.co.aduffy.vibeless.liminalbeekeeper.application.config.ApplicationProperties;
import uk.co.aduffy.vibeless.liminalbeekeeper.service.HTTPClient;

public class ProjectLister {

	public static void main(String[] args) throws JsonParseException, IOException {
		ApplicationProperties.initialise();
		//TODO:A2D: Install config
		
		String url = ApplicationProperties.CONFIG.getJira().getBaseUrl();
		url += "/rest/api/3/project/search";
		try {
			HttpURLConnection response = new HTTPClient(ApplicationProperties.CONFIG.getJira()).getConnection(url);
			if (HttpURLConnection.HTTP_OK == response.getResponseCode()) {
				Gson g = new GsonBuilder().setPrettyPrinting().create();
				
				
				StringBuilder responseBody = new StringBuilder();
				try (BufferedReader br = new BufferedReader(new InputStreamReader(response.getInputStream()))) {
					String line = null;
					while ((line = br.readLine()) != null) {
						responseBody.append(line);
					}
//					System.out.println(responseBody);
					
					JsonElement je = JsonParser.parseString(responseBody.toString());
					String prettyJsonString = g.toJson(je);
					
					
					System.out.println(prettyJsonString);
					
				}
				
//				try (InputStreamReader isr = new InputStreamReader(response.getInputStream())) {
//					ProjectPage page = g.fromJson(isr, ProjectPage.class);
//					System.out.println(g.toJson(page));
//				}
			}
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
	
}