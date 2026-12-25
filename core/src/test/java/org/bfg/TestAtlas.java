package org.bfg;

import org.bfg.generate.IBitmapAtlas;

public record TestAtlas(int width, int height) implements IBitmapAtlas {

    @Override
    public int getWidth() {
        return this.width;
    }

    @Override
    public int getHeight() {
        return this.height;
    }
}
