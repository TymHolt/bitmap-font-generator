package org.bfg.generate;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * This class provides a utility function for importing a {@link BitmapFont} from an atlas and metadata previously
 * exported using {@link Export}.
 */
public final class Import {

    /**
     * Imports a {@link BitmapFont} from a previously loaded atlas and XML metadata. The caller is responsible for
     * closing the input stream.
     *
     * @param atlas           The atlas containing the rendered glyphs, must not be {@code null}.
     * @param dataInputStream The input stream containing the XML metadata, must not be {@code null}.
     * @param <T>             The type of the bitmap atlas.
     * @return The imported {@link BitmapFont}.
     * @throws IllegalArgumentException If the atlas dimensions are not positive.
     * @throws IOException              If the metadata cannot be read or is invalid.
     */
    public static <T extends IBitmapAtlas> BitmapFont<T> reimport(T atlas, InputStream dataInputStream)
            throws IOException {
        Objects.requireNonNull(atlas);
        Objects.requireNonNull(dataInputStream);

        final int atlasWidth = atlas.getWidth();
        final int atlasHeight = atlas.getHeight();
        if (atlasWidth <= 0 || atlasHeight <= 0)
            throw new IllegalArgumentException("Atlas dimensions must be positive");

        final Document data;
        try {
            final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            data = factory.newDocumentBuilder().parse(dataInputStream);
        } catch (ParserConfigurationException | SAXException | IOException exception) {
            throw new IOException("Could not read font metadata", exception);
        }

        final Element font = data.getDocumentElement();
        if (!font.getTagName().equals("font"))
            throw new IOException("Expected <font> as the root element");

        final int leading = readNonNegativeInt(font, "leading");
        final int ascent = readNonNegativeInt(font, "ascent");
        final int descent = readNonNegativeInt(font, "descent");
        final boolean invertedYAxis = switch (font.getAttribute("invertedYAxis")) {
            case "", "false" -> false;
            case "true" -> true;
            default -> throw new IOException("Invalid invertedYAxis value");
        };

        final Map<Integer, GlyphData> glyphs = new HashMap<>();
        for (Node node = font.getFirstChild(); node != null; node = node.getNextSibling()) {
            if (!(node instanceof Element glyph) || !glyph.getTagName().equals("glyph"))
                continue; // TODO Warning?

            final int id = readNonNegativeInt(glyph, "id");
            if (id > Character.MAX_VALUE)
                throw new IOException("Glyph ID exceeds " + (int) Character.MAX_VALUE + ": " + id);

            final GlyphData glyphData = new GlyphData(
                readNonNegativeInt(glyph, "x"),
                readNonNegativeInt(glyph, "y"),
                readNonNegativeInt(glyph, "width"),
                readNonNegativeInt(glyph, "height")
            );
            if (glyphs.putIfAbsent(id, glyphData) != null)
                throw new IOException("Duplicate glyph ID: " + id);
        }

        if (glyphs.isEmpty())
            throw new IOException("No glyph entries");

        final int firstId = Collections.min(glyphs.keySet());
        final int lastId = Collections.max(glyphs.keySet());
        final GlyphRange range = new GlyphRange((char) firstId, (char) lastId);
        if (glyphs.size() != range.getCount())
            throw new IOException("Missing glyph IDs in range " + firstId + " to " + lastId);

        final GlyphInfo[] glyphInfos = new GlyphInfo[range.getCount()];
        // The generator reserves at least one pixel of width per glyph slot.
        int maxGlyphWidth = 1;
        int maxGlyphHeight = 0;
        for (int id = firstId; id <= lastId; id++) {
            final GlyphData glyph = glyphs.get(id);
            final int imageY = invertedYAxis ? atlasHeight - glyph.y() : glyph.y();
            if (glyph.x() > atlasWidth - glyph.width() || imageY < 0 || imageY > atlasHeight - glyph.height())
                throw new IOException("Glyph ID " + id + " is outside the atlas");

            final float u = (float) glyph.x() / atlasWidth;
            final float v = (float) glyph.y() / atlasHeight;
            final float uWidth = (float) glyph.width() / atlasWidth;
            final float vHeight = (float) glyph.height() / atlasHeight;
            glyphInfos[id - firstId] = new GlyphInfo((char) id, glyph.x(), glyph.y(), glyph.width(), glyph.height(),
                u, v, uWidth, vHeight);
            maxGlyphWidth = Math.max(maxGlyphWidth, glyph.width());
            maxGlyphHeight = Math.max(maxGlyphHeight, glyph.height());
        }

        return new BitmapFont<>(atlas, glyphInfos, range, leading, ascent, descent, maxGlyphWidth, maxGlyphHeight,
            invertedYAxis);
    }

    private static int readNonNegativeInt(Element element, String attribute) throws IOException {
        final int value;
        try {
            value = Integer.parseInt(element.getAttribute(attribute));
        } catch (NumberFormatException exception) {
            throw new IOException("Expected an integer for <" + element.getTagName() + "> attribute " + attribute,
                exception);
        }

        if (value < 0)
            throw new IOException("Expected a non-negative value for <" + element.getTagName() + "> attribute " +
                attribute);

        return value;
    }

    private record GlyphData(int x, int y, int width, int height) {}
}
