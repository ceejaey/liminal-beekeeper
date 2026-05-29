package uk.co.aduffy.devtooling.liminalbeekeeper.util;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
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

/**
 * Loads and saves domain objects from JSON or YAML files using Jackson.
 *
 * <p>Deserialization ignores unknown properties so cached or API payloads remain compatible
 * when fields are added or removed.</p>
 */
public class ObjectLoader {

	private ObjectLoader() {
		// Prevent instantiation
	}

	/**
	 * Deserializes an object from a {@code .json}, {@code .yaml}, or {@code .yml} file.
	 *
	 * @param file  the file to read
	 * @param clazz the target type
	 * @param <T>   the type of object to load
	 * @return the deserialized instance
	 * @throws IOException if the file cannot be read
	 * @throws JsonParseException if the content is not valid JSON or YAML
	 * @throws JsonMappingException if the content cannot be mapped to {@code clazz}
	 * @throws UnsupportedOperationException if the file extension is not supported
	 */
	public static <T> T load(File file, Class<T> clazz) throws IOException, JsonParseException, JsonMappingException {
		if (file.getName().endsWith(".yaml") || file.getName().endsWith(".yml")) {
			return loadFromYAML(file, clazz);
		} else if (file.getName().endsWith(".json")) {
			return loadFromJSON(file, clazz);
		} else {
			throw new UnsupportedOperationException("No file processor registered for file: " + file.getName());
		}
	}

	/**
	 * Deserializes an object from a classpath resource ({@code .json}, {@code .yaml}, or {@code .yml}).
	 *
	 * @param resourcePath path relative to the classpath root (e.g. {@code /status-palette.yaml})
	 * @param clazz        the target type
	 * @param <T>          the type of object to load
	 * @return the deserialized instance
	 * @throws IOException if the resource cannot be read
	 * @throws JsonParseException if the content is not valid JSON or YAML
	 * @throws JsonMappingException if the content cannot be mapped to {@code clazz}
	 * @throws UnsupportedOperationException if the resource extension is not supported
	 */
	public static <T> T loadClasspath(String resourcePath, Class<T> clazz)
			throws IOException, JsonParseException, JsonMappingException {
		try (InputStream in = ObjectLoader.class.getResourceAsStream(resourcePath)) {
			if (in == null) {
				throw new IOException("Resource not found on classpath: " + resourcePath);
			}
			if (resourcePath.endsWith(".yaml") || resourcePath.endsWith(".yml")) {
				return loadFromYAML(in, clazz);
			} else if (resourcePath.endsWith(".json")) {
				return loadFromJSON(in, clazz);
			} else {
				throw new UnsupportedOperationException(
						"No file processor registered for resource: " + resourcePath);
			}
		}
	}

	private static <T> T loadFromJSON(File file, Class<T> clazz)
			throws IOException, JsonParseException, JsonMappingException {
		return createJsonMapper().readValue(file, clazz);
	}

	private static <T> T loadFromJSON(InputStream in, Class<T> clazz)
			throws IOException, JsonParseException, JsonMappingException {
		return createJsonMapper().readValue(in, clazz);
	}

	private static <T> T loadFromYAML(File file, Class<T> clazz)
			throws IOException, JsonParseException, JsonMappingException {
		ObjectMapper mapper = new ObjectMapper(new YAMLFactory().disable(Feature.WRITE_DOC_START_MARKER));
		configureLenientDeserialization(mapper);
		return mapper.readValue(file, clazz);
	}

	private static <T> T loadFromYAML(InputStream in, Class<T> clazz)
			throws IOException, JsonParseException, JsonMappingException {
		ObjectMapper mapper = new ObjectMapper(new YAMLFactory().disable(Feature.WRITE_DOC_START_MARKER));
		configureLenientDeserialization(mapper);
		return mapper.readValue(in, clazz);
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

	/**
	 * Serializes an object to a YAML file.
	 *
	 * @param file the destination file
	 * @param item the object to write
	 * @param <T>  the type of object being saved
	 * @throws IOException if the file cannot be written
	 * @throws JsonParseException if serialization fails
	 * @throws JsonMappingException if serialization fails
	 */
	public static <T> void saveYAML(File file, T item)
			throws IOException, JsonParseException, JsonMappingException {
		ObjectMapper mapper = new ObjectMapper(new YAMLFactory().disable(Feature.WRITE_DOC_START_MARKER));
		mapper.writeValue(file, item);
	}

	/**
	 * Serializes an object to a pretty-printed JSON file, creating parent directories if needed.
	 *
	 * @param file the destination file
	 * @param item the object to write
	 * @param <T>  the type of object being saved
	 * @throws IOException if the file cannot be written
	 * @throws JsonParseException if serialization fails
	 * @throws JsonMappingException if serialization fails
	 */
	public static <T> void saveJSON(File file, T item)
			throws IOException, JsonParseException, JsonMappingException {
		Files.createDirectories(Paths.get(file.getAbsolutePath()).getParent());
		createJsonMapper().writerWithDefaultPrettyPrinter().writeValue(file, item);
	}

	/**
	 * Serializes an object to a pretty-printed JSON string.
	 *
	 * @param item the object to serialize
	 * @param <T>  the type of object being serialized
	 * @return JSON text
	 * @throws IOException if serialization fails
	 * @throws JsonParseException if serialization fails
	 * @throws JsonMappingException if serialization fails
	 */
	public static <T> String toJSON(T item)
			throws IOException, JsonParseException, JsonMappingException {
		return createJsonMapper().writerWithDefaultPrettyPrinter().writeValueAsString(item);
	}
	
	
}
