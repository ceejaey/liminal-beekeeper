package uk.co.aduffy.devtooling.liminalbeekeeper.ui.swing.icons;

import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.Icon;
import javax.swing.UIManager;

/**
 * Paints a single Font Awesome glyph as a Swing {@link Icon}.
 */
final class FontAwesomeGlyphIcon implements Icon {

    private final char codepoint;
    private final int sizePx;
    private final Color fixedColor;

    FontAwesomeGlyphIcon(char codepoint, int sizePx, Color fixedColor) {
        this.codepoint = codepoint;
        this.sizePx = sizePx;
        this.fixedColor = fixedColor;
    }

    @Override
    public void paintIcon(Component c, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

            Font font = FontAwesomeFonts.deriveFont(sizePx);
            g2.setFont(font);
            g2.setColor(resolveColor(c));

            FontMetrics fm = g2.getFontMetrics();
            String glyph = String.valueOf(codepoint);
            int textWidth = fm.stringWidth(glyph);
            int textX = x + (sizePx - textWidth) / 2;
            int textY = y + (sizePx - fm.getHeight()) / 2 + fm.getAscent();
            g2.drawString(glyph, textX, textY);
        } finally {
            g2.dispose();
        }
    }

    private Color resolveColor(Component c) {
        if (fixedColor != null) {
            return fixedColor;
        }
        if (c != null && !c.isEnabled()) {
            Color disabled = UIManager.getColor("Label.disabledForeground");
            if (disabled != null) {
                return disabled;
            }
        }
        if (c != null) {
            return c.getForeground();
        }
        Color fallback = UIManager.getColor("Label.foreground");
        return fallback != null ? fallback : Color.BLACK;
    }

    @Override
    public int getIconWidth() {
        return sizePx;
    }

    @Override
    public int getIconHeight() {
        return sizePx;
    }
}
