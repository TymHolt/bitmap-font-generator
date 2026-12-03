package org.bfg.generate;

import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.imageio.ImageIO;
import javax.xml.parsers.DocumentBuilderFactory;
import java.awt.Font;
import java.awt.image.BufferedImage;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExportTest {

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void exportsPngAndGlyphMetadata(boolean exportUv, @TempDir Path directory) throws Exception {
        final Font font = new Font(Font.DIALOG, Font.PLAIN, 20);
        final BitmapFont bitmapFont = BitmapFontGenerator.generate(font, new GlyphRange('A', 'C'), false, false);
        final Path imageFile = directory.resolve("atlas.png");
        final Path xmlFile = directory.resolve("atlas.xml");

        Export.export(imageFile.toFile(), xmlFile.toFile(), bitmapFont, exportUv);

        final BufferedImage exportedAtlas = ImageIO.read(imageFile.toFile());
        assertEquals(bitmapFont.getAtlasImage().getWidth(), exportedAtlas.getWidth());
        assertEquals(bitmapFont.getAtlasImage().getHeight(), exportedAtlas.getHeight());

        final Element root = DocumentBuilderFactory.newInstance().newDocumentBuilder()
                .parse(xmlFile.toFile()).getDocumentElement();
        assertEquals("font", root.getTagName());

        final NodeList glyphs = root.getElementsByTagName("glyph");
        final String[] expectedIds = {"65", "66", "67"};
        assertEquals(expectedIds.length, glyphs.getLength());
        for (int i = 0; i < expectedIds.length; i++) {
            final Element glyph = (Element) glyphs.item(i);
            assertEquals(expectedIds[i], glyph.getAttribute("id"));
            for (String attribute : new String[] {"u", "v", "uWidth", "vHeight"}) {
                assertEquals(exportUv, glyph.hasAttribute(attribute), attribute + " on glyph " + expectedIds[i]);
            }
        }
    }
}
