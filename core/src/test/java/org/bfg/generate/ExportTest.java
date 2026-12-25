package org.bfg.generate;

import org.bfg.TestAtlas;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ExportTest {

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void exportsFontAndGlyphMetadata(boolean exportUV) throws Exception {
        final BitmapFont<TestAtlas> font = createFont();
        final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        Export.export(outputStream, font, exportUV);

        final Element root = DocumentBuilderFactory.newInstance().newDocumentBuilder()
            .parse(new ByteArrayInputStream(outputStream.toByteArray())).getDocumentElement();
        assertEquals("font", root.getTagName());
        assertEquals("2", root.getAttribute("leading"));
        assertEquals("10", root.getAttribute("ascent"));
        assertEquals("3", root.getAttribute("descent"));
        assertEquals("true", root.getAttribute("invertedYAxis"));

        final NodeList glyphs = root.getElementsByTagName("glyph");
        assertEquals(2, glyphs.getLength());
        for (int i = 0; i < glyphs.getLength(); i++) {
            final GlyphInfo expected = font.getGlyphInfo((char) ('A' + i));
            final Element glyph = (Element) glyphs.item(i);
            assertEquals(Integer.toString(expected.charValue), glyph.getAttribute("id"));
            assertEquals(Integer.toString(expected.x), glyph.getAttribute("x"));
            assertEquals(Integer.toString(expected.y), glyph.getAttribute("y"));
            assertEquals(Integer.toString(expected.width), glyph.getAttribute("width"));
            assertEquals(Integer.toString(expected.height), glyph.getAttribute("height"));

            for (String attribute : new String[] {"u", "v", "uWidth", "vHeight"})
                assertEquals(exportUV, glyph.hasAttribute(attribute));

            if (exportUV) {
                assertEquals(Float.toString(expected.u), glyph.getAttribute("u"));
                assertEquals(Float.toString(expected.v), glyph.getAttribute("v"));
                assertEquals(Float.toString(expected.uWidth), glyph.getAttribute("uWidth"));
                assertEquals(Float.toString(expected.vHeight), glyph.getAttribute("vHeight"));
            }
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void reimportsExportedMetadata(boolean exportUV) throws IOException {
        final BitmapFont<TestAtlas> original = createFont();
        final ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

        Export.export(outputStream, original, exportUV);
        final BitmapFont<TestAtlas> imported = Import.reimport(original.getAtlas(),
            new ByteArrayInputStream(outputStream.toByteArray()));

        assertSame(original.getAtlas(), imported.getAtlas());
        assertEquals(original.getLeading(), imported.getLeading());
        assertEquals(original.getAscent(), imported.getAscent());
        assertEquals(original.getDescent(), imported.getDescent());
        assertEquals(original.getMaxGlyphWidth(), imported.getMaxGlyphWidth());
        assertEquals(original.getMaxGlyphHeight(), imported.getMaxGlyphHeight());
        assertEquals(original.isYAxisInverted(), imported.isYAxisInverted());
        assertEquals(original.getRange().lowEnd, imported.getRange().lowEnd);
        assertEquals(original.getRange().highEnd, imported.getRange().highEnd);

        for (char character = 'A'; character <= 'B'; character++) {
            final GlyphInfo expected = original.getGlyphInfo(character);
            final GlyphInfo actual = imported.getGlyphInfo(character);
            assertEquals(expected.charValue, actual.charValue);
            assertEquals(expected.x, actual.x);
            assertEquals(expected.y, actual.y);
            assertEquals(expected.width, actual.width);
            assertEquals(expected.height, actual.height);
            assertEquals(expected.u, actual.u);
            assertEquals(expected.v, actual.v);
            assertEquals(expected.uWidth, actual.uWidth);
            assertEquals(expected.vHeight, actual.vHeight);
        }
    }

    private static BitmapFont<TestAtlas> createFont() {
        final TestAtlas atlas = new TestAtlas(32, 32);
        final GlyphRange range = new GlyphRange('A', 'B');
        final GlyphInfo[] infos = {
            new GlyphInfo('A', 8, 28, 8, 12, 0.25f, 0.875f, 0.25f, 0.375f),
            new GlyphInfo('B', 0, 16, 4, 8, 0.0f, 0.5f, 0.125f, 0.25f)
        };

        return new BitmapFont<>(atlas, infos, range, 2, 10, 3, 8, 12, true);
    }
}
