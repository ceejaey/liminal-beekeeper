package uk.co.aduffy.vibeless.liminalbeekeeper.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class ParseUtil {

	public static final String DATE_TIME_FORMAT = "YYYY-MM-DD HH:mm:ss";
	
	public Gson createDudebugParser() {
		return new GsonBuilder().setPrettyPrinting().create();
	}
	
}
