package org.bfg.gui.tabs.file;

import org.bfg.backend.awt.AwtBitmapAtlas;
import org.bfg.backend.awt.AwtExport;
import org.bfg.generate.BitmapFont;
import org.bfg.gui.IGuiPresenter;
import org.bfg.gui.tabs.TabView.ITabPresenter;
import org.bfg.gui.tabs.file.dialog.ExportDialog;

import javax.swing.JOptionPane;
import java.io.IOException;
import java.util.Objects;

/**
 * Presenter for a single {@link ImportTabView}.
 */
final class ImportTabPresenter implements ITabPresenter {

    private final ImportTabView view;
    private final BitmapFont<AwtBitmapAtlas> font;
    private final IGuiPresenter guiPresenter;

    /**
     * Binds the presenter to the imported font and its view.
     *
     * @param view         The {@link ImportTabView} to present, must not be {@code null}.
     * @param font         The imported font to display, must not be {@code null}.
     * @param guiPresenter The parent presenter for the GUI, must not be {@code null}.
     */
    ImportTabPresenter(ImportTabView view, BitmapFont<AwtBitmapAtlas> font, IGuiPresenter guiPresenter) {
        Objects.requireNonNull(font);
        Objects.requireNonNull(guiPresenter);

        this.view = view;
        this.font = font;
        this.guiPresenter = guiPresenter;
    }

    @Override
    public void onAfterOpen() {
        this.view.setBitmapFont(this.font);
    }

    @Override
    public void doActionExport() {
        final ExportDialog dialog = new ExportDialog(this.guiPresenter.getGuiParent(), "Export Bitmap Font");
        dialog.setVisible(true);
        final ExportDialog.ExportDialogResult result = dialog.getResult();
        if (!result.confirmed)
            return;

        try {
            AwtExport.export(result.imageFile, result.dataFile, this.font, result.exportUV);
        } catch (IOException exception) {
            JOptionPane.showMessageDialog(this.view, exception.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void setShowGrid(boolean flag) {
        this.view.setShowGrid(flag);
    }

    @Override
    public void setShowUvCoordinates(boolean flag) {
        this.view.setShowUvCoordinates(flag);
    }
}
