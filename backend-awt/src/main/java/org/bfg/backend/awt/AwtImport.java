package org.bfg.backend.awt;

import org.bfg.generate.BitmapFont;
import org.bfg.generate.Import;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Objects;

/**
 * This class provides a utility function for importing a {@link BitmapFont} using AWT.
 */
public final class AwtImport {

    /**
     * Imports a {@link BitmapFont} from previously exported files containing the rendered atlas and XML metadata.
     *
     * @param imageFile The atlas image in a format supported by {@link ImageIO}, must not be {@code null}.
     * @param dataFile  The {@code .xml} file for the metadata, must not be {@code null}.
     * @return The imported {@link BitmapFont}.
     * @throws IOException If the files cannot be read or are invalid.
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

        try (final FileInputStream dataInputStream = new FileInputStream(dataFile)) {
            return Import.reimport(new AwtBitmapAtlas(atlas), dataInputStream);
        } catch (IOException exception) {
            throw new IOException("Could not read font metadata from " + dataFile + ": " + exception.getMessage(),
                exception);
        }
    }
}
