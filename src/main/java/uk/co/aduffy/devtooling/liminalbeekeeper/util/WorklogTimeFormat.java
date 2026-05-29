package uk.co.aduffy.devtooling.liminalbeekeeper.util;

/**
 * Formats worklog durations for display in tables and detail views.
 */
public final class WorklogTimeFormat {

	private WorklogTimeFormat() {
	}

	/**
	 * Formats a duration in seconds as {@code Xh Ym} or {@code Ym}, or an em dash when zero.
	 *
	 * @param seconds duration in whole seconds
	 * @return display string for tables and detail views
	 */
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

	/**
	 * Formats a day count for display, rounding to whole days when close to an integer.
	 *
	 * @param days fractional days worked or estimated
	 * @return display string such as {@code 0d}, {@code 3d}, or {@code 1.5d}, or an em dash when not a number
	 */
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

	/**
	 * Formats the signed difference between estimated and actual days, with {@code +} or {@code -} prefix.
	 *
	 * @param varianceDays estimated minus actual days (positive means over estimate)
	 * @return signed display string, {@code 0d} when near zero, or an em dash when not a number
	 */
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
