package uk.co.aduffy.vibeless.liminalbeekeeper.util.comparator;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;

class AlphaNumericComparatorTest {

    // @Test
    // void testCompareWithIntegers() {
    //     AlphaNumericComparator comparator = new AlphaNumericComparator();

    //     assertTrue(comparator.compare("file1", "file2") < 0);
    //     assertTrue(comparator.compare("file10", "file2") > 0);
    //     assertEquals(0, comparator.compare("file3", "file3"));
    // }

    // @Test
    // void testCompareWithDecimals() {
    //     AlphaNumericComparator comparator = new AlphaNumericComparator(true, Locale.UK);

    //     assertTrue(comparator.compare("ver1.2", "ver1.10") < 0);
    //     // assertTrue(comparator.compare("ver2.0", "ver1.9") > 0);
    //     assertEquals(0, comparator.compare("ver3.14", "ver3.14"));
    // }

    // @Test
    // void testCompareWithMixedStrings() {
    //     AlphaNumericComparator comparator = new AlphaNumericComparator();

    //     assertTrue(comparator.compare("abc100def", "abc99def") > 0);
    //     assertEquals(0, comparator.compare("abc100", "abc100"));
    //     assertTrue(comparator.compare("abc", "abc1") < 0);
    // }

    // @Test
    // void testCompareDifferentLengthChunks() {
    //     AlphaNumericComparator comparator = new AlphaNumericComparator();

    //     assertTrue(comparator.compare("file1partA", "file1") > 0);
    //     assertTrue(comparator.compare("file1", "file1partA") < 0);
    // }

    // @Test
    // void testCompareNulls() {
    //     AlphaNumericComparator comparator = new AlphaNumericComparator();

    //     // assertEquals(0, comparator.compare(null, null));
    //     assertTrue(comparator.compare(null, "file") < 0); // nullsFirst=true in superclass
    //     assertTrue(comparator.compare("file", null) > 0);
    // }

    // @Test
    // void testLocaleConstructor() {
    //     AlphaNumericComparator comparator = new AlphaNumericComparator(true, Locale.GERMANY);
    //     assertNotNull(comparator);

    //     // Additional test to verify decimal separator specific behaviour if needed
    //     assertTrue(comparator.compare("num1,5", "num1,50") < 0); // German uses ',' as decimal
    // }

    // @Test
    // void testSortingList() {
    //     List<String> items = Arrays.asList("file10", "file2", "file1");
    //     items.sort(new AlphaNumericComparator());
    //     assertEquals(Arrays.asList("file1", "file2", "file10"), items);
    // }

}
