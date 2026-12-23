package org.bfg.generate;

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
import java.io.FileInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * This class provides a utility function for importing a {@link BitmapFont}from files previously exported using
 * {@link Export}.
 */
public final class Import {

    /**
     * Imports a {@link BitmapFont} from previously exported files. An image file containing the rendered atlas and a
     * {@code .xml} file containing the font and glyph metadata. Importing only from an image file is not possible.
     *
     * @param imageFile The {@code .png} image file for the atlas, must not be {@code null}.
     * @param dataFile  The {@code .xml} file for the metadata, must not be {@code null}.
     */
    public static BitmapFont reimport(File imageFile, File dataFile) throws IOException {
        Objects.requireNonNull(imageFile);
        Objects.requireNonNull(dataFile);

        final BufferedImage atlas;
        try {
            atlas = ImageIO.read(new FileInputStream(imageFile));
        } catch (IOException exception) {
            throw new IOException("Could not read font atlas from " + imageFile, exception);
        }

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

        throw new RuntimeException("Not ready yet");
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
