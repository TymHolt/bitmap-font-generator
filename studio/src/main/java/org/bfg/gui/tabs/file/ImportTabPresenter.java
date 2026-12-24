package org.bfg.gui.tabs.file;

import org.bfg.generate.BitmapFont;
import org.bfg.gui.tabs.TabView.ITabPresenter;

import java.util.Objects;

/**
 * Presenter for a single {@link ImportTabView}.
 */
final class ImportTabPresenter implements ITabPresenter {

    private final ImportTabView view;
    private final BitmapFont font;

    /**
     * Binds the presenter to the imported font and its view.
     *
     * @param view The {@link ImportTabView} to present, must not be {@code null}.
     * @param font The imported font to display, must not be {@code null}.
     */
    ImportTabPresenter(ImportTabView view, BitmapFont font) {
        Objects.requireNonNull(font);

        this.view = view;
        this.font = font;
    }

    @Override
    public void onAfterOpen() {
        this.view.setBitmapFont(this.font);
    }

    @Override
    public void doActionExport() {}

    @Override
    public void setShowGrid(boolean flag) {
        this.view.setShowGrid(flag);
    }

    @Override
    public void setShowUvCoordinates(boolean flag) {
        this.view.setShowUvCoordinates(flag);
    }
}
