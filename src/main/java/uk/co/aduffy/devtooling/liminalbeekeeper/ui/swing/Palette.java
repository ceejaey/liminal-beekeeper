package uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing;

import java.util.HashMap;
import java.util.Map;

public class Palette {

	private Map<String, String> colours = new HashMap<>();

	public Palette() {
	}

	public Map<String, String> getColours() {
		return colours;
	}

	public void setColours(Map<String, String> colours) {
		this.colours = colours;
	}

}
