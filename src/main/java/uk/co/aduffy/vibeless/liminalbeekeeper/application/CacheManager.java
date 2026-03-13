package uk.co.aduffy.vibeless.liminalbeekeeper.application;

import java.io.File;
import java.io.IOException;

import uk.co.aduffy.vibeless.liminalbeekeeper.application.config.ApplicationProperties;
import uk.co.aduffy.vibeless.liminalbeekeeper.util.ObjectLoader;

/**
 * A simple disk-based caching manager that stores and retrieves JSON-serialized objects
 * to and from a file system cache directory. Each cache entry is stored as a `.json` file.
 * <p>
 * Uses a thread-safe singleton access pattern.
 */
public class CacheManager {

    private static CacheManager instance;

    /**
     * Returns the singleton instance of the {@code CacheManager}.
     * Uses double-checked locking for thread-safe lazy initialization.
     *
     * @return the shared {@code CacheManager} instance
     */
    public static CacheManager getInstance() {
        if (instance == null) {
            synchronized (CacheManager.class) {
                if (instance == null) {
                    instance = new CacheManager();
                }
            }
        }
        return instance;
    }

    private final String cachePath = ApplicationProperties.CONFIG.getCacheFolder();

    /**
     * Checks whether a given cache key exists on disk.
     *
     * @param cacheKey the cache key to check
     * @return {@code true} if the cache file exists, {@code false} otherwise
     */
    public boolean exists(String cacheKey) {
        File f =  getCacheFile(cacheKey);
        System.out.println(">>> Reading from cache: " + f.getAbsolutePath());

        return f.exists();
    }

    /**
     * Constructs the cache file path for a given key.
     *
     * @param cacheKey the cache key
     * @return a {@code File} representing the target JSON file for the cache entry
     */
    private File getCacheFile(String cacheKey) {
        return new File(this.cachePath, cacheKey + ".json");
    }

    /**
     * Stores a serializable object in the cache using the provided cache key.
     * The object will be serialized as JSON and saved to disk.
     *
     * @param cacheKey the cache key to use for storage
     * @param item     the object to cache
     * @throws IOException if the object could not be written to disk
     */
    public void cache(String cacheKey, Object item) throws IOException {
        ObjectLoader.saveJSON(getCacheFile(cacheKey), item);
    }

    /**
     * Retrieves a previously cached object using the provided key.
     * If the cache entry is missing, a {@link CacheMissException} is thrown.
     * If the cache file cannot be read or parsed, a {@link CacheRetrievalException} is thrown.
     *
     * @param cacheKey the cache key to retrieve
     * @param clazz    the type of the object to load
     * @param <T>      the type parameter of the object
     * @return the deserialized object from cache
     * @throws CacheMissException       if the cache key is not found
     * @throws CacheRetrievalException if the file exists but cannot be loaded
     */
    public <T> T get(String cacheKey, Class<T> clazz) {
        if (!exists(cacheKey)) {
            throw new CacheMissException(cacheKey);
        }

        try {
            return ObjectLoader.load(getCacheFile(cacheKey), clazz);
        } catch (IOException ex) {
            ex.printStackTrace();
            throw new CacheRetrievalException(cacheKey, ex);
        }
    }

    /**
     * Deletes a cache file associated with the given key.
     *
     * @param cacheKey the cache key to remove
     * @return {@code true} if the file was deleted successfully, {@code false} otherwise
     */
    public boolean clear(String cacheKey) {
        File file = getCacheFile(cacheKey);
        return file.exists() && file.delete();
    }

    /**
     * Base class for all cache-related runtime exceptions.
     */
    public static class CacheAccessException extends RuntimeException {

        /**
         * Constructs a {@code CacheAccessException} with the given message.
         *
         * @param message the error message
         */
        public CacheAccessException(String message) {
            super(message);
        }

        /**
         * Constructs a {@code CacheAccessException} with the given message and cause.
         *
         * @param message the error message
         * @param ex      the underlying exception cause
         */
        public CacheAccessException(String message, Exception ex) {
            super(message, ex);
        }
    }

    /**
     * Exception thrown when a requested cache key is not present in the cache.
     */
    public static class CacheMissException extends CacheAccessException {

        /**
         * Constructs a {@code CacheMissException} for a missing cache key.
         *
         * @param cacheKey the key that was not found
         */
        public CacheMissException(String cacheKey) {
            super("CacheKey " + cacheKey + " not present in cache");
        }
    }

    /**
     * Exception thrown when a cache file exists but cannot be deserialized or read.
     */
    public static class CacheRetrievalException extends CacheAccessException {

        /**
         * Constructs a {@code CacheRetrievalException} for a failed cache retrieval.
         *
         * @param cacheKey the key that could not be loaded
         * @param ex       the underlying exception cause
         */
        public CacheRetrievalException(String cacheKey, Exception ex) {
            super("CacheKey " + cacheKey + " not present in cache", ex);
        }
    }
}
