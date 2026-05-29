package uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.icons;

import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Loads and registers the Font Awesome 6 Solid webfont from the classpath.
 */
public final class FontAwesomeFonts {

    static final String SOLID_TTF_PATH =
            "/META-INF/resources/webjars/fortawesome__fontawesome-free/6.5.2/webfonts/fa-solid-900.ttf";

    private static Font baseFont;
    private static final Map<Integer, Font> sizedFonts = new ConcurrentHashMap<>();

    private FontAwesomeFonts() {
    }

    public static synchronized void ensureLoaded() {
        if (baseFont != null) {
            return;
        }
        try (InputStream in = FontAwesomeFonts.class.getResourceAsStream(SOLID_TTF_PATH)) {
            if (in == null) {
                throw new IllegalStateException(
                        "Font Awesome solid font not found on classpath: " + SOLID_TTF_PATH);
            }
            baseFont = Font.createFont(Font.TRUETYPE_FONT, in);
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(baseFont);
        } catch (IOException | java.awt.FontFormatException e) {
            throw new IllegalStateException("Failed to load Font Awesome solid font", e);
        }
    }

    static Font deriveFont(int sizePx) {
        ensureLoaded();
        return sizedFonts.computeIfAbsent(sizePx, size -> baseFont.deriveFont(Font.PLAIN, (float) size));
    }
}
