package org.bfg.gui;

import org.bfg.backend.awt.AwtBitmapAtlas;
import org.bfg.backend.awt.AwtImport;
import org.bfg.generate.BitmapFont;
import org.bfg.gui.tabs.TabView;
import org.bfg.gui.tabs.file.FileTabPresenter;
import org.bfg.gui.tabs.file.FileTabView;
import org.bfg.gui.tabs.file.ImportTabView;
import org.bfg.gui.tabs.file.dialog.ImportDialog;
import org.bfg.gui.tabs.welcome.WelcomeTabPresenter;
import org.bfg.gui.tabs.welcome.WelcomeTabView;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import java.io.IOException;
import java.util.Objects;

/**
 * The presenter implementation for the {@link MainGui}.
 */
public final class MainGuiPresenter implements MainGui.IMainGuiPresenter {

    private final MainGui gui;
    private boolean showGridFlag = false, showUvCoordinatesFlag = false;

    /**
     * Initializes the presenter and registers it for the given {@link MainGui} instance.
     *
     * @param gui The GUI instance, must not be {@link null}.
     */
    public MainGuiPresenter(MainGui gui) {
        Objects.requireNonNull(gui);
        this.gui = gui;
        openWelcomeView();
    }

    private void openWelcomeView() {
        final WelcomeTabView welcomeTabView = new WelcomeTabView();
        final WelcomeTabPresenter presenter = new WelcomeTabPresenter(welcomeTabView, this);
        welcomeTabView.setPresenter(presenter);
        this.gui.openTab("Welcome", welcomeTabView);
    }

    @Override
    public void onOpenNewFile() {
        final FileTabView view = new FileTabView();
        final FileTabPresenter presenter = new FileTabPresenter(view, this);
        presenter.setShowGrid(this.showGridFlag);
        presenter.setShowUvCoordinates(this.showUvCoordinatesFlag);
        view.setPresenter(presenter);
        this.gui.openTab("New", view);
    }

    @Override
    public void onOpenImportDialog() {
        final ImportDialog dialog = new ImportDialog(this.gui, "Import Bitmap Font");
        dialog.setVisible(true);
        final ImportDialog.ImportDialogResult result = dialog.getResult();
        if (!result.confirmed)
            return;

        if (result.imageFile.getPath().isBlank() || result.dataFile.getPath().isBlank()) {
            JOptionPane.showMessageDialog(this.gui, "Choose an image file and an XML data file.",
                "Import Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            final BitmapFont<AwtBitmapAtlas> font = AwtImport.reimport(result.imageFile, result.dataFile);
            final ImportTabView view = new ImportTabView(font, this);
            view.getPresenter().setShowGrid(this.showGridFlag);
            view.getPresenter().setShowUvCoordinates(this.showUvCoordinatesFlag);
            this.gui.openTab(result.dataFile.getName(), view);
        } catch (IOException exception) {
            JOptionPane.showMessageDialog(this.gui, exception.getMessage(), "Import Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    @Override
    public void onRenameTab(TabView view, String title) {
        this.gui.setTabTitle(view, title);
    }

    @Override
    public void onTabClose(TabView view) {
        this.gui.closeTab(view);

        if (this.gui.getTabCount() == 0)
            openWelcomeView();
    }

    @Override
    public JFrame getGuiParent() {
        return this.gui;
    }

    @Override
    public void onActionShowGrid(boolean state) {
        this.showGridFlag = state;
        for (int index = 0; index < this.gui.getTabCount(); index++)
            this.gui.getTabAt(index).getPresenter().setShowGrid(state);
        this.gui.invalidate();
        this.gui.repaint();
    }

    @Override
    public void onActionShowUvCoordinates(boolean state) {
        this.showUvCoordinatesFlag = state;
        for (int index = 0; index < this.gui.getTabCount(); index++)
            this.gui.getTabAt(index).getPresenter().setShowUvCoordinates(state);
        this.gui.invalidate();
        this.gui.repaint();
    }
}
