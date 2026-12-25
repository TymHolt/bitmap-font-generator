package org.bfg.render;

import org.bfg.generate.BitmapFont;
import org.bfg.generate.GlyphInfo;
import org.bfg.generate.GlyphRange;
import org.bfg.generate.IBitmapAtlas;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

class BitmapTextRenderUtilTest {

    @Test
    void rendersGlyphsAtCorrectPositions() {
        final BitmapFont<?> bitmapFont = createFont(false);
        final List<RenderedGlyph> renderedGlyphs = new ArrayList<>();
        final BitmapTextRenderUtil renderUtil = new BitmapTextRenderUtil(null,
                (glyphInfo, x, y, width, height) -> renderedGlyphs.add(new RenderedGlyph(glyphInfo, x, y, width, height)));

        renderUtil.render(bitmapFont, "AB", 10, 20, 1.0f);

        final GlyphInfo a = bitmapFont.getGlyphInfo('A');
        final GlyphInfo b = bitmapFont.getGlyphInfo('B');
        assertEquals(2, renderedGlyphs.size());
        assertEquals(new RenderedGlyph(a, 10, 20, a.width, a.height), renderedGlyphs.get(0));
        assertEquals(new RenderedGlyph(b, 10 + a.width, 20, b.width, b.height), renderedGlyphs.get(1));
    }

    @Test
    void scalesGlyphSizesAndPositions() {
        final BitmapFont<?> bitmapFont = createFont(false);
        final List<RenderedGlyph> renderedGlyphs = new ArrayList<>();
        final BitmapTextRenderUtil renderUtil = new BitmapTextRenderUtil(null,
                (glyphInfo, x, y, width, height) -> renderedGlyphs.add(new RenderedGlyph(glyphInfo, x, y, width, height)));
        final float scale = 1.5f;

        renderUtil.render(bitmapFont, "AB\nC", 10, 20, scale);

        final GlyphInfo a = bitmapFont.getGlyphInfo('A');
        final GlyphInfo b = bitmapFont.getGlyphInfo('B');
        final GlyphInfo c = bitmapFont.getGlyphInfo('C');
        final float lineHeight = (bitmapFont.getMaxGlyphHeight() + bitmapFont.getLeading()) * scale;
        assertEquals(3, renderedGlyphs.size());
        assertEquals(new RenderedGlyph(a, 10, 20, a.width * scale, a.height * scale), renderedGlyphs.get(0));
        assertEquals(new RenderedGlyph(b, 10 + a.width * scale, 20, b.width * scale, b.height * scale),
                renderedGlyphs.get(1));
        assertEquals(new RenderedGlyph(c, 10, 20 + lineHeight, c.width * scale, c.height * scale),
                renderedGlyphs.get(2));
    }

    @Test
    void rendersMultilineText() {
        final BitmapFont<?> bitmapFont = createFont(false);
        final List<RenderedGlyph> renderedGlyphs = new ArrayList<>();
        final BitmapTextRenderUtil renderUtil = new BitmapTextRenderUtil(null,
                (glyphInfo, x, y, width, height) -> renderedGlyphs.add(new RenderedGlyph(glyphInfo, x, y, width, height)));

        renderUtil.render(bitmapFont, "AB\n\nC", 10, 20, 1.0f);

        final GlyphInfo a = bitmapFont.getGlyphInfo('A');
        final GlyphInfo b = bitmapFont.getGlyphInfo('B');
        final GlyphInfo c = bitmapFont.getGlyphInfo('C');
        final int lineHeight = bitmapFont.getMaxGlyphHeight() + bitmapFont.getLeading();
        assertEquals(3, renderedGlyphs.size());
        assertEquals(new RenderedGlyph(a, 10, 20, a.width, a.height), renderedGlyphs.get(0));
        assertEquals(new RenderedGlyph(b, 10 + a.width, 20, b.width, b.height), renderedGlyphs.get(1));
        assertEquals(new RenderedGlyph(c, 10, 20 + 2 * lineHeight, c.width, c.height), renderedGlyphs.get(2));
    }

    @Test
    void supportsWindowsLineBreaks() {
        final BitmapFont<?> bitmapFont = createFont(false);
        final List<RenderedGlyph> renderedGlyphs = new ArrayList<>();
        final BitmapTextRenderUtil renderUtil = new BitmapTextRenderUtil('?',
                (glyphInfo, x, y, width, height) -> renderedGlyphs.add(new RenderedGlyph(glyphInfo, x, y, width, height)));

        renderUtil.render(bitmapFont, "AB\r\nC", 10, 20, 1.0f);

        final GlyphInfo a = bitmapFont.getGlyphInfo('A');
        final GlyphInfo b = bitmapFont.getGlyphInfo('B');
        final GlyphInfo c = bitmapFont.getGlyphInfo('C');
        final int lineHeight = bitmapFont.getMaxGlyphHeight() + bitmapFont.getLeading();
        assertEquals(3, renderedGlyphs.size());
        assertEquals(new RenderedGlyph(a, 10, 20, a.width, a.height), renderedGlyphs.get(0));
        assertEquals(new RenderedGlyph(b, 10 + a.width, 20, b.width, b.height), renderedGlyphs.get(1));
        assertEquals(new RenderedGlyph(c, 10, 20 + lineHeight, c.width, c.height), renderedGlyphs.get(2));
        assertEquals(renderUtil.getTextWidth(bitmapFont, "AB\nC", 1.0f),
                renderUtil.getTextWidth(bitmapFont, "AB\r\nC", 1.0f));
        assertEquals(renderUtil.getTextHeight(bitmapFont, "AB\nC", 1.0f),
                renderUtil.getTextHeight(bitmapFont, "AB\r\nC", 1.0f));
    }

    @Test
    void replacesMissingGlyphs() {
        final BitmapFont<?> bitmapFont = createFont(false);
        final List<RenderedGlyph> renderedGlyphs = new ArrayList<>();
        final BitmapTextRenderUtil renderUtil = new BitmapTextRenderUtil('?',
                (glyphInfo, x, y, width, height) -> renderedGlyphs.add(new RenderedGlyph(glyphInfo, x, y, width, height)));

        renderUtil.render(bitmapFont, "AZB", 10, 20, 1.0f);

        final GlyphInfo a = bitmapFont.getGlyphInfo('A');
        final GlyphInfo replacement = bitmapFont.getGlyphInfo('?');
        final GlyphInfo b = bitmapFont.getGlyphInfo('B');
        assertEquals(3, renderedGlyphs.size());
        assertEquals(new RenderedGlyph(a, 10, 20, a.width, a.height), renderedGlyphs.get(0));
        assertEquals(new RenderedGlyph(replacement, 10 + a.width, 20, replacement.width, replacement.height),
                renderedGlyphs.get(1));
        assertEquals(new RenderedGlyph(b, 10 + a.width + replacement.width, 20, b.width, b.height),
                renderedGlyphs.get(2));
        assertEquals(a.width + replacement.width + b.width, renderUtil.getTextWidth(bitmapFont, "AZB", 1.0f));
    }

    @Test
    void skipsMissingGlyphsWithoutReplacement() {
        final BitmapFont<?> bitmapFont = createFont(false);
        final List<RenderedGlyph> renderedGlyphs = new ArrayList<>();
        final BitmapTextRenderUtil renderUtil = new BitmapTextRenderUtil(null,
                (glyphInfo, x, y, width, height) -> renderedGlyphs.add(new RenderedGlyph(glyphInfo, x, y, width, height)));

        renderUtil.render(bitmapFont, "AZB", 10, 20, 1.0f);

        final GlyphInfo a = bitmapFont.getGlyphInfo('A');
        final GlyphInfo b = bitmapFont.getGlyphInfo('B');
        assertEquals(2, renderedGlyphs.size());
        assertEquals(new RenderedGlyph(a, 10, 20, a.width, a.height), renderedGlyphs.get(0));
        assertEquals(new RenderedGlyph(b, 10 + a.width, 20, b.width, b.height), renderedGlyphs.get(1));
        assertEquals(a.width + b.width, renderUtil.getTextWidth(bitmapFont, "AZB", 1.0f));
    }

    @Test
    void skipsMissingGlyphsIfReplacementIsUnavailable() {
        final BitmapFont<?> bitmapFont = createFont(false);
        final List<RenderedGlyph> renderedGlyphs = new ArrayList<>();
        final BitmapTextRenderUtil renderUtil = new BitmapTextRenderUtil('Y',
                (glyphInfo, x, y, width, height) -> renderedGlyphs.add(new RenderedGlyph(glyphInfo, x, y, width, height)));

        renderUtil.render(bitmapFont, "AZB", 10, 20, 1.0f);

        final GlyphInfo a = bitmapFont.getGlyphInfo('A');
        final GlyphInfo b = bitmapFont.getGlyphInfo('B');
        assertEquals(2, renderedGlyphs.size());
        assertEquals(new RenderedGlyph(a, 10, 20, a.width, a.height), renderedGlyphs.get(0));
        assertEquals(new RenderedGlyph(b, 10 + a.width, 20, b.width, b.height), renderedGlyphs.get(1));
        assertEquals(a.width + b.width, renderUtil.getTextWidth(bitmapFont, "AZB", 1.0f));
    }

    @Test
    void measuresTextWidth() {
        final BitmapFont<?> bitmapFont = createFont(false);
        final BitmapTextRenderUtil renderUtil = new BitmapTextRenderUtil(null,
                (glyphInfo, x, y, width, height) -> fail("Measuring text must not render glyphs"));
        final int width = bitmapFont.getGlyphInfo('A').width + bitmapFont.getGlyphInfo(' ').width
                + bitmapFont.getGlyphInfo('B').width;

        assertEquals(width, renderUtil.getTextWidth(bitmapFont, "A B", 1.0f));
        assertEquals(width * 1.5f, renderUtil.getTextWidth(bitmapFont, "A B", 1.5f));
    }

    @Test
    void measuresLongestLine() {
        final BitmapFont<?> bitmapFont = createFont(false);
        final BitmapTextRenderUtil renderUtil = new BitmapTextRenderUtil(null,
                (glyphInfo, x, y, width, height) -> fail("Measuring text must not render glyphs"));
        final int width = bitmapFont.getGlyphInfo('A').width + bitmapFont.getGlyphInfo('B').width
                + bitmapFont.getGlyphInfo('C').width;

        assertEquals(width, renderUtil.getTextWidth(bitmapFont, "ABC\nA", 1.0f));
        assertEquals(width, renderUtil.getTextWidth(bitmapFont, "A\nABC", 1.0f));
        assertEquals(width, renderUtil.getTextWidth(bitmapFont, "ABC\n", 1.0f));
    }

    @Test
    void measuresTextHeight() {
        final BitmapFont<?> bitmapFont = createFont(false);
        final BitmapTextRenderUtil renderUtil = new BitmapTextRenderUtil(null,
                (glyphInfo, x, y, width, height) -> fail("Measuring text must not render glyphs"));
        final int glyphHeight = bitmapFont.getMaxGlyphHeight();
        final int leading = bitmapFont.getLeading();

        assertEquals(glyphHeight, renderUtil.getTextHeight(bitmapFont, "AB", 1.0f));
        assertEquals(glyphHeight, renderUtil.getTextHeight(bitmapFont, " ", 1.0f));
        assertEquals(2 * glyphHeight + leading, renderUtil.getTextHeight(bitmapFont, "AB\nC", 1.0f));
        assertEquals((2 * glyphHeight + leading) * 1.5f, renderUtil.getTextHeight(bitmapFont, "AB\nC", 1.5f));
    }

    @Test
    void measuresEmptyText() {
        final BitmapFont<?> bitmapFont = createFont(false);
        final List<RenderedGlyph> renderedGlyphs = new ArrayList<>();
        final BitmapTextRenderUtil renderUtil = new BitmapTextRenderUtil(null,
                (glyphInfo, x, y, width, height) -> renderedGlyphs.add(new RenderedGlyph(glyphInfo, x, y, width, height)));

        renderUtil.render(bitmapFont, "", 10, 20, 1.0f);

        assertTrue(renderedGlyphs.isEmpty());
        assertEquals(0.0f, renderUtil.getTextWidth(bitmapFont, "", 1.0f));
        assertEquals(0.0f, renderUtil.getTextHeight(bitmapFont, "", 1.0f));
    }

    @Test
    void includesEmptyLinesInTextHeight() {
        final BitmapFont<?> bitmapFont = createFont(false);
        final BitmapTextRenderUtil renderUtil = new BitmapTextRenderUtil(null,
                (glyphInfo, x, y, width, height) -> fail("Measuring text must not render glyphs"));
        final int glyphHeight = bitmapFont.getMaxGlyphHeight();
        final int leading = bitmapFont.getLeading();

        assertEquals(2 * glyphHeight + leading, renderUtil.getTextHeight(bitmapFont, "ABC\n", 1.0f));
        assertEquals(2 * glyphHeight + leading, renderUtil.getTextHeight(bitmapFont, "\n", 1.0f));
        assertEquals(3 * glyphHeight + 2 * leading, renderUtil.getTextHeight(bitmapFont, "A\n\nB", 1.0f));
    }

    @Test
    void rendersIndependentlyOfAtlasYAxis() {
        final BitmapFont<?> normal = createFont(false);
        final BitmapFont<?> inverted = createFont(true);
        final List<RenderedGlyph> renderedGlyphs = new ArrayList<>();
        final BitmapTextRenderUtil renderUtil = new BitmapTextRenderUtil(null,
                (glyphInfo, x, y, width, height) -> renderedGlyphs.add(new RenderedGlyph(glyphInfo, x, y, width, height)));

        renderUtil.render(normal, "AB\nC", 10, 20, 1.0f);
        renderUtil.render(inverted, "AB\nC", 10, 20, 1.0f);

        assertEquals(6, renderedGlyphs.size());
        for (int index = 0; index < 3; index++) {
            final RenderedGlyph normalGlyph = renderedGlyphs.get(index);
            final RenderedGlyph invertedGlyph = renderedGlyphs.get(index + 3);
            assertEquals(normalGlyph.glyphInfo.charValue, invertedGlyph.glyphInfo.charValue);
            assertEquals(normalGlyph.x, invertedGlyph.x);
            assertEquals(normalGlyph.y, invertedGlyph.y);
            assertEquals(normalGlyph.width, invertedGlyph.width);
            assertEquals(normalGlyph.height, invertedGlyph.height);
        }
        assertEquals(renderUtil.getTextWidth(normal, "AB\nC", 1.0f),
                renderUtil.getTextWidth(inverted, "AB\nC", 1.0f));
        assertEquals(renderUtil.getTextHeight(normal, "AB\nC", 1.0f),
                renderUtil.getTextHeight(inverted, "AB\nC", 1.0f));
    }

    private static BitmapFont<?> createFont(boolean invertedYAxis) {
        final GlyphRange range = new GlyphRange(' ', 'C');
        final int maxGlyphWidth = 12;
        final int glyphHeight = 20;
        final TestAtlas atlas = new TestAtlas(512, 32);
        final GlyphInfo[] infos = new GlyphInfo[range.getCount()];

        for (int charCode = range.lowEnd; charCode <= range.highEnd; charCode++) {
            final int index = charCode - range.lowEnd;
            final int x = index * maxGlyphWidth;
            final int y = invertedYAxis ? atlas.getHeight() : 0;
            final int width = charCode == ' ' ? 5 : 8 + charCode % 5;
            infos[index] = new GlyphInfo((char) charCode, x, y, width, glyphHeight,
                (float) x / atlas.getWidth(), (float) y / atlas.getHeight(),
                (float) width / atlas.getWidth(), (float) glyphHeight / atlas.getHeight());
        }

        return new BitmapFont<>(atlas, infos, range, 2, 15, 5, maxGlyphWidth, glyphHeight, invertedYAxis);
    }

    private record TestAtlas(int width, int height) implements IBitmapAtlas {

        @Override
        public int getWidth() {
            return this.width;
        }

        @Override
        public int getHeight() {
            return this.height;
        }
    }

    private record RenderedGlyph(GlyphInfo glyphInfo, float x, float y, float width, float height) {}
}
