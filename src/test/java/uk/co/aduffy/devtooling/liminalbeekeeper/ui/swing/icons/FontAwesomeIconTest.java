package uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.icons;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import javax.swing.Icon;
import javax.swing.JLabel;

import org.junit.jupiter.api.Test;

class FontAwesomeIconTest {

    @Test
    void ensureLoaded_doesNotThrow() {
        FontAwesomeFonts.ensureLoaded();
    }

    @Test
    void getIcon_returnsExpectedDimensions() {
        FontAwesomeFonts.ensureLoaded();
        Icon icon = FontAwesomeIcon.FA_PENCIL.getIcon(16);
        assertEquals(16, icon.getIconWidth());
        assertEquals(16, icon.getIconHeight());
    }

    @Test
    void detailPanelToggleIcons_returnExpectedDimensions() {
        FontAwesomeFonts.ensureLoaded();
        assertEquals(14, FontAwesomeIcon.FA_ANGLES_LEFT.getIcon(14).getIconWidth());
        assertEquals(14, FontAwesomeIcon.FA_ANGLES_RIGHT.getIcon(14).getIconHeight());
    }

    @Test
    void paintIcon_drawsVisibleGlyph() {
        FontAwesomeFonts.ensureLoaded();
        Icon icon = FontAwesomeIcon.FA_PENCIL.getIcon(16);
        BufferedImage image = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            JLabel host = new JLabel();
            host.setForeground(Color.BLACK);
            icon.paintIcon(host, g, 0, 0);
        } finally {
            g.dispose();
        }
        boolean anyOpaque = false;
        for (int y = 0; y < 16 && !anyOpaque; y++) {
            for (int x = 0; x < 16; x++) {
                if ((image.getRGB(x, y) >>> 24) != 0) {
                    anyOpaque = true;
                    break;
                }
            }
        }
        assertTrue(anyOpaque, "expected glyph pixels to be painted");
    }
}
