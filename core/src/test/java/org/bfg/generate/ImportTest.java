package org.bfg.generate;

import org.bfg.backend.awt.AwtBitmapAtlas;
import org.bfg.backend.awt.AwtExport;
import org.bfg.backend.awt.AwtImport;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.awt.Font;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class ImportTest {

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void reimportsAnExportedFontWithoutUvAttributes(boolean invertedYAxis, @TempDir Path directory)
            throws IOException {
        final Font font = new Font(Font.DIALOG, Font.PLAIN, 20);
        final GlyphRange range = new GlyphRange('A', 'C');
        final BitmapFont<AwtBitmapAtlas> original = BitmapFontGenerator.generate(font, range, false, invertedYAxis);
        final File imageFile = directory.resolve("atlas.png").toFile();
        final File dataFile = directory.resolve("atlas.xml").toFile();

        AwtExport.export(imageFile, dataFile, original, false);
        final BitmapFont<AwtBitmapAtlas> imported = AwtImport.reimport(imageFile, dataFile);

        assertEquals(original.getLeading(), imported.getLeading());
        assertEquals(original.getAscent(), imported.getAscent());
        assertEquals(original.getDescent(), imported.getDescent());
        assertEquals(original.getMaxGlyphWidth(), imported.getMaxGlyphWidth());
        assertEquals(original.getMaxGlyphHeight(), imported.getMaxGlyphHeight());
        assertEquals(invertedYAxis, imported.isYAxisInverted());
        assertEquals(range.lowEnd, imported.getRange().lowEnd);
        assertEquals(range.highEnd, imported.getRange().highEnd);

        final BufferedImage originalAtlas = original.getAtlas().getImage();
        final BufferedImage importedAtlas = imported.getAtlas().getImage();
        final int width = originalAtlas.getWidth();
        final int height = originalAtlas.getHeight();
        assertEquals(width, importedAtlas.getWidth());
        assertEquals(height, importedAtlas.getHeight());
        assertArrayEquals(originalAtlas.getRGB(0, 0, width, height, null, 0, width),
                importedAtlas.getRGB(0, 0, width, height, null, 0, width));

        for (char character = 'A'; character <= 'C'; character++) {
            final GlyphInfo expected = original.getGlyphInfo(character);
            final GlyphInfo actual = imported.getGlyphInfo(character);
            final String glyphLabel = "Glyph " + character;
            assertNotNull(actual, glyphLabel);
            assertEquals(expected.charValue, actual.charValue, glyphLabel);
            assertEquals(expected.x, actual.x, glyphLabel);
            assertEquals(expected.y, actual.y, glyphLabel);
            assertEquals(expected.width, actual.width, glyphLabel);
            assertEquals(expected.height, actual.height, glyphLabel);
            assertEquals(expected.u, actual.u, glyphLabel);
            assertEquals(expected.v, actual.v, glyphLabel);
            assertEquals(expected.uWidth, actual.uWidth, glyphLabel);
            assertEquals(expected.vHeight, actual.vHeight, glyphLabel);
        }
    }
}
