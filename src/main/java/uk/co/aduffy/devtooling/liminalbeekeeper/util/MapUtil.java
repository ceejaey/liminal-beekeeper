package uk.co.aduffy.devtooling.liminalbeekeeper.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

/**
 * Utility class providing common operations for working with maps and collections,
 * such as adding multi-values to a map, pivoting maps, collating nested collections,
 * and batching collections into fixed-size groups.
 *
 * <p>This class is non-instantiable and consists only of static utility methods.</p>
 *
 * @author Andrew Duffy
 */
public final class MapUtil {

    private MapUtil() {
        // Prevent instantiation
    }

    /**
     * Adds a value to a list in a map, creating a new list if necessary.
     *
     * @param map   the map to update
     * @param key   the key under which to add the value
     * @param value the value to add
     * @param <K>   the type of keys maintained by the map
     * @param <V>   the type of mapped values
     */
    public static <K, V> void addToMap(Map<K, List<V>> map, K key, V value) {
        if (map != null) {
            map.computeIfAbsent(key, e -> new ArrayList<>()).add(value);
        }
    }

    /**
     * Pivots a map by inverting its keys and values, grouping original keys into lists
     * under their original values.
     *
     * <p>Example: {A=1, B=1, C=2} becomes {1=[A,B], 2=[C]}</p>
     *
     * @param map the input map
     * @param <K> the type of keys in the input map
     * @param <V> the type of values in the input map
     * @return a new map with values as keys and lists of original keys as values,
     *         or null if input map is null
     */
    public static <K, V> Map<V, List<K>> pivot(Map<K, V> map) {
        if (map == null) {
            return null;
        }
        HashMap<V, List<K>> pivot = new HashMap<>();
        for (Entry<K, V> e : map.entrySet()) {
            addToMap(pivot, e.getValue(), e.getKey());
        }
        return pivot;
    }

    /**
     * Collates a collection of lists into a single collection containing all values.
     *
     * @param items a collection of lists
     * @param <T>   the type of elements in the lists
     * @return a single collection containing all items, or an empty list if input is null
     */
    public static <T> Collection<T> collateValues(Collection<List<T>> items) {
        List<T> allItems = new ArrayList<>();
        if (items != null) {
            for (List<T> i : items) {
                allItems.addAll(i);
            }
        }
        return allItems;
    }

    /**
     * Creates batches from the input collection with each batch having up to batchSize elements.
     *
     * @param items     the input collection
     * @param batchSize the maximum size of each batch
     * @param <T>       the type of elements in the collection
     * @return a list of batches (lists), or an empty list if input is null or empty
     */
    public static <T> List<List<T>> createBatch(Collection<T> items, int batchSize) {
        List<List<T>> batches = new ArrayList<>();
        if (batchSize < 1) {
            throw new IllegalArgumentException("batchSize must be at least 1");
        }
        if (items != null && !items.isEmpty()) {
            List<T> currentBatch = new ArrayList<>();
            int i = 0;
            Iterator<T> it = items.iterator();
            while (it.hasNext()) {
                currentBatch.add(it.next());
                i++;
                if (i >= batchSize) {
                    batches.add(currentBatch);
                    i = 0;
                    currentBatch = new ArrayList<>();
                }
            }
            if (!currentBatch.isEmpty()) {
                batches.add(currentBatch);
            }
        }
        return batches;
    }

}
