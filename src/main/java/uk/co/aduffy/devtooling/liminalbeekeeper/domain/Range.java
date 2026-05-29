package uk.co.aduffy.devtooling.liminalbeekeeper.domain;

import java.io.Serializable;

import uk.co.aduffy.devtooling.liminalbeekeeper.util.comparator.GenericComparator;

/**
 * A class representing a boundary condition set of values, providing utility
 * methods for comparing this range against other values and ranges.
 *
 * <p>Examples of usage include range-based validation, filtering, and boundary
 * condition checks in domain logic.</p>
 *
 * @param <T> the type of values in the range, which must be Comparable and Serializable
 * @author Andrew Duffy
 */
public class Range<T extends Comparable<T> & Serializable> implements Serializable {

    private static final long serialVersionUID = -4258002916695988499L;

    private T lower;
    private T upper;

    /**
     * Default constructor for frameworks or serialization.
     */
    public Range() {
    }

    /**
     * Constructs a Range with specified lower and upper bounds.
     *
     * @param lower the lower bound (may be null)
     * @param upper the upper bound (may be null)
     * @throws IllegalArgumentException if lower is greater than upper
     */
    public Range(T lower, T upper) {
        this.lower = lower;
        this.upper = upper;
        if (!isValidRange()) {
            throw new IllegalArgumentException("Invalid range specified " + this);
        }
    }

    public T getLower() {
        return lower;
    }

    public void setLower(T lower) {
        this.lower = lower;
    }

    public T getUpper() {
        return upper;
    }

    public void setUpper(T upper) {
        this.upper = upper;
    }

    /**
     * Checks if this range is valid (lower <= upper if both are non-null).
     *
     * @return true if valid, false otherwise
     */
    private boolean isValidRange() {
        if (this.getLower() == null && this.getUpper() == null) {
            return true;
        } else if (this.getLower() != null && this.getUpper() != null) {
            return this.getLower().compareTo(this.getUpper()) <= 0;
        }
        return true;
    }

    /**
     * Checks if the provided item is within the range.
     *
     * @param item      the item to check
     * @param inclusive whether the bounds are inclusive
     * @return true if item is within the range, false otherwise
     */
    public boolean contains(T item, boolean inclusive) {
        if (item == null) {
            return false;
        }
        GenericComparator<T> comparator = new GenericComparator<>();
        if (this.getLower() != null) {
            int compare = comparator.compare(getLower(), item);
            if ((compare == 0 && !inclusive) || (compare > 0)) {
                return false;
            }
        }
        if (this.getUpper() != null) {
            int compare = comparator.compare(item, getUpper());
            if ((compare == 0 && !inclusive) || (compare > 0)) {
                return false;
            }
        }
        return true;
    }

    /**
     * Checks if this range fully contains another range.
     *
     * @param rangeToTest the range to test
     * @return true if this range contains the other range, false otherwise
     */
    public boolean contains(Range<T> rangeToTest) {
        if (rangeToTest == null || rangeToTest.getLower() == null || rangeToTest.getUpper() == null) {
            return false;
        }
        return this.contains(rangeToTest.getLower(), true) && this.contains(rangeToTest.getUpper(), true);
    }

    /**
     * Checks if this range intersects with another range.
     *
     * @param rangeToTest the range to test
     * @return true if the ranges intersect, false otherwise
     */
    public boolean intersects(Range<T> rangeToTest) {
        if (rangeToTest == null) {
            return false;
        } else if (rangeToTest.getLower() == null && rangeToTest.getUpper() == null) {
            return true;
        } else if (this.getLower() == null) {
            return this.contains(rangeToTest.getLower(), true);
        } else if (this.getUpper() == null) {
            return this.contains(rangeToTest.getLower(), true);
        } else if (rangeToTest.getLower() == null) {
            return rangeToTest.contains(this.getLower(), true);
        } else if (rangeToTest.getUpper() == null) {
            return this.contains(rangeToTest.getLower(), true);
        } else if (rangeToTest.getLower().equals(this.getLower()) && rangeToTest.getUpper().equals(this.getUpper())) {
            return true;
        } else {
            return safeIntersects(rangeToTest);
        }
    }

    private boolean safeIntersects(Range<T> rangeToTest) {
        GenericComparator<T> comparator = new GenericComparator<>();
        int upperCompare = comparator.compare(rangeToTest.getUpper(), getUpper());
        int lowerCompare = comparator.compare(rangeToTest.getLower(), getLower());
        if (lowerCompare >= 0 && upperCompare <= 0) {
            return true;
        }
        if (comparator.compare(rangeToTest.getUpper(), this.getLower()) < 0) {
            return false;
        }
        if (comparator.compare(this.getUpper(), rangeToTest.getLower()) < 0) {
            return false;
        }
        return true;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((lower == null) ? 0 : lower.hashCode());
        result = prime * result + ((upper == null) ? 0 : upper.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        @SuppressWarnings("unchecked")
        Range<T> other = (Range<T>) obj;
        if (lower == null) {
            if (other.lower != null)
                return false;
        } else if (!lower.equals(other.lower))
            return false;
        if (upper == null) {
            if (other.upper != null)
                return false;
        } else if (!upper.equals(other.upper))
            return false;
        return true;
    }

    @Override
    public String toString() {
        return String.format("[%s, %s]", getLower(), getUpper());
    }

}
