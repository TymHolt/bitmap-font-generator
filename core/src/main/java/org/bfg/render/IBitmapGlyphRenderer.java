package org.bfg.render;

import org.bfg.generate.GlyphInfo;

/**
 * A callback for rendering individual bitmap font glyphs using a graphics backend.
 */
public interface IBitmapGlyphRenderer {

    /**
     * Renders the given glyph at the specified position and size.
     *
     * @param glyphInfo The glyph metadata containing the atlas coordinates.
     * @param x         The X coordinate to render the glyph at.
     * @param y         The Y coordinate to render the glyph at.
     * @param width     The width of the glyph to render.
     * @param height    The height of the glyph to render.
     */
    void renderGlyph(GlyphInfo glyphInfo, float x, float y, float width, float height);
}
