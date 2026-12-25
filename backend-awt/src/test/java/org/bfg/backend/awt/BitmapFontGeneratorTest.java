package org.bfg.backend.awt;

import org.bfg.generate.BitmapFont;
import org.bfg.generate.GlyphInfo;
import org.bfg.generate.GlyphRange;
import org.junit.jupiter.api.Test;

import java.awt.Font;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BitmapFontGeneratorTest {

    @Test
    void generatesGlyphsForTheInclusiveRangeWithinTheAtlas() {
        final Font font = new Font(Font.DIALOG, Font.PLAIN, 20);
        final BitmapFont<AwtBitmapAtlas> bitmapFont = BitmapFontGenerator.generate(font, new GlyphRange('A', 'C'), false, false);
        final BufferedImage atlas = bitmapFont.getAtlas().getImage();

        assertNotNull(atlas);
        assertEquals(atlas.getWidth(), bitmapFont.getAtlas().getWidth());
        assertEquals(atlas.getHeight(), bitmapFont.getAtlas().getHeight());
        assertEquals(3, bitmapFont.getRange().getCount());
        assertNull(bitmapFont.getGlyphInfo('@'));
        assertNull(bitmapFont.getGlyphInfo('D'));

        for (char character : new char[] {'A', 'B', 'C'}) {
            final GlyphInfo glyph = bitmapFont.getGlyphInfo(character);
            assertNotNull(glyph, "Missing glyph for " + character);
            assertEquals(character, glyph.charValue);
            assertTrue(glyph.x >= 0 && glyph.width > 0 && glyph.x + glyph.width <= atlas.getWidth(),
                    "Glyph exceeds horizontal atlas bounds for " + character);
            assertTrue(glyph.y >= 0 && glyph.height > 0 && glyph.y + glyph.height <= atlas.getHeight(),
                    "Glyph exceeds vertical atlas bounds for " + character);
        }
    }

    @Test
    void invertsGlyphYCoordinatesWithoutChangingTheAtlas() {
        final Font font = new Font(Font.DIALOG, Font.PLAIN, 20);
        final GlyphRange range = new GlyphRange('A', 'Z');
        final BitmapFont<AwtBitmapAtlas> normal = BitmapFontGenerator.generate(font, range, false, false);
        final BitmapFont<AwtBitmapAtlas> inverted = BitmapFontGenerator.generate(font, range, false, true);
        final BufferedImage normalAtlas = normal.getAtlas().getImage();
        final BufferedImage invertedAtlas = inverted.getAtlas().getImage();
        final int atlasWidth = normalAtlas.getWidth();
        final int atlasHeight = normalAtlas.getHeight();

        assertTrue(normal.getGlyphInfo('Z').y > normal.getGlyphInfo('A').y, "Expected multiple atlas rows");
        assertEquals(atlasWidth, invertedAtlas.getWidth());
        assertEquals(atlasHeight, invertedAtlas.getHeight());
        assertArrayEquals(normalAtlas.getRGB(0, 0, atlasWidth, atlasHeight, null, 0, atlasWidth),
                invertedAtlas.getRGB(0, 0, atlasWidth, atlasHeight, null, 0, atlasWidth));

        for (char character = 'A'; character <= 'Z'; character++) {
            final GlyphInfo normalGlyph = normal.getGlyphInfo(character);
            final GlyphInfo invertedGlyph = inverted.getGlyphInfo(character);
            final int expectedY = atlasHeight - normalGlyph.y;
            final String glyphLabel = "Glyph " + character;

            assertEquals(normalGlyph.x, invertedGlyph.x, glyphLabel);
            assertEquals(normalGlyph.width, invertedGlyph.width, glyphLabel);
            assertEquals(normalGlyph.height, invertedGlyph.height, glyphLabel);
            assertEquals(normalGlyph.u, invertedGlyph.u, glyphLabel);
            assertEquals(expectedY, invertedGlyph.y, glyphLabel);
            assertEquals((float) expectedY / atlasHeight, invertedGlyph.v, 0.000001f, glyphLabel);
        }
    }
}
