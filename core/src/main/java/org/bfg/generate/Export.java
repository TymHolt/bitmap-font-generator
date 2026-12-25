package org.bfg.generate;

import org.w3c.dom.Document;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Objects;

/**
 * This class provides a utility function for exporting the metadata of a {@link BitmapFont} as XML.
 */
public final class Export {

    /**
     * Exports the font and glyph metadata of a {@link BitmapFont} as XML. The atlas image itself is not exported.
     * The given {@link OutputStream} is not closed by this method.
     *
     * @param dataOutputStream The output stream for the XML metadata, must not be {@code null}.
     * @param bitmapFont       The font to export, must not be {@code null}.
     * @param exportUV         If the calculated glyph UV coordinates should be exported alongside the metadata.
     * @throws IOException If the metadata cannot be written.
     */
    public static void export(OutputStream dataOutputStream, BitmapFont<?> bitmapFont, boolean exportUV)
            throws IOException {
        Objects.requireNonNull(dataOutputStream);
        Objects.requireNonNull(bitmapFont);

        try {
            final Document document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();

            final Element fontElement = document.createElement("font");
            fontElement.setAttribute("leading", Integer.toString(bitmapFont.getLeading()));
            fontElement.setAttribute("ascent", Integer.toString(bitmapFont.getAscent()));
            fontElement.setAttribute("descent", Integer.toString(bitmapFont.getDescent()));
            fontElement.setAttribute("invertedYAxis", Boolean.toString(bitmapFont.isYAxisInverted()));
            document.appendChild(fontElement);

            final GlyphRange range = bitmapFont.getRange();
            // int is important. Otherwise, infinite loop if range.highEnd is maximum value.
            for (int charCode = range.lowEnd; charCode <= range.highEnd; charCode++) {
                final GlyphInfo glyphInfo = bitmapFont.getGlyphInfo((char) charCode);

                final Element glyphElement = document.createElement("glyph");
                glyphElement.setAttribute("id", Integer.toString(charCode));
                glyphElement.setAttribute("x", Integer.toString(glyphInfo.x));
                glyphElement.setAttribute("y", Integer.toString(glyphInfo.y));
                glyphElement.setAttribute("width", Integer.toString(glyphInfo.width));
                glyphElement.setAttribute("height", Integer.toString(glyphInfo.height));

                if (exportUV) {
                    glyphElement.setAttribute("u", Float.toString(glyphInfo.u));
                    glyphElement.setAttribute("v", Float.toString(glyphInfo.v));
                    glyphElement.setAttribute("uWidth", Float.toString(glyphInfo.uWidth));
                    glyphElement.setAttribute("vHeight", Float.toString(glyphInfo.vHeight));
                }

                fontElement.appendChild(glyphElement);
            }

            final Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            try {
                transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "4");
            } catch (IllegalArgumentException ignored) {
                // This property is optional and may not be supported by all transformers.
            }
            transformer.transform(new DOMSource(document), new StreamResult(dataOutputStream));
        } catch (ParserConfigurationException | TransformerException exception) {
            throw new IOException(exception);
        }
    }
}
