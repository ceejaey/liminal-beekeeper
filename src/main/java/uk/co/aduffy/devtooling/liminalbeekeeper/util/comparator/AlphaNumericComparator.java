package uk.co.aduffy.devtooling.liminalbeekeeper.util.comparator;

import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A comparator that performs alphanumeric comparison of strings,
 * splitting input into numeric and non-numeric chunks to produce
 * natural sorting order (e.g. "file2" &lt; "file10").
 *
 * <p>This implementation handles locale-specific decimal separators for numeric chunks.
 * Decimal segments are compared as {@code double} values, so version-like strings such as
 * {@code 1.10} and {@code 1.2} may not sort as semantic version numbers.</p>
 *
 * <p>Example usage:</p>
 * <pre>{@code
 * AlphaNumericComparator comparator = new AlphaNumericComparator();
 * List<String> files = Arrays.asList("file10", "file2", "file1");
 * Collections.sort(files, comparator);
 * // files is now ["file1", "file2", "file10"]
 * }</pre>
 *
 * @author Andrew Duffy
 */
public class AlphaNumericComparator extends GenericComparator<String> {

    private final Pattern alphaNumChunkPattern;

    /**
     * Constructs an AlphaNumericComparator using the default locale
     * for decimal separator recognition.
     */
    public AlphaNumericComparator() {
        this(false, Locale.getDefault());
    }

    /**
     * Constructs an AlphaNumericComparator using the specified locale
     * for decimal separator recognition.
     *
     * @param nullsFirst {@code true} if null values should be considered less than non-null values
     *                   (appear first in ordering), or {@code false} if they should be considered
     *                   greater than non-null values (appear last).
     * @param locale the locale whose decimal separator should be used for number parsing
     */
    public AlphaNumericComparator(boolean nullsFirst, Locale locale) {
        super(nullsFirst);
        DecimalFormatSymbols dfs = new DecimalFormatSymbols(locale);
        char localeDecimalSeparator = dfs.getDecimalSeparator();
        // Pattern splits input into decimal numbers, integers, or non-digit chunks
        this.alphaNumChunkPattern = Pattern.compile("(\\d+\\" + localeDecimalSeparator + "\\d+)|(\\d+)|(\\D+)");
    }

    /**
     * Compares two non-null strings by splitting them into alphanumeric chunks,
     * comparing numerical chunks numerically and non-numerical chunks lexically.
     *
     * @param s1 the first non-null string to be compared
     * @param s2 the second non-null string to be compared
     * @return a negative integer, zero, or a positive integer as the first argument
     *         is less than, equal to, or greater than the second.
     */
    @Override
    public int safeCompare(String s1, String s2) {
        int compareValue = 0;
        Matcher s1ChunkMatcher = alphaNumChunkPattern.matcher(s1);
        Matcher s2ChunkMatcher = alphaNumChunkPattern.matcher(s2);

        while (s1ChunkMatcher.find() && s2ChunkMatcher.find() && compareValue == 0) {
            String s1ChunkValue = s1ChunkMatcher.group();
            String s2ChunkValue = s2ChunkMatcher.group();
            try {
                // Compare numeric chunks as doubles; integers will parse as doubles (e.g. "100" = 100.0)
                Double s1Double = Double.valueOf(s1ChunkValue);
                Double s2Double = Double.valueOf(s2ChunkValue);
                compareValue = s1Double.compareTo(s2Double);
            } catch (NumberFormatException e) {
                // Not a number, compare as strings lexically
                compareValue = s1ChunkValue.compareTo(s2ChunkValue);
            }

            // If equal so far, but one string has more chunks, it comes after the shorter one
            if (compareValue == 0) {
                if (s1ChunkMatcher.hitEnd() && !s2ChunkMatcher.hitEnd()) {
                    compareValue = -1;
                } else if (!s1ChunkMatcher.hitEnd() && s2ChunkMatcher.hitEnd()) {
                    compareValue = 1;
                }
            }
        }

        return compareValue;
    }

}
