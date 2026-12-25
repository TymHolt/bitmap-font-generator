package org.bfg.generate;

/**
 * A backend-independent representation of a bitmap font atlas.
 */
public interface IBitmapAtlas {

    /**
     * @return Returns the width of the atlas image in pixels.
     */
    int getWidth();

    /**
     * @return Returns the height of the atlas image in pixels.
     */
    int getHeight();
}
