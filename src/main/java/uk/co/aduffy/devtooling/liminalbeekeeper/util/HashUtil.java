package uk.co.aduffy.devtooling.liminalbeekeeper.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Utility for computing digests of strings, used for stable cache keys and identifiers.
 */
public class HashUtil {

    private HashUtil() {
        // Prevent instantiation
    }

    /**
     * Returns the MD5 hex digest of the given string, using UTF-8 encoding.
     *
     * @param jql the input text to hash
     * @return lowercase hexadecimal digest
     * @throws RuntimeException if the MD5 algorithm is not available
     */
    public static String hash(String jql) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] digest = md.digest(jql.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 algorithm not available", e);
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
