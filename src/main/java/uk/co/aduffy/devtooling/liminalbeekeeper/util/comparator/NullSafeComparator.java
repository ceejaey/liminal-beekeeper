package uk.co.aduffy.devtooling.liminalbeekeeper.util.comparator;

import java.util.Comparator;

/**
 * An abstract null-safe comparator that provides a framework for comparing objects
 * while handling null values gracefully. By default, null values can be configured
 * to be ordered either first or last.
 *
 * <p>Subclasses implement the {@link #safeCompare(Object, Object)} method to define
 * the actual comparison logic between non-null objects.</p>
 *
 * <p>Example usage:</p>
 * <pre>{@code
 * public class StringLengthComparator extends NullSafeComparator<String> {
 *     public StringLengthComparator(boolean nullsFirst) {
 *         super(nullsFirst);
 *     }
 *
 *     @Override
 *     public int safeCompare(String o1, String o2) {
 *         return Integer.compare(o1.length(), o2.length());
 *     }
 * }
 * }</pre>
 *
 * @param <T> the type of objects that may be compared by this comparator
 * @author Andrew Duffy
 */
public abstract class NullSafeComparator<T> implements Comparator<T> {

    private final boolean nullsFirst;

    /**
     * Constructs a NullSafeComparator with the specified null ordering preference.
     *
     * @param nullsFirst {@code true} if null values should be considered less than non-null values
     *                   (appear first in ordering), or {@code false} if they should be considered
     *                   greater than non-null values (appear last).
     */
    public NullSafeComparator(boolean nullsFirst) {
        this.nullsFirst = nullsFirst;
    }

    /**
     * Compares its two arguments for order, handling null values according to
     * the configured null ordering. If both values are non-null, delegates to
     * {@link #safeCompare(Object, Object)}.
     *
     * @param o1 the first object to be compared
     * @param o2 the second object to be compared
     * @return a negative integer, zero, or a positive integer as the first argument
     *         is less than, equal to, or greater than the second, considering null ordering.
     */
    @Override
    public int compare(T o1, T o2) {
        if (o1 == null && o2 == null) {
            return 0;
        } else if (o1 == null) {
            return nullsFirst ? -1 : 1;
        } else if (o2 == null) {
            return nullsFirst ? 1 : -1;
        } else {
            return safeCompare(o1, o2);
        }
    }

    /**
     * Compares its two non-null arguments for order.
     * Subclasses must implement this method to define the comparison logic
     * specific to the type {@code T}.
     *
     * @param o1 the first non-null object to be compared
     * @param o2 the second non-null object to be compared
     * @return a negative integer, zero, or a positive integer as the first argument
     *         is less than, equal to, or greater than the second.
     */
    public abstract int safeCompare(T o1, T o2);

}
