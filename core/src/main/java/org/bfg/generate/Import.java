package org.bfg.generate;

import org.w3c.dom.Document;
import org.xml.sax.SAXException;

import javax.imageio.ImageIO;
import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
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

        throw new RuntimeException("Not ready yet");
    }
}
