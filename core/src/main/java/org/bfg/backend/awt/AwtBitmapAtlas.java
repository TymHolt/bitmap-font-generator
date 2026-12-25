package org.bfg.backend.awt;

import org.bfg.generate.IBitmapAtlas;

import java.awt.image.BufferedImage;
import java.util.Objects;

/**
 * An AWT implementation of a bitmap font atlas, containing a {@link BufferedImage}.
 */
public final class AwtBitmapAtlas implements IBitmapAtlas {

    private final BufferedImage image;

    /**
     * Creates an atlas from the given image.
     *
     * @param image The atlas image, must not be {@code null}.
     */
    public AwtBitmapAtlas(BufferedImage image) {
        Objects.requireNonNull(image);
        this.image = image;
    }

    @Override
    public int getWidth() {
        return this.image.getWidth();
    }

    @Override
    public int getHeight() {
        return this.image.getHeight();
    }

    /**
     * Returns the contained atlas image.
     *
     * @return The {@link BufferedImage} stored in this atlas.
     */
    public BufferedImage getImage() {
        return this.image;
    }
}
