package org.bfg.generate;

import org.xml.sax.Attributes;
import org.xml.sax.InputSource;
import org.xml.sax.SAXException;
import org.xml.sax.SAXParseException;
import org.xml.sax.XMLReader;
import org.xml.sax.ext.DefaultHandler2;

import javax.xml.parsers.ParserConfigurationException;
import javax.xml.parsers.SAXParserFactory;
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
     * closing the input stream. UV coordinates are calculated from the glyph bounds and atlas dimensions.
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

        final MetadataHandler handler = new MetadataHandler();
        try {
            final SAXParserFactory factory = SAXParserFactory.newInstance();
            factory.setNamespaceAware(false);
            final XMLReader reader = factory.newSAXParser().getXMLReader();
            reader.setFeature("http://xml.org/sax/features/external-general-entities", false);
            reader.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
            reader.setProperty("http://xml.org/sax/properties/lexical-handler", handler);
            reader.setEntityResolver((publicId, systemId) -> {
                throw new SAXException("External XML entities are not supported");
            });
            reader.setContentHandler(handler);
            reader.setErrorHandler(handler);
            reader.parse(new InputSource(dataInputStream));
        } catch (ParserConfigurationException | SAXException | IOException exception) {
            throw new IOException("Could not read font metadata: " + exception.getMessage(), exception);
        }

        final Map<Integer, GlyphData> glyphs = handler.glyphs;
        if (glyphs.isEmpty())
            throw new IOException("No glyph entries");

        final boolean invertedYAxis = handler.invertedYAxis;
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

        return new BitmapFont<>(atlas, glyphInfos, range, handler.leading, handler.ascent, handler.descent,
            maxGlyphWidth, maxGlyphHeight, invertedYAxis);
    }

    private static int readNonNegativeInt(String element, Attributes attributes, String attribute) throws SAXException {
        final int value;
        try {
            value = Integer.parseInt(attributes.getValue(attribute));
        } catch (NumberFormatException exception) {
            throw new SAXException("Expected an integer for <" + element + "> attribute " + attribute,
                exception);
        }

        if (value < 0)
            throw new SAXException("Expected a non-negative value for <" + element + "> attribute " +
                attribute);

        return value;
    }

    private static final class MetadataHandler extends DefaultHandler2 {

        private final Map<Integer, GlyphData> glyphs = new HashMap<>();
        private int depth = 0;
        private int leading, ascent, descent;
        private boolean invertedYAxis;

        @Override
        public void startElement(String uri, String localName, String qName, Attributes attributes) throws SAXException {
            if (this.depth == 0) {
                if (!qName.equals("font"))
                    throw new SAXException("Expected <font> as the root element");

                this.leading = readNonNegativeInt(qName, attributes, "leading");
                this.ascent = readNonNegativeInt(qName, attributes, "ascent");
                this.descent = readNonNegativeInt(qName, attributes, "descent");
                final String invertedYAxisValue = attributes.getValue("invertedYAxis");
                this.invertedYAxis = switch (invertedYAxisValue == null ? "" : invertedYAxisValue) {
                    case "", "false" -> false;
                    case "true" -> true;
                    default -> throw new SAXException("Invalid invertedYAxis value");
                };
            } else if (this.depth == 1 && qName.equals("glyph")) {
                final int id = readNonNegativeInt(qName, attributes, "id");
                if (id > Character.MAX_VALUE)
                    throw new SAXException("Glyph ID exceeds " + (int) Character.MAX_VALUE + ": " + id);

                final GlyphData glyphData = new GlyphData(
                    readNonNegativeInt(qName, attributes, "x"),
                    readNonNegativeInt(qName, attributes, "y"),
                    readNonNegativeInt(qName, attributes, "width"),
                    readNonNegativeInt(qName, attributes, "height")
                );
                if (this.glyphs.putIfAbsent(id, glyphData) != null)
                    throw new SAXException("Duplicate glyph ID: " + id);
            }

            this.depth++;
        }

        @Override
        public void endElement(String uri, String localName, String qName) {
            this.depth--;
        }

        @Override
        public void startDTD(String name, String publicId, String systemId) throws SAXException {
            throw new SAXException("DOCTYPE declarations are not supported");
        }

        @Override
        public void error(SAXParseException exception) throws SAXException {
            throw exception;
        }

        @Override
        public void fatalError(SAXParseException exception) throws SAXException {
            throw exception;
        }
    }

    private record GlyphData(int x, int y, int width, int height) {}
}
