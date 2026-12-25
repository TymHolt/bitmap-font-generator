package org.bfg.gui.tabs.file;

import org.bfg.backend.awt.AwtBitmapAtlas;
import org.bfg.generate.BitmapFont;
import org.bfg.gui.IGuiPresenter;
import org.bfg.gui.custom.BitmapFontPanel;
import org.bfg.gui.tabs.TabView;
import org.bfg.gui.tabs.file.character.GlyphView;

import java.awt.BorderLayout;

/**
 * Displays the atlas and glyphs of an imported {@link BitmapFont}.
 */
public final class ImportTabView extends TabView {

    private final BitmapFontPanel bitmapFontPanel;
    private final GlyphView glyphView;
    private final ImportTabPresenter presenter;

    /**
     * Builds the atlas and glyph views for the imported font.
     *
     * @param font         The imported font to display, must not be {@code null}.
     * @param guiPresenter The parent presenter for the GUI, must not be {@code null}.
     */
    public ImportTabView(BitmapFont<AwtBitmapAtlas> font, IGuiPresenter guiPresenter) {
        super(new BorderLayout());

        this.glyphView = new GlyphView();
        this.bitmapFontPanel = new BitmapFontPanel(this.glyphView::setSelection);
        add(this.bitmapFontPanel, BorderLayout.CENTER);
        add(this.glyphView, BorderLayout.LINE_END);

        this.presenter = new ImportTabPresenter(this, font, guiPresenter);
    }

    @Override
    public ITabPresenter getPresenter() {
        return this.presenter;
    }

    /**
     * Sets the font displayed in the atlas and glyph views.
     *
     * @param font The imported font, must not be {@code null}.
     */
    void setBitmapFont(BitmapFont<AwtBitmapAtlas> font) {
        this.bitmapFontPanel.setBitmapFont(font);
        this.glyphView.setBitmapFont(font);
    }

    /**
     * Sets whether to show the grid on the atlas.
     *
     * @param flag {@code true} to show the grid.
     */
    void setShowGrid(boolean flag) {
        this.bitmapFontPanel.setShowGrid(flag);
    }

    /**
     * Sets whether glyph bounds are displayed as normalized UV coordinates.
     *
     * @param flag {@code true} to show UV coordinates, or {@code false} to show pixel coordinates.
     */
    void setShowUvCoordinates(boolean flag) {
        this.glyphView.setShowUvCoordinates(flag);
    }
}
