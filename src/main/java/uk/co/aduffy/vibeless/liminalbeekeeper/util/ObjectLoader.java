package uk.co.aduffy.vibeless.liminalbeekeeper.util;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.fasterxml.jackson.dataformat.yaml.YAMLGenerator.Feature;


public class ObjectLoader {

	public static <T> T load(File file, Class<T> clazz) throws IOException, JsonParseException, JsonMappingException {
		if (file.getName().endsWith(".yaml") || file.getName().endsWith("yml")) {
			return loadFromYAML(file, clazz);
		} else if (file.getName().endsWith(".json")) {
			return loadFromJSON(file, clazz);
		} else {
			throw new UnsupportedOperationException("No file processor registered for file: " + file.getName());
		}
	}

	private static <T> T loadFromJSON(File file, Class<T> clazz)
			throws IOException, JsonParseException, JsonMappingException {
		return createJsonMapper().readValue(file, clazz);
	}

	private static <T> T loadFromYAML(File file, Class<T> clazz)
			throws IOException, JsonParseException, JsonMappingException {
		ObjectMapper mapper = new ObjectMapper(new YAMLFactory().disable(Feature.WRITE_DOC_START_MARKER));
		configureLenientDeserialization(mapper);
		return mapper.readValue(file, clazz);
	}

	private static ObjectMapper createJsonMapper() {
		ObjectMapper mapper = new ObjectMapper(new JsonFactory());
		mapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.NONE);
		mapper.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
		configureLenientDeserialization(mapper);
		return mapper;
	}

	/**
	 * Ignore properties not mapped on the target type (e.g. legacy cache fields, new Jira API fields).
	 */
	private static void configureLenientDeserialization(ObjectMapper mapper) {
		mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
	}
	
	
	public static <T> void saveYAML(File file, T item)
			throws IOException, JsonParseException, JsonMappingException {
		ObjectMapper mapper = new ObjectMapper(new YAMLFactory().disable(Feature.WRITE_DOC_START_MARKER));
		mapper.writeValue(file, item);
		
	}

	public static <T> void saveJSON(File file, T item)
			throws IOException, JsonParseException, JsonMappingException {
		System.out.println("Writing file: " + file.getAbsolutePath());
		Files.createDirectories(Paths.get(file.getAbsolutePath()).getParent());
		createJsonMapper().writerWithDefaultPrettyPrinter().writeValue(file, item);
	}

	public static <T> String toJSON(T item)
			throws IOException, JsonParseException, JsonMappingException {
		return createJsonMapper().writerWithDefaultPrettyPrinter().writeValueAsString(item);
	}
	
	
}
