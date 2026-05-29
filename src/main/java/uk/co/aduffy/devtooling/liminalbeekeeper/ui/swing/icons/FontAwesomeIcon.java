package uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.icons;

import java.awt.Color;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.swing.Icon;

/**
 * Font Awesome 6 Solid icons for Swing UI components.
 */
public enum FontAwesomeIcon {

    FA_ANGLES_LEFT('\uf100'),
    FA_ANGLES_RIGHT('\uf101'),
    FA_CALENDAR_DAYS('\uf073'),
    FA_CHEVRON_DOWN('\uf078'),
    FA_CHEVRON_UP('\uf077'),
    FA_CLOCK('\uf017'),
    FA_CLOCK_ROTATE_LEFT('\uf1da'),
    FA_CODE('\uf121'),
    FA_PENCIL('\uf303'),
    FA_SEARCH('\uf002'),
    FA_USERS('\uf0c0'),
    ;

    private static final int DEFAULT_SIZE_PX = 16;
    private static final Map<CacheKey, Icon> ICON_CACHE = new ConcurrentHashMap<>();

    private final char codepoint;

    FontAwesomeIcon(char codepoint) {
        this.codepoint = codepoint;
    }

    public Icon getIcon() {
        return getIcon(DEFAULT_SIZE_PX);
    }

    public Icon getIcon(int sizePx) {
        return getIcon(sizePx, null);
    }

    public Icon getIcon(int sizePx, Color color) {
        CacheKey key = new CacheKey(this, sizePx, color);
        return ICON_CACHE.computeIfAbsent(key, k -> new FontAwesomeGlyphIcon(codepoint, sizePx, color));
    }

    private record CacheKey(FontAwesomeIcon icon, int sizePx, Color color) {
    }
}
