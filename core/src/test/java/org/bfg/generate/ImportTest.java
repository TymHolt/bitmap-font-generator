package org.bfg.generate;

import org.bfg.TestAtlas;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImportTest {

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void importsGlyphMetadataWithoutImageDependencies(boolean invertedYAxis) throws IOException {
        final TestAtlas atlas = new TestAtlas(32, 32);
        final int y = invertedYAxis ? 28 : 4;
        final String xml = """
            <font leading="2" ascent="10" descent="3" invertedYAxis="%s">
                <glyph id="66" x="0" y="16" width="4" height="8" u="0.9"/>
                <glyph id="65" x="8" y="%d" width="8" height="12"/>
            </font>
            """.formatted(invertedYAxis, y);

        final BitmapFont<TestAtlas> font = Import.reimport(atlas, createInputStream(xml));

        assertSame(atlas, font.getAtlas());
        assertEquals(2, font.getLeading());
        assertEquals(10, font.getAscent());
        assertEquals(3, font.getDescent());
        assertEquals(8, font.getMaxGlyphWidth());
        assertEquals(12, font.getMaxGlyphHeight());
        assertEquals(invertedYAxis, font.isYAxisInverted());
        assertEquals('A', font.getRange().lowEnd);
        assertEquals('B', font.getRange().highEnd);
        assertNull(font.getGlyphInfo('C'));

        final GlyphInfo a = font.getGlyphInfo('A');
        assertEquals('A', a.charValue);
        assertEquals(8, a.x);
        assertEquals(y, a.y);
        assertEquals(8, a.width);
        assertEquals(12, a.height);
        assertEquals(0.25f, a.u);
        assertEquals(invertedYAxis ? 0.875f : 0.125f, a.v);
        assertEquals(0.25f, a.uWidth);
        assertEquals(0.375f, a.vHeight);

        final GlyphInfo b = font.getGlyphInfo('B');
        assertEquals('B', b.charValue);
        assertEquals(0, b.x);
        assertEquals(16, b.y);
        assertEquals(4, b.width);
        assertEquals(8, b.height);
        assertEquals(0.0f, b.u);
        assertEquals(0.5f, b.v);
        assertEquals(0.125f, b.uWidth);
        assertEquals(0.25f, b.vHeight);
    }

    @Test
    void ignoresUnknownElementsAndDefaultsToNonInvertedYAxis() throws IOException {
        final String xml = """
            <font leading="0" ascent="10" descent="2">
                <unknown>
                    <glyph id="66"/>
                </unknown>
                <glyph id="65" x="0" y="0" width="8" height="12"/>
            </font>
            """;

        final BitmapFont<TestAtlas> font = Import.reimport(new TestAtlas(16, 16), createInputStream(xml));

        assertFalse(font.isYAxisInverted());
        assertEquals(1, font.getRange().getCount());
        assertEquals('A', font.getGlyphInfo('A').charValue);
        assertNull(font.getGlyphInfo('B'));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "",
        "<glyph id=\"65\" x=\"0\" y=\"0\" width=\"8\" height=\"12\"/>" +
            "<glyph id=\"65\" x=\"8\" y=\"0\" width=\"8\" height=\"12\"/>",
        "<glyph id=\"65\" x=\"0\" y=\"0\" width=\"8\" height=\"12\"/>" +
            "<glyph id=\"67\" x=\"8\" y=\"0\" width=\"8\" height=\"12\"/>",
        "<glyph id=\"65536\" x=\"0\" y=\"0\" width=\"8\" height=\"12\"/>",
        "<glyph id=\"65\" x=\"-1\" y=\"0\" width=\"8\" height=\"12\"/>",
        "<glyph id=\"65\" x=\"0\" y=\"0\" width=\"abc\" height=\"12\"/>",
        "<glyph id=\"65\" x=\"0\" y=\"0\" height=\"12\"/>",
        "<glyph id=\"65\" x=\"9\" y=\"0\" width=\"8\" height=\"12\"/>",
        "<glyph id=\"65\" x=\"0\" y=\"5\" width=\"8\" height=\"12\"/>"
    })
    void rejectsInvalidGlyphMetadata(String glyphs) {
        final String xml = "<font leading=\"0\" ascent=\"10\" descent=\"2\">" + glyphs + "</font>";

        assertThrows(IOException.class, () -> Import.reimport(new TestAtlas(16, 16), createInputStream(xml)));
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "leading=\"-1\" ascent=\"10\" descent=\"2\"",
        "leading=\"0\" descent=\"2\"",
        "leading=\"0\" ascent=\"10\" descent=\"2\" invertedYAxis=\"invalid\""
    })
    void rejectsInvalidFontMetadata(String attributes) {
        final String xml = "<font " + attributes + ">" +
            "<glyph id=\"65\" x=\"0\" y=\"0\" width=\"8\" height=\"12\"/></font>";

        assertThrows(IOException.class, () -> Import.reimport(new TestAtlas(16, 16), createInputStream(xml)));
    }

    @Test
    void rejectsInvalidRootElement() {
        final String xml = """
            <invalid leading="0" ascent="10" descent="2">
                <glyph id="65" x="0" y="0" width="8" height="12"/>
            </invalid>
            """;

        assertThrows(IOException.class, () -> Import.reimport(new TestAtlas(16, 16), createInputStream(xml)));
    }

    @Test
    void rejectsMalformedXml() {
        final String xml = """
            <font leading="0" ascent="10" descent="2">
                <glyph id="65" x="0" y="0" width="8" height="12"/>
            """;

        assertThrows(IOException.class, () -> Import.reimport(new TestAtlas(16, 16), createInputStream(xml)));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsInvalidAtlasDimensions(int size) {
        assertThrows(IllegalArgumentException.class,
            () -> Import.reimport(new TestAtlas(size, 16), createInputStream("")));
        assertThrows(IllegalArgumentException.class,
            () -> Import.reimport(new TestAtlas(16, size), createInputStream("")));
    }

    @ParameterizedTest
    @ValueSource(strings = {"<!DOCTYPE font>", "<!DOCTYPE font SYSTEM \"urn:bfg:test\">",
        "<!DOCTYPE font [<!ENTITY value 'test'>]>"})
    void rejectsDoctypeDeclarations(String declaration) {
        final String xml = declaration + "\n" + """
            <font leading="0" ascent="10" descent="2">
                <glyph id="65" x="0" y="0" width="8" height="12"/>
            </font>
            """;
        final IOException exception = assertThrows(IOException.class,
            () -> Import.reimport(new TestAtlas(16, 16), createInputStream(xml)));
        assertTrue(exception.getMessage().contains("DOCTYPE declarations are not supported"));
    }

    private static ByteArrayInputStream createInputStream(String xml) {
        return new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));
    }
}
