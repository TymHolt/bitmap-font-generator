package org.bfg.generate;

import org.bfg.backend.awt.AwtBitmapAtlas;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.xml.sax.SAXException;

import javax.imageio.ImageIO;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * This class provides a utility function for importing a {@link BitmapFont} from files previously exported using
 * {@link Export}.
 */
public final class Import {

    /**
     * Imports a {@link BitmapFont} from previously exported files. An image file containing the rendered atlas and a
     * {@code .xml} file containing the font and glyph metadata. Importing only from an image file is not possible.
     *
     * @param imageFile The atlas image in a format supported by {@link ImageIO}, must not be {@code null}.
     * @param dataFile  The {@code .xml} file for the metadata, must not be {@code null}.
     */
    public static BitmapFont<AwtBitmapAtlas> reimport(File imageFile, File dataFile) throws IOException {
        Objects.requireNonNull(imageFile);
        Objects.requireNonNull(dataFile);

        final BufferedImage atlas;
        try {
            atlas = ImageIO.read(imageFile);
        } catch (IOException exception) {
            throw new IOException("Could not read font atlas from " + imageFile, exception);
        }
        
        if (atlas == null)
            throw new IOException("Unsupported font atlas image in " + imageFile);

        final Document data;
        try {
            final DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
            factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
            data = factory.newDocumentBuilder().parse(dataFile);
        } catch (ParserConfigurationException | SAXException | IOException exception) {
            throw new IOException("Could not read font metadata from " + dataFile, exception);
        }

        final Element font = data.getDocumentElement();
        if (!font.getTagName().equals("font"))
            throw new IOException("Expected <font> as the root element in " + dataFile);

        final int leading = readNonNegativeInt(font, "leading");
        final int ascent = readNonNegativeInt(font, "ascent");
        final int descent = readNonNegativeInt(font, "descent");
        final boolean invertedYAxis = switch (font.getAttribute("invertedYAxis")) {
            case "", "false" -> false;
            case "true" -> true;
            default -> throw new IOException("Invalid invertedYAxis value in " + dataFile);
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
            throw new IOException("No glyph entries in " + dataFile);

        final int firstId = Collections.min(glyphs.keySet());
        final int lastId = Collections.max(glyphs.keySet());
        final GlyphRange range = new GlyphRange((char) firstId, (char) lastId);
        if (glyphs.size() != range.getCount())
            throw new IOException("Missing glyph IDs in range " + firstId + " to " + lastId + " in " + dataFile);

        final int atlasWidth = atlas.getWidth();
        final int atlasHeight = atlas.getHeight();
        final GlyphInfo[] glyphInfos = new GlyphInfo[range.getCount()];
        // The generator reserves at least one pixel of width per glyph slot.
        int maxGlyphWidth = 1;
        int maxGlyphHeight = 0;
        for (int id = firstId; id <= lastId; id++) {
            final GlyphData glyph = glyphs.get(id);
            final int imageY = invertedYAxis ? atlasHeight - glyph.y() : glyph.y();
            if (glyph.x() > atlasWidth - glyph.width() || imageY < 0 || imageY > atlasHeight - glyph.height())
                throw new IOException("Glyph ID " + id + " is outside the atlas in " + dataFile);

            final float u = (float) glyph.x() / atlasWidth;
            final float v = (float) glyph.y() / atlasHeight;
            final float uWidth = (float) glyph.width() / atlasWidth;
            final float vHeight = (float) glyph.height() / atlasHeight;
            glyphInfos[id - firstId] = new GlyphInfo((char) id, glyph.x(), glyph.y(), glyph.width(), glyph.height(),
                u, v, uWidth, vHeight);
            maxGlyphWidth = Math.max(maxGlyphWidth, glyph.width());
            maxGlyphHeight = Math.max(maxGlyphHeight, glyph.height());
        }

        return new BitmapFont<>(new AwtBitmapAtlas(atlas), glyphInfos, range, leading, ascent, descent, maxGlyphWidth,
            maxGlyphHeight, invertedYAxis);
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
