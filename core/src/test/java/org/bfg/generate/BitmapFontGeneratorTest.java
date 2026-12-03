package org.bfg.generate;

import org.junit.jupiter.api.Test;

import java.awt.Font;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BitmapFontGeneratorTest {

    @Test
    void generatesGlyphsForTheInclusiveRangeWithinTheAtlas() {
        final Font font = new Font(Font.DIALOG, Font.PLAIN, 20);
        final BitmapFont bitmapFont = BitmapFontGenerator.generate(font, new GlyphRange('A', 'C'), false, false);
        final BufferedImage atlas = bitmapFont.getAtlasImage();

        assertNotNull(atlas);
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
}
