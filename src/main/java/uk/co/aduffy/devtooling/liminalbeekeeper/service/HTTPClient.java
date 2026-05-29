package uk.co.aduffy.devtooling.liminalbeekeeper.service;

import java.io.IOException;
import java.net.Authenticator;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.PasswordAuthentication;
import java.net.ProtocolException;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import uk.co.aduffy.devtooling.liminalbeekeeper.application.config.JiraConfiguration;


public class HTTPClient {

    private JiraConfiguration config;
    
    public HTTPClient(JiraConfiguration config) {
    	this.config = config;
    }

    public HttpURLConnection getConnection(String url) throws IOException {
    	HttpURLConnection connection = null;
        try {
            connection = createConnection(url);
            connection.setRequestProperty("Authorization", createBasicAuthHeaderValue());
            return connection;
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
    
    @Deprecated
    public int sendRquestWithAuthHeader(String url) throws IOException {
        HttpURLConnection connection = null;
        try {
            connection = createConnection(url);
            connection.setRequestProperty("Authorization", createBasicAuthHeaderValue());
            return connection.getResponseCode();
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    @Deprecated
    public int sendRquestWithAuthenticator(String url) throws IOException {
        setAuthenticator();

        HttpURLConnection connection = null;
        try {
            connection = createConnection(url);
            return connection.getResponseCode();
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }
    
    @Deprecated
    private void setAuthenticator() {
        Authenticator.setDefault(new BasicAuthenticator());
    }

    private HttpURLConnection createConnection(String urlString) throws MalformedURLException, IOException, ProtocolException {
        URL url = new URL(urlString);
        HttpURLConnection connection = (HttpURLConnection) url.openConnection();
        connection.setRequestMethod("GET");
        return connection;
    }

    
    
    public HttpResponse<String> post(String path, Object body) throws IOException, InterruptedException {
		HttpRequest request = createPostRequest(path, body);
		HttpClient client = HttpClient.newHttpClient();

		Logger logger = LoggerFactory.getLogger(HTTPClient.class);
		//if (logger.isDebugEnabled()) {
			Gson parser = new GsonBuilder().setPrettyPrinting().create();
			logger.info("Sending post request: {}", request.uri());
			logger.info("Post: {}", parser.toJson(body));
		//}
		HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
		if (response != null) {
			if (response.statusCode() == 401) {
				throw new IllegalStateException();
			}
		}
		logger.info("Response: " + response.statusCode());
		return response;
	}
    
    public HttpResponse<String> put(String path, Object body) throws IOException, InterruptedException {
		HttpRequest request = createPutRequest(path, body);
		HttpClient client = HttpClient.newHttpClient();

		Logger logger = LoggerFactory.getLogger(HTTPClient.class);
		if (logger.isDebugEnabled()) {
			Gson parser = new GsonBuilder().setPrettyPrinting().create();
			logger.debug("Sending put request: {}", request.uri());
			logger.debug("Put: {}", parser.toJson(body));
		}
		HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
		if (response != null) {
			if (response.statusCode() == 401) {
				throw new IllegalStateException();
			}
		}
		return response;
	}
    
    private HttpRequest createPostRequest(String path, Object body) {
		Builder builder = buildHTTPRequest(path);
		Gson parser = new GsonBuilder().create();
		return builder.POST(
			BodyPublishers.ofString(parser.toJson(body)) 
		).build();
	}

    private HttpRequest createPutRequest(String path, Object body) {
		Builder builder = buildHTTPRequest(path);
		Gson parser = new GsonBuilder().create();
		return builder.PUT(
			BodyPublishers.ofString(parser.toJson(body)) 
		).build();
	}
    
    private Builder buildHTTPRequest(String path) {
		Builder builder = HttpRequest.newBuilder()
		        						.uri(URI.create(path));
		builder.header("Authorization", createBasicAuthHeaderValue());
		builder.header("Accept", "application/json");
		builder.header("Content-Type", "application/json");
		return builder;
	}


    private String createBasicAuthHeaderValue() {
        String auth = config.getUser() + ":" + config.getApiToken();
        return "Basic " + Base64.getEncoder().encodeToString(auth.getBytes(StandardCharsets.UTF_8));
    }
    
    private final class BasicAuthenticator extends Authenticator {
        protected PasswordAuthentication getPasswordAuthentication() {
            return new PasswordAuthentication(config.getUser(), config.getApiToken().toCharArray());
        }
    }
}