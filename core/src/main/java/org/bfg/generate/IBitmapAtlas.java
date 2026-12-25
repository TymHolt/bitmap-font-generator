package org.bfg.generate;

/**
 * A backend-independent representation of a bitmap font atlas.
 */
public interface IBitmapAtlas {

    /**
     * @return The width of the atlas image in pixels, must be {@code > 0}.
     */
    int getWidth();

    /**
     * @return The height of the atlas image in pixels, must be {@code > 0}.
     */
    int getHeight();
}
