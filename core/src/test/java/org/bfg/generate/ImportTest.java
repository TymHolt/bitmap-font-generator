package org.bfg.generate;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ImportTest {

    @ParameterizedTest
    @ValueSource(strings = {"<!DOCTYPE font>", "<!DOCTYPE font SYSTEM \"urn:bfg:test\">",
        "<!DOCTYPE font [<!ENTITY value 'test'>]>"})
    void rejectsDoctypeDeclarations(String declaration) {
        final String xml = declaration + "\n" + """
            <font leading="0" ascent="10" descent="2">
                <glyph id="65" x="0" y="0" width="8" height="12"/>
            </font>
            """;
        final ByteArrayInputStream inputStream = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

        final IOException exception = assertThrows(IOException.class, () -> Import.reimport(new TestAtlas(), inputStream));
        assertTrue(exception.getMessage().contains("DOCTYPE declarations are not supported"));
    }

    private static final class TestAtlas implements IBitmapAtlas {

        @Override
        public int getWidth() {
            return 16;
        }

        @Override
        public int getHeight() {
            return 16;
        }
    }
}
