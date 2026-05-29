package uk.co.aduffy.devtooling.liminalbeekeeper.util.comparator;

/**
 * A generic comparator implementation within the {@link NullSafeComparator} framework
 * that compares any objects implementing {@link Comparable}. This comparator delegates
 * the non-null comparison logic to the objects' own {@code compareTo} method.
 *
 * <p>Example usage:</p>
 * <pre>{@code
 * GenericComparator<Integer> intComparator = new GenericComparator<>(true);
 * int result = intComparator.compare(5, 10); // compares integers with nulls first
 * }</pre>
 *
 * @param <T> the type of objects compared, which must implement {@link Comparable}
 * @author Andrew Duffy
 */
public class GenericComparator<T extends Comparable<T>> extends NullSafeComparator<T> {

    /**
     * Constructs a GenericComparator with null values ordered last.
     */
    public GenericComparator() {
        super(false);
    }

    /**
     * Constructs a GenericComparator with the specified null ordering preference.
     *
     * @param nullsFirst {@code true} if null values should be considered less than non-null values
     *                   (appear first in ordering), or {@code false} if they should be considered
     *                   greater than non-null values (appear last).
     */
    public GenericComparator(boolean nullsFirst) {
        super(nullsFirst);
    }

    /**
     * Compares its two non-null arguments for order using their {@code compareTo} method.
     *
     * @param o1 the first non-null object to be compared
     * @param o2 the second non-null object to be compared
     * @return a negative integer, zero, or a positive integer as the first argument
     *         is less than, equal to, or greater than the second.
     */
    @Override
    public int safeCompare(T o1, T o2) {
        return o1.compareTo(o2);
    }

}
