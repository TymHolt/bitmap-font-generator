package org.bfg.backend.awt;

import org.bfg.generate.BitmapFont;
import org.bfg.generate.GlyphInfo;
import org.bfg.generate.GlyphRange;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.Objects;

/**
 * A factory for {@link BitmapFont} generation.
 * <p>
 * Renders an atlas image and generates the glyph infos for the given settings.
 */
public final class BitmapFontGenerator {

    /**
     * Renders the given font with the given settings and generates glyph and font metadata. The glyph coordinates have
     * a default origin {@code (0, 0)} in the top-left corner.
     *
     * @param font         The font, must not be {@code null}
     * @param range        The range of characters to include, must not be {@code null}
     * @param antiAliased  If the rendered font should use antialiasing.
     * @param invertYAxis  If the Y-axis of the glyph coordinates should be inverted.
     * @return A new {@link BitmapFont} containing all data.
     */
    public static BitmapFont<AwtBitmapAtlas> generate(Font font, GlyphRange range, boolean antiAliased,
        boolean invertYAxis) {
        Objects.requireNonNull(font, "Font is null");
        Objects.requireNonNull(range, "Range is null");

        // Init small atlas here, so the loop can always free resources at the beginning
        int atlasWidth = 1;
        int atlasHeight = 1;
        BufferedImage atlasImage = createAtlasImage(atlasWidth, atlasHeight);
        Graphics2D atlasGraphics = atlasImage.createGraphics();
        FontMetrics fontMetrics = atlasGraphics.getFontMetrics();
        int maxGlyphWidth = 1;
        int maxGlyphHeight = 1;
        int glyphsPerRow = 0;

        // Find atlas size to fit all glyphs (power of 2 for textures)
        while (true) {
            // Free and init resources
            atlasGraphics.dispose();
            atlasWidth *= 2;
            atlasHeight *= 2;
            atlasImage = createAtlasImage(atlasWidth, atlasHeight);
            atlasGraphics = atlasImage.createGraphics();
            atlasGraphics.setFont(font);
            fontMetrics = atlasGraphics.getFontMetrics();

            // Determine max glyph size
            maxGlyphHeight = fontMetrics.getMaxAscent() + fontMetrics.getMaxDescent();
            // int is important. Otherwise, infinite loop if range.highEnd is maximum value.
            for (int charCode = range.lowEnd; charCode <= range.highEnd; charCode++)
                maxGlyphWidth = Math.max(maxGlyphWidth, fontMetrics.charWidth((char) charCode));

            // Check if atlas fits all glyphs
            glyphsPerRow = atlasWidth / maxGlyphWidth;
            final float requiredRowsFloat = (float) range.getCount() / (float) glyphsPerRow;
            final int requiredRows = (int) Math.ceil(requiredRowsFloat);
            final int requiredHeight = requiredRows * maxGlyphHeight;

            // Atlas size is enough -> break loop
            if (requiredHeight < atlasHeight && glyphsPerRow != 0)
                break;
        }

        clear(atlasGraphics, atlasWidth, atlasHeight);
        atlasGraphics.setColor(Color.WHITE);
        setAntiAliased(atlasGraphics, antiAliased);
        final GlyphInfo[] glyphInfos = new GlyphInfo[range.getCount()];

        // Render glyphs to atlas
        // int is important. Otherwise, infinite loop if range.highEnd is maximum value.
        for (int charCode = range.lowEnd; charCode <= range.highEnd; charCode++) {
            final char character = (char) charCode;
            // TODO Use GlyphMetrics for accuracy and for advance value

            final int glyphIndex = charCode - range.lowEnd;
            final int column = glyphIndex % glyphsPerRow;
            final int row = glyphIndex / glyphsPerRow;
            final int atlasX = column * maxGlyphWidth;
            final int atlasY = row * maxGlyphHeight;
            final int baseline = fontMetrics.getMaxAscent() + atlasY;

            atlasGraphics.drawString(String.valueOf(character), atlasX, baseline);

            final int realY = invertYAxis ? atlasHeight - atlasY : atlasY;
            final int glyphWidth = fontMetrics.charWidth(character);
            final int glyphHeight = maxGlyphHeight;
            final float u = (float) atlasX / (float) atlasWidth;
            final float v = (float) realY / (float) atlasHeight;
            final float uWidth = (float) glyphWidth / (float) atlasWidth;
            final float vHeight = (float) glyphHeight / (float) atlasHeight;

            glyphInfos[glyphIndex] = new GlyphInfo(character, atlasX, realY, glyphWidth, glyphHeight, u, v, uWidth, vHeight);
        }

        atlasGraphics.dispose();
        return new BitmapFont<>(new AwtBitmapAtlas(atlasImage), glyphInfos, range, fontMetrics.getLeading(),
            fontMetrics.getAscent(), fontMetrics.getDescent(), maxGlyphWidth, maxGlyphHeight, invertYAxis);
    }

    private static BufferedImage createAtlasImage(int width, int height) {
        return new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
    }

    private static void setAntiAliased(Graphics2D graphics, boolean antiAliased) {
        if (antiAliased)
            graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_GASP);
    }

    private static void clear(Graphics2D graphics, int width, int height) {
        graphics.setColor(Color.BLACK);
        graphics.fillRect(0, 0, width, height);
    }
}
