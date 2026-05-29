package uk.co.aduffy.devtooling.liminalbeekeeper.application.config;

import java.io.File;
import java.io.IOException;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.JsonMappingException;

import uk.co.aduffy.devtooling.liminalbeekeeper.util.ObjectLoader;

public class ApplicationProperties {

	public static ApplicationConfiguration CONFIG;
	
	public static void initialise() throws JsonParseException, JsonMappingException, IOException {
		CONFIG = ObjectLoader.load(new File("src/main/resources/application-config.yaml"), ApplicationConfiguration.class);
		if (CONFIG == null) {
			throw new IllegalStateException("No configuration details were provided");
		}
	}
	
}
