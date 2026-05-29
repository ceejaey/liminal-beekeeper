package uk.co.aduffy.devtooling.liminalbeekeeper.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Utility for creating JSON parsers used when inspecting serialized data.
 */
public class ParseUtil {

	/** Default date-time pattern for debug output. */
	public static final String DATE_TIME_FORMAT = "YYYY-MM-DD HH:mm:ss";

	/**
	 * Creates a Gson instance with pretty-printing enabled for human-readable output.
	 *
	 * @return a configured {@link Gson} instance
	 */
	public Gson createDudebugParser() {
		return new GsonBuilder().setPrettyPrinting().create();
	}
	
}
