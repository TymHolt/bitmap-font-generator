package org.bfg.gui.tabs.file;

import org.bfg.generate.BitmapFont;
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

    public ImportTabView(BitmapFont font) {
        super(new BorderLayout());

        this.glyphView = new GlyphView();
        this.bitmapFontPanel = new BitmapFontPanel(this.glyphView::setSelection);
        add(this.bitmapFontPanel, BorderLayout.CENTER);
        add(this.glyphView, BorderLayout.LINE_END);

        this.presenter = new ImportTabPresenter(this, font);
    }

    @Override
    public ITabPresenter getPresenter() {
        return this.presenter;
    }

    void setBitmapFont(BitmapFont font) {
        this.bitmapFontPanel.setBitmapFont(font);
        this.glyphView.setBitmapFont(font);
    }

    void setShowGrid(boolean flag) {
        this.bitmapFontPanel.setShowGrid(flag);
    }

    void setShowUvCoordinates(boolean flag) {
        this.glyphView.setShowUvCoordinates(flag);
    }
}
