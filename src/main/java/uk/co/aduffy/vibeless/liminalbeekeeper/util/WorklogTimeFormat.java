package uk.co.aduffy.vibeless.liminalbeekeeper.util;

/**
 * Formats worklog durations for display in tables and detail views.
 */
public final class WorklogTimeFormat {

	private WorklogTimeFormat() {
	}

	public static String formatSeconds(long seconds) {
		long hours = seconds / 3600;
		long minutes = (seconds % 3600) / 60;
		if (seconds == 0) {
			return "—";
		}
		if (hours > 0) {
			return hours + "h " + minutes + "m";
		}
		return minutes + "m";
	}

	public static String formatDays(double days) {
		if (Double.isNaN(days)) {
			return "—";
		}
		if (Math.abs(days) < 0.05) {
			return "0d";
		}
		if (Math.abs(days - Math.rint(days)) < 0.05) {
			return String.format("%dd", Math.round(days));
		}
		return String.format("%.1fd", days);
	}

	public static String formatVarianceDays(double varianceDays) {
		if (Double.isNaN(varianceDays)) {
			return "—";
		}
		String formatted = formatDays(Math.abs(varianceDays));
		if (varianceDays > 0.05) {
			return "+" + formatted;
		}
		if (varianceDays < -0.05) {
			return "-" + formatted;
		}
		return "0d";
	}
}
