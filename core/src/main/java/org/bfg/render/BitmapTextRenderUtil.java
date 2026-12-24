package org.bfg.render;

import org.bfg.generate.BitmapFont;
import org.bfg.generate.GlyphInfo;

import java.util.Objects;

/**
 * Utility for rendering text using a {@link BitmapFont} with a generic graphics backend.
 */
public final class BitmapTextRenderUtil {

    private final Character replacement;
    private final IBitmapGlyphRenderer renderer;

    /**
     * Creates a text rendering utility with the given replacement character and glyph renderer.
     *
     * @param replacement The character to use for missing glyphs or {@code null} to skip them. Missing glyphs are
     *                    also skipped if the replacement character is not included in the font.
     * @param renderer    The glyph renderer, must not be {@code null}.
     */
    public BitmapTextRenderUtil(Character replacement, IBitmapGlyphRenderer renderer) {
        Objects.requireNonNull(renderer);
        this.replacement = replacement;
        this.renderer = renderer;
    }

    /**
     * Renders text using the configured glyph renderer. Line breaks ({@code \n} and {@code \r\n}) are supported and
     * will be rendered as a new line. Missing glyphs are replaced with the configured replacement character or skipped.
     * <p>
     * Rendering coordinates use a Y-axis that increases downwards. The graphics backend is responsible for transforming
     * these coordinates if needed. The generated font may have inverted coordinates for the atlas access, but this has
     * no effect on the rendering coordinates.
     *
     * @param font  The bitmap font, must not be {@code null}.
     * @param text  The text to render, must not be {@code null}.
     * @param x     The starting X coordinate of the text.
     * @param y     The starting Y coordinate of the text.
     * @param scale The scale factor for the glyph sizes and positioning.
     */
    public void render(BitmapFont font, String text, float x, float y, float scale) {
        Objects.requireNonNull(font);
        Objects.requireNonNull(text);

        final float lineHeight = (font.getMaxGlyphSize().height + font.getLeading()) * scale;
        float currentX = x;
        float currentY = y;
        for (int index = 0; index < text.length(); index++) {
            final char c = text.charAt(index);
            if (c == '\r')
                continue;

            if (c == '\n') {
                currentX = x;
                currentY += lineHeight;
                continue;
            }

            GlyphInfo glyphInfo = font.getGlyphInfo(c);
            if (glyphInfo == null && this.replacement != null)
                glyphInfo = font.getGlyphInfo(this.replacement);

            if (glyphInfo == null)
                continue;

            final float width = glyphInfo.width * scale;
            final float height = glyphInfo.height * scale;

            this.renderer.renderGlyph(glyphInfo, currentX, currentY, width, height);
            currentX += width;
        }
    }
}
