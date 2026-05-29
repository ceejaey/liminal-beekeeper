package uk.co.aduffy.devtooling.liminalbeekeeper.util.comparator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import org.junit.jupiter.api.Test;

class AlphaNumericComparatorTest {

    @Test
    void compare_ordersNumericChunksNaturally() {
        AlphaNumericComparator comparator = new AlphaNumericComparator();

        assertTrue(comparator.compare("file1", "file2") < 0);
        assertTrue(comparator.compare("file2", "file10") < 0);
        assertEquals(0, comparator.compare("file3", "file3"));
    }

    @Test
    void compare_handlesDecimalChunksAsNumbers() {
        AlphaNumericComparator comparator = new AlphaNumericComparator(true, Locale.UK);

        assertTrue(comparator.compare("item1.5", "item2.0") < 0);
        assertEquals(0, comparator.compare("ver3.14", "ver3.14"));
    }

    @Test
    void compare_shorterStringSortsBeforeLongerPrefix() {
        AlphaNumericComparator comparator = new AlphaNumericComparator();

        assertTrue(comparator.compare("file1", "file1partA") < 0);
        assertTrue(comparator.compare("file1partA", "file1") > 0);
    }

    @Test
    void compare_nullsLastByDefault() {
        AlphaNumericComparator comparator = new AlphaNumericComparator();

        assertTrue(comparator.compare(null, "file") > 0);
        assertTrue(comparator.compare("file", null) < 0);
    }

    @Test
    void sortingList_producesNaturalOrder() {
        List<String> items = Arrays.asList("file10", "file2", "file1");
        items.sort(new AlphaNumericComparator());
        assertEquals(Arrays.asList("file1", "file2", "file10"), items);
    }
}
