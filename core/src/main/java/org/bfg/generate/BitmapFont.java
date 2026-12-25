package org.bfg.generate;

import java.util.Objects;

/**
 * A representation of a bitmap font, containing a rendered atlas and the corresponding glyph metrics.
 * The atlas and glyph metrics array are stored without copying.
 *
 * @param <T> The type of the rendered bitmap atlas.
 */
public final class BitmapFont<T extends IBitmapAtlas> {

    private final T atlas;
    private final GlyphInfo[] infos;
    private final GlyphRange range;
    private final int leading, ascent, descent;
    private final int maxGlyphWidth, maxGlyphHeight;
    private final boolean invertedYAxis;

    /**
     * Creates a bitmap font object with the given data. The data is only verified on a basic level.
     *
     * @param atlas          The atlas containing the rendered glyphs. Must not be {@code null}.
     * @param infos          The glyph metrics, ordered by character code from the lower to the upper bound of the
     *                       range, both inclusive. Must not be {@code null}.
     * @param range          The range of glyphs contained in the font. Must not be {@code null}.
     * @param leading        The inter-line spacing of the font. Must be {@code >= 0}.
     * @param ascent         The typical glyph size above the text baseline. Must be {@code >= 0}.
     * @param descent        The typical glyph size beneath the text baseline. Must be {@code >= 0}.
     * @param maxGlyphWidth  The maximum width of a glyph.
     * @param maxGlyphHeight The maximum height of a glyph.
     * @param invertedYAxis  If the glyph coordinates are inverted on the Y-axis.
     * @throws NullPointerException     If any required argument is {@code null}.
     * @throws IllegalArgumentException If the number of glyphs does not match the range or leading, ascent or descent
     *                                  is negative.
     */
    public BitmapFont(T atlas, GlyphInfo[] infos, GlyphRange range, int leading, int ascent, int descent,
       int maxGlyphWidth, int maxGlyphHeight, boolean invertedYAxis) {
        Objects.requireNonNull(atlas);
        this.atlas = atlas;

        Objects.requireNonNull(infos);
        this.infos = infos;

        Objects.requireNonNull(range);
        if (range.getCount() != infos.length)
            throw new IllegalArgumentException("Range mismatch");
        this.range = range;

        if (leading < 0 || ascent < 0 || descent < 0)
            throw new IllegalArgumentException("Value us negative");
        this.leading = leading;
        this.ascent = ascent;
        this.descent = descent;

        this.maxGlyphWidth = maxGlyphWidth;
        this.maxGlyphHeight = maxGlyphHeight;

        this.invertedYAxis = invertedYAxis;
    }

    /**
     * Returns the metrics for the given character.
     *
     * @param c The character to get the metrics for.
     * @return The corresponding {@link GlyphInfo} for the given character. Returns {@code null} if {@code c}
     *         is not included in this font.
     */
    public GlyphInfo getGlyphInfo(char c) {
        if (!this.range.contains(c))
            return null;

        return this.infos[c - this.range.lowEnd];
    }

    /**
     * Returns the interline spacing between text lines, meaning the distance between on glyphs ascent and another
     * glyphs descent.
     *
     * @return The fonts leading in pixels.
     */
    public int getLeading() {
        return this.leading;
    }

    /**
     * Returns the typical ascent of a glyph, meaning the distance from the text baseline to the glyphs top.
     *
     * @return The typical ascent of a glyph in pixels.
     */
    public int getAscent() {
        return this.ascent;
    }

    /**
     * Returns the typical descent of a glyph, meaning the distance from the text baseline to the glyphs bottom.
     *
     * @return The typical descent of a glyph in pixels.
     */
    public int getDescent() {
        return this.descent;
    }

    /**
     * Returns the range of generated glyphs in this font, having a lower and higher bound.
     *
     * @return The {@link GlyphRange} contained in this font, never {@code null}.
     */
    public GlyphRange getRange() {
        return this.range;
    }

    /**
     * Returns the rendered bitmap atlas that contains all glyphs.
     *
     * @return The atlas stored in this font.
     */
    public T getAtlas() {
        return this.atlas;
    }

    /**
     * Returns the maximum width of a glyph in this font.
     *
     * @return The maximum glyph width in pixels.
     */
    public int getMaxGlyphWidth() {
        return this.maxGlyphWidth;
    }

    /**
     * Returns the maximum height of a glyph in this font.
     *
     * @return The maximum glyph height in pixels.
     */
    public int getMaxGlyphHeight() {
        return this.maxGlyphHeight;
    }

    /**
     * Returns whether the glyph coordinates are inverted on the Y-axis.
     *
     * @return If the glyph coordinates are inverted on the Y-axis.
     */
    public boolean isYAxisInverted() {
        return this.invertedYAxis;
    }
}
