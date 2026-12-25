package org.bfg.gui.tabs.file;

import org.bfg.backend.awt.AwtBitmapAtlas;
import org.bfg.backend.awt.AwtExport;
import org.bfg.backend.awt.BitmapFontGenerator;
import org.bfg.backend.awt.FontStyle;
import org.bfg.generate.BitmapFont;
import org.bfg.generate.GlyphInfo;
import org.bfg.generate.GlyphRange;
import org.bfg.gui.IGuiPresenter;
import org.bfg.gui.tabs.file.dialog.ExportDialog;
import org.bfg.gui.tabs.file.property.PropertyView;

import javax.swing.JOptionPane;
import java.awt.Font;
import java.io.IOException;
import java.util.Objects;

/**
 * Presenter for a single {@link FileTabView}.
 */
public final class FileTabPresenter implements FileTabView.IFileTabPresenter {

    private final FileTabView view;
    private final IGuiPresenter guiPresenter;
    private BitmapFont<AwtBitmapAtlas> font;

    /**
     * Binds this presenter to the given {@code view} and generates the initial font.
     *
     * @param view         The {@link FileTabView} to present, must not be {@code null}.
     * @param guiPresenter The parent presenter for the GUI, must not be {@code null}.
     */
    public FileTabPresenter(FileTabView view, IGuiPresenter guiPresenter) {
        Objects.requireNonNull(view);
        this.view = view;

        Objects.requireNonNull(guiPresenter);
        this.guiPresenter = guiPresenter;

        generateFont();
    }

    private void generateFont() {
        final PropertyView propertyView = this.view.getPropertyView();
        final String name = propertyView.getFontName();
        final String style = propertyView.getFontStyle();
        final int size = propertyView.getFontSize();
        final char rangeBegin = propertyView.getRangeBegin();
        final char rangeEnd = propertyView.getRangeEnd();
        final boolean antiAlias = propertyView.getAntiAlias();
        final boolean invertYAxis = propertyView.getInvertYAxis();

        if (name == null || style == null)
            return;

        final Font font = FontStyle.newFontWithStyle(name, style, size);
        final GlyphRange range = new GlyphRange(rangeBegin, rangeEnd);
        this.font = BitmapFontGenerator.generate(font, range, antiAlias, invertYAxis);
        this.view.setBitmapFont(this.font);

        this.view.invalidate();
        this.view.repaint();
    }

    private void updateTitle() {
        final AwtBitmapAtlas atlas = this.font.getAtlas();
        final int width = atlas.getWidth();
        final int height = atlas.getHeight();
        final String fontName = this.view.getPropertyView().getFontName();
        this.guiPresenter.onRenameTab(this.view, fontName + " (" + width + "x" + height + ")");

        this.view.invalidate();
        this.view.repaint();
    }

    /**
     * Should be called when a glyph was selected or unselected.
     *
     * @param selection The selected glyph, may be {@code null} to clear.
     */
    public void onSelectGlyph(GlyphInfo selection) {
        this.view.getGlyphView().setSelection(selection);
    }

    /**
     * Generate the font and refresh the tab title. Should be called when a property value changed.
     */
    public void onChangeProperty() {
        generateFont();
        updateTitle();
    }

    @Override
    public void onAfterOpen() {
        updateTitle();
    }

    @Override
    public void doActionExport() {
        final ExportDialog dialog = new ExportDialog(this.guiPresenter.getGuiParent(), "Export Bitmap Font");
        dialog.setVisible(true);
        final ExportDialog.ExportDialogResult result = dialog.getResult();
        if (!result.confirmed)
            return;

        try {
            // TODO Ask if overwrite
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
        this.view.getGlyphView().setShowUvCoordinates(flag);
    }
}
