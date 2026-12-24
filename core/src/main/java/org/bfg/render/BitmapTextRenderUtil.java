package org.bfg.render;

import org.bfg.generate.BitmapFont;
import org.bfg.generate.GlyphInfo;

import java.util.Objects;

/**
 * Utility for rendering text using a {@link BitmapFont} with a generic graphics backend.
 */
public final class BitmapTextRenderUtil {

    /**
     * Renders a single line of text using the given glyph renderer. The text must only contain characters included
     * in the font.
     *
     * @param font     The bitmap font, must not be {@code null}.
     * @param text     The text to render, must not be {@code null}.
     * @param x        The starting X coordinate of the text.
     * @param y        The starting Y coordinate of the text.
     * @param scale    The scale factor for the glyph sizes and positioning.
     * @param renderer The glyph renderer, must not be {@code null}.
     */
    public static void render(BitmapFont font, String text, float x, float y, float scale,
                              IBitmapGlyphRenderer renderer) {
        Objects.requireNonNull(font);
        Objects.requireNonNull(text);
        Objects.requireNonNull(renderer);

        float currentX = x;
        for (int index = 0; index < text.length(); index++) {
            final char c = text.charAt(index);
            final GlyphInfo glyphInfo = font.getGlyphInfo(c);
            if (glyphInfo == null)
                throw new NullPointerException("The font does not contain a glyph for character '" + c + "'");

            final float width = glyphInfo.width * scale;
            final float height = glyphInfo.height * scale;

            renderer.renderGlyph(glyphInfo, currentX, y, width, height);
            currentX += width;
        }
    }
}
